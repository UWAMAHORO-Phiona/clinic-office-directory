package kigali.clinic.rw.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Optional<Appointment> saveAppointment(Appointment appointment) {
        if (appointment == null
                || appointment.getDoctor() == null
                || appointment.getDoctor().getId() == null
                || appointment.getAppointmentDate() == null) {
            return Optional.empty();
        }

        UUID doctorId = appointment.getDoctor().getId();
        Date appointmentDate = appointment.getAppointmentDate();
        boolean alreadyBooked = isDoctorBooked(doctorId, appointmentDate);
        if (alreadyBooked) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepository.save(appointment));
    }

    public boolean isDoctorBooked(UUID doctorId, Date appointmentDate) {
        return appointmentRepository.existsByDoctor_IdAndAppointmentDateAndStatusIn(
                doctorId,
                appointmentDate,
                List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED));
    }

    public boolean isDoctorBookedForReschedule(UUID doctorId, Date appointmentDate, UUID appointmentId) {
        return appointmentRepository.existsByDoctor_IdAndAppointmentDateAndStatusNotAndIdNot(
                doctorId, appointmentDate, AppointmentStatus.CANCELLED, appointmentId);
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> getAppointmentsBetween(Date start, Date end) {
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Appointment> getDoctorAgenda(UUID doctorId, Date date) {
        return appointmentRepository.findByDoctor_IdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
                doctorId, date, AppointmentStatus.CANCELLED);
    }

    public Optional<Appointment> getAppointmentById(UUID id) {
        return appointmentRepository.findById(id);
    }

    @Transactional
    public boolean deleteAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .map(appointment -> {
                    appointmentRepository.delete(appointment);
                    return true;
                })
                .orElse(false);
    }

    public List<Object[]> getAppointmentsStatsByStatus() {
        return appointmentRepository.countAppointmentsByStatus();
    }

    public Optional<Appointment> updateStatus(UUID appointmentId, AppointmentStatus newStatus) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(appointmentId);
        if (appointmentResult.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = appointmentResult.get();
        if (!isStatusTransitionAllowed(appointment.getStatus(), newStatus)) {
            return Optional.empty();
        }

        appointment.setStatus(newStatus);
        return Optional.of(appointmentRepository.save(appointment));
    }

    public Optional<Appointment> rescheduleAppointment(UUID appointmentId, Date newDate) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(appointmentId);
        if (appointmentResult.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = appointmentResult.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return Optional.empty();
        }
        if (newDate.toLocalDate().isBefore(LocalDate.now())) {
            return Optional.empty();
        }

        boolean doctorBooked = appointmentRepository.existsByDoctor_IdAndAppointmentDateAndStatusNotAndIdNot(
                appointment.getDoctor().getId(),
                newDate,
                AppointmentStatus.CANCELLED,
                appointmentId);
        if (doctorBooked) {
            return Optional.empty();
        }

        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        return Optional.of(appointmentRepository.save(appointment));
    }

    @Transactional
    public String cancelAppointmentDay(UUID doctorId, Date date) {
        int updatedRows = appointmentRepository.cancelAppointmentsForDoctorOnDate(doctorId, date);
        return updatedRows + " appointments cancelled";
    }

    @Transactional
    public String deleteCancelledBefore(Date date) {
        int deletedRows = appointmentRepository.deleteCancelledBefore(AppointmentStatus.CANCELLED, date);
        return deletedRows + " appointments deleted";
    }

    public Page<Appointment> getAppointmentsPage(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

    private boolean isStatusTransitionAllowed(AppointmentStatus current, AppointmentStatus target) {
        if (current == null) {
            return false;
        }
        if (target == null) {
            return false;
        }

        if (current == AppointmentStatus.SCHEDULED) {
            return target == AppointmentStatus.CONFIRMED || target == AppointmentStatus.CANCELLED;
        }
        if (current == AppointmentStatus.CONFIRMED) {
            return target == AppointmentStatus.COMPLETED || target == AppointmentStatus.CANCELLED;
        }
        return false;
    }
}
