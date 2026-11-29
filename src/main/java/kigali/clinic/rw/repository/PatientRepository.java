package kigali.clinic.rw.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName);

    Optional<Patient> findBySsNumber(String ssNumber);

    @Query("""
            SELECT DISTINCT p
            FROM Patient p
            JOIN p.appointments a
            WHERE a.doctor.id = :doctorId
            ORDER BY p.lastName ASC, p.firstName ASC
            """)
    List<Patient> findDistinctPatientsByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("""
            SELECT p
            FROM Patient p
            JOIN p.appointments a
            GROUP BY p.id, p.ssNumber, p.firstName, p.lastName, p.dateOfBirth, p.residence
            HAVING COUNT(a) >= :minAppointments
            ORDER BY COUNT(a) DESC, p.lastName ASC, p.firstName ASC
            """)
    List<Patient> findFrequentPatients(@Param("minAppointments") long minAppointments);
}