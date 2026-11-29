package kigali.clinic.rw.repository;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByDoctor_IdAndStatusOrderByAppointmentDateAsc(
            UUID doctorId,
            AppointmentStatus status);

    List<Appointment> findByDoctor_IdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
            UUID doctorId,
            Date appointmentDate,
            AppointmentStatus status);

    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(Date start, Date end);

    List<Appointment> findByPatient_SsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            String ssNumber,
            Date date,
            List<AppointmentStatus> statuses);

    long countByAppointmentDate(Date appointmentDate);

    long countByStatus(AppointmentStatus status);

    boolean existsByDoctor_IdAndAppointmentDateAndStatusIn(
            UUID doctorId,
            Date appointmentDate,
            List<AppointmentStatus> statuses);

    boolean existsByDoctor_IdAndAppointmentDateAndStatusInAndIdNot(
            UUID doctorId,
            Date appointmentDate,
            List<AppointmentStatus> statuses,
            UUID appointmentId);

    boolean existsByDoctor_IdAndAppointmentDateAndStatusNot(
            UUID doctorId,
            Date appointmentDate,
            AppointmentStatus status);

    boolean existsByDoctor_IdAndAppointmentDateAndStatusNotAndIdNot(
            UUID doctorId,
            Date appointmentDate,
            AppointmentStatus status,
            UUID appointmentId);

    List<Appointment> findByDoctor_IdAndAppointmentDateBetweenAndStatusNotOrderByAppointmentDateAsc(
            UUID doctorId,
            Date start,
            Date end,
            AppointmentStatus status);

    List<Appointment> findByPatient_IdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            UUID patientId,
            Date date,
            List<AppointmentStatus> statuses);

    @Query("""
            SELECT d.id AS doctorId,
                   d.firstName AS firstName,
                   d.lastName AS lastName,
                   COUNT(a.id) AS appointmentCount
            FROM Doctor d
            LEFT JOIN d.appointments a
            GROUP BY d.id, d.firstName, d.lastName
            ORDER BY COUNT(a.id) DESC
            """)
    List<DoctorAppointmentCount> countAppointmentsByDoctor();

    @Query("""
            SELECT a
            FROM Appointment a
            JOIN a.doctor d
            JOIN d.specializations s
            WHERE s.name = :specializationName
            ORDER BY a.appointmentDate ASC
            """)
    List<Appointment> findBySpecializationName(
            @Param("specializationName") String specializationName);

    @Query("""
            SELECT a.status, COUNT(a)
            FROM Appointment a
            GROUP BY a.status
            ORDER BY a.status
            """)
    List<Object[]> countAppointmentsByStatus();

    @Modifying
    @Transactional
    @Query("""
            UPDATE Appointment a
            SET a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED
            WHERE a.doctor.id = :doctorId
              AND a.appointmentDate = :date
              AND a.status <> kigali.clinic.rw.domain.AppointmentStatus.COMPLETED
            """)
    int cancelAppointmentsForDoctorOnDate(@Param("doctorId") UUID doctorId, @Param("date") Date date);

    @Modifying
    @Transactional
    @Query("""
            DELETE FROM Appointment a
            WHERE a.status = :status
              AND a.appointmentDate < :date
            """)
    int deleteCancelledBefore(@Param("status") AppointmentStatus status, @Param("date") Date date);

    Page<Appointment> findByDoctor_IdOrderByAppointmentDateAsc(
            UUID doctorId,
            Pageable pageable);

    interface DoctorAppointmentCount {
        UUID getDoctorId();
        String getFirstName();
        String getLastName();
        Long getAppointmentCount();
    }
}
