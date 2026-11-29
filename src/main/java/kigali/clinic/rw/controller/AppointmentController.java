
package kigali.clinic.rw.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    public AppointmentController(
            AppointmentService appointmentService,
            PrescriptionService prescriptionService) {
        this.appointmentService = appointmentService;
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveAppointment(@RequestBody Appointment appointment) {

        if (appointment == null || appointment.getAppointmentDate() == null) {
            return ResponseEntity.badRequest()
                    .body("Appointment date cannot be in the past");
        }

        LocalDate appointmentDate = appointment.getAppointmentDate().toLocalDate();

        if (appointmentDate.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest()
                    .body("Appointment date cannot be in the past");
        }

        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return ResponseEntity.badRequest().body("Doctor is required");
        }

        if (appointmentService.isDoctorBooked(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Doctor is already booked on that date");
        }

        appointment.setStatus(AppointmentStatus.SCHEDULED);

        Optional<Appointment> savedAppointment =
                appointmentService.saveAppointment(appointment);

        if (savedAppointment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Doctor is already booked on that date");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedAppointment.get());
    }

    @GetMapping("/by-status")
    public List<Appointment> getAppointmentsByStatus(
            @RequestParam AppointmentStatus status) {
        return appointmentService.getAppointmentsByStatus(status);
    }

    @GetMapping("/between")
    public List<Appointment> getAppointmentsBetween(
            @RequestParam String start,
            @RequestParam String end) {
        return appointmentService.getAppointmentsBetween(
                Date.valueOf(LocalDate.parse(start)),
                Date.valueOf(LocalDate.parse(end)));
    }

    @GetMapping("/stats/by-status")
    public List<Object[]> getAppointmentsStatsByStatus() {
        return appointmentService.getAppointmentsStatsByStatus();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable UUID id,
            @RequestParam AppointmentStatus status) {

        Optional<Appointment> existingAppointment =
                appointmentService.getAppointmentById(id);

        if (existingAppointment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }

        return appointmentService.updateStatus(id, status)
                .map(appointment ->
                        ResponseEntity.ok("Appointment status updated successfully"))
                .orElseGet(() ->
                        ResponseEntity.badRequest()
                                .body("Cannot change status from "
                                        + existingAppointment.get().getStatus()
                                        + " to " + status));
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<String> rescheduleAppointment(
            @PathVariable UUID id,
            @RequestParam String newDate) {

        LocalDate date = LocalDate.parse(newDate);

        Optional<Appointment> existingAppointment =
                appointmentService.getAppointmentById(id);

        if (existingAppointment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }

        Appointment appointment = existingAppointment.get();

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            return ResponseEntity.badRequest()
                    .body("A COMPLETED appointment cannot be rescheduled");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return ResponseEntity.badRequest()
                    .body("A CANCELLED appointment cannot be rescheduled");
        }

        if (date.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest()
                    .body("Appointment date cannot be in the past");
        }

        if (appointmentService.isDoctorBookedForReschedule(
                appointment.getDoctor().getId(),
                Date.valueOf(date),
                id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Doctor is already booked on that date");
        }

        return appointmentService.rescheduleAppointment(id, Date.valueOf(date))
                .map(updatedAppointment ->
                        ResponseEntity.ok("Appointment rescheduled successfully"))
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("The appointment with that id does not exist"));
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelDay(
            @RequestParam UUID doctorId,
            @RequestParam String date) {
        return ResponseEntity.ok(
                appointmentService.cancelAppointmentDay(
                        doctorId,
                        Date.valueOf(LocalDate.parse(date))));
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<String> deleteCancelledBefore(
            @RequestParam String date) {
        return ResponseEntity.ok(
                appointmentService.deleteCancelledBefore(
                        Date.valueOf(LocalDate.parse(date))));
    }

    @GetMapping("/page")
    public Page<Appointment> getAppointmentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "appointmentDate,desc") String sort) {

        String[] sortParts = sort.split(",");
        String sortField = sortParts.length > 0
                ? sortParts[0] : "appointmentDate";
        String direction = sortParts.length > 1
                ? sortParts[1] : "desc";

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.fromString(direction), sortField));

        return appointmentService.getAppointmentsPage(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(
            @PathVariable UUID id) {
        return appointmentService.getAppointmentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable UUID id) {

        if (appointmentService.getAppointmentById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }

        if (prescriptionService.appointmentHasPrescriptions(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("That appointment has prescriptions, delete them first");
        }

        appointmentService.deleteAppointment(id);

        return ResponseEntity.noContent().build();
    }
}
