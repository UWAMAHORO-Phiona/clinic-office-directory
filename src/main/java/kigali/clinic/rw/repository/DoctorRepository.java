package kigali.clinic.rw.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    boolean existsByOffice_OfficeNumberAndIdNot(int officeNumber, UUID doctorId);

    @Query("""
            SELECT DISTINCT d
            FROM Doctor d
            JOIN d.specializations s
            WHERE LOWER(s.name) = LOWER(:name)
            ORDER BY d.lastName ASC, d.firstName ASC
            """)
    List<Doctor> findDoctorsBySpecializationName(@Param("name") String name);

    @Query("""
            SELECT d
            FROM Doctor d
            WHERE d.office IS NULL
            ORDER BY d.lastName ASC, d.firstName ASC
            """)
    List<Doctor> findDoctorsWithoutOffice();

    @Query("""
            SELECT d
            FROM Doctor d
            WHERE d.office IS NULL
            ORDER BY d.lastName ASC, d.firstName ASC
            """)
    List<Doctor> findDoctorWithoutOffice();

    @Query("""
            SELECT d
            FROM Doctor d
            WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
               OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
            ORDER BY d.lastName ASC, d.firstName ASC
            """)
    List<Doctor> searchDoctorsByName(@Param("name") String name);
}
