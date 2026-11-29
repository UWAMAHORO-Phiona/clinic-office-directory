import { useEffect, useMemo, useState } from "react";
import axios from "axios";

function getErrorMessage(error, fallback) {
  const responseMessage = error.response?.data;
  return typeof responseMessage === "string" && responseMessage
    ? responseMessage
    : error.message || fallback;
}

export default function Office() {
  const [offices, setOffices] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [deletingId, setDeletingId] = useState(null);

  useEffect(() => {
    async function loadOffices() {
      try {
        const response = await axios.get("/api/offices");
        if (!Array.isArray(response.data)) {
          throw new Error("The server returned an invalid office list.");
        }
        setOffices(response.data);
      } catch (requestError) {
        setError(
          getErrorMessage(
            requestError,
            "Could not load offices. Check that the backend is running.",
          ),
        );
      } finally {
        setLoading(false);
      }
    }

    loadOffices();
  }, []);

  const filteredOffices = useMemo(() => {
    const query = searchTerm.trim().toLocaleLowerCase();
    if (!query) return offices;

    return offices.filter(
      (office) =>
        String(office.name ?? "").toLocaleLowerCase().includes(query) ||
        String(office.officeNumber ?? "").toLocaleLowerCase().includes(query),
    );
  }, [offices, searchTerm]);

  async function deleteOffice(office) {
    if (!window.confirm(`Delete office ${office.officeNumber} (${office.name})?`)) {
      return;
    }

    setDeletingId(office.id);
    setError("");
    try {
      await axios.delete(`/api/offices/${office.id}`);
      setOffices((currentOffices) =>
        currentOffices.filter((currentOffice) => currentOffice.id !== office.id),
      );
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Could not delete the office."));
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <main className="office-page">
      <h1>Available Offices</h1>
      <p className="office-description">
        Search offices by name or office number.
      </p>

      <label className="office-search">
        <span>Search offices</span>
        <input
          type="search"
          value={searchTerm}
          onChange={(event) => setSearchTerm(event.target.value)}
          placeholder="Enter an office name or number"
        />
      </label>

      {error && (
        <p className="office-error" role="alert">
          {error}
        </p>
      )}

      {loading ? (
        <p role="status">Loading offices...</p>
      ) : (
        <div className="office-table-wrapper">
          <table className="office-table">
            <thead>
              <tr>
                <th scope="col">Office Number</th>
                <th scope="col">Office Name</th>
                <th scope="col">Action</th>
              </tr>
            </thead>
            <tbody>
              {filteredOffices.map((office) => (
                <tr key={office.id}>
                  <td>{office.officeNumber}</td>
                  <td>{office.name}</td>
                  <td>
                    <div className="office-actions">
                      <button
                        type="button"
                        className="office-delete-button"
                        onClick={() => deleteOffice(office)}
                        disabled={deletingId === office.id}
                      >
                        {deletingId === office.id ? "Deleting..." : "Delete"}
                      </button>
                      <button
                        type="button"
                        className="office-update-button"
                        disabled
                        title="Update will be implemented in the next class."
                      >
                        Update
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {filteredOffices.length === 0 && (
                <tr>
                  <td colSpan="3" className="office-empty">
                    {offices.length === 0
                      ? "No offices are available."
                      : "No offices match your search."}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </main>
  );
}
