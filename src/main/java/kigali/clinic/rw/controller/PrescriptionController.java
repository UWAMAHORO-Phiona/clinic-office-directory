package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; 
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    public PrescriptionController(
            AppointmentService appointmentService,
            PrescriptionService prescriptionService) {
        this.appointmentService = appointmentService;
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> savePrescription(
            @PathVariable UUID appointmentId,
            @RequestBody Prescription prescription) {
        Appointment appointment = appointmentService.getAppointmentById(appointmentId).orElse(null);
        if (appointment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return ResponseEntity.badRequest()
                    .body("Prescriptions are only for COMPLETED appointments");
        }

        prescriptionService.savePrescription(appointment, prescription);
        return ResponseEntity.status(HttpStatus.CREATED).body("Prescription saved successfully");
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getPrescriptionsForAppointment(@PathVariable UUID appointmentId) {
        if (appointmentService.getAppointmentById(appointmentId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }
        return ResponseEntity.ok(prescriptionService.getPrescriptionsForAppointment(appointmentId));
    }

    @GetMapping("/patient/{ssNumber}")
    public List<Prescription> getPrescriptionsForPatient(@PathVariable String ssNumber) {
        return prescriptionService.getPrescriptionsForPatient(ssNumber);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updatePrescription(
            @PathVariable UUID id,
            @RequestBody Prescription prescription) {
        return prescriptionService.updatePrescription(id, prescription)
                .map(updated -> ResponseEntity.ok("Prescription updated successfully"))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("The prescription with that id does not exist"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePrescription(@PathVariable UUID id) {
        if (!prescriptionService.deletePrescription(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The prescription with that id does not exist");
        }
        return ResponseEntity.ok("Prescription deleted successfully");
    }
}
