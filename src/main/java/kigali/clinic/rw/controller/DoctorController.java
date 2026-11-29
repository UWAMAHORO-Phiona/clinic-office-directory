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
import org.springframework.web.bind.annotation.PatchMapping;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.DoctorService;
import java.sql.Date;
import java.time.LocalDate;

@RestController
@RequestMapping({"/api/doctor", "/api/doctors"})
public class DoctorController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @PostMapping({"", "/save"})
    public ResponseEntity<Doctor> saveDoctor(@RequestBody Doctor doctor) {
        return new ResponseEntity<>(doctorService.saveDoctor(doctor), HttpStatus.CREATED);
    }

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    @GetMapping("/by-specialization")
    public List<Doctor> getDoctorsBySpecialization(@RequestParam String name) {
        return doctorService.getDoctorsBySpecialization(name);
    }

    @GetMapping("/without-office")
    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorService.getDoctorsWithoutOffice();
    }

    @GetMapping("/search")
    public List<Doctor> searchDoctors(@RequestParam String name) {
        return doctorService.searchDoctors(name);
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getDoctorAgenda(
            @PathVariable UUID doctorId,
            @RequestParam String date) {
        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }
        return ResponseEntity.ok(
                appointmentService.getDoctorAgenda(doctorId, Date.valueOf(LocalDate.parse(date))));
    }

    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> addSpecialization(
            @PathVariable UUID doctorId,
            @PathVariable UUID specializationId) {

        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        if (!doctorService.specializationExists(specializationId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The specialization with that id does not exist");
        }
        if (doctorService.hasSpecialization(doctorId, specializationId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("The doctor already has that specialization");
        }

        return doctorService.addSpecialization(doctorId, specializationId)
                .map(d -> ResponseEntity.ok("Specialization added to the doctor"))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("The specialization with that id does not exist"));
    }

    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> removeSpecialization(
            @PathVariable UUID doctorId,
            @PathVariable UUID specializationId) {

        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        if (!doctorService.specializationExists(specializationId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("That specialization does not exist");
        }
        if (!doctorService.hasSpecialization(doctorId, specializationId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("The doctor does not have that specialization");
        }

        return doctorService.removeSpecialization(doctorId, specializationId)
                .map(d -> ResponseEntity.ok("Specialization removed from the doctor"))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("That specialization does not exist"));
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<String> changeOffice(
            @PathVariable UUID doctorId,
            @RequestParam int officeNumber) {

        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        if (doctorService.officeTakenByOtherDoctor(officeNumber, doctorId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("That office is taken by other doctor");
        }

        if (!doctorService.officeExists(officeNumber)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The office with that office number does not exist");
        }
        return doctorService.changeOffice(doctorId, officeNumber)
                .map(d -> ResponseEntity.ok("Office changed successfully"))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("The office with that office number does not exist"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable UUID id) {
        return doctorService.getDoctorById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(
            @PathVariable UUID id,
            @RequestBody Doctor doctor) {
        return doctorService.updateDoctor(id, doctor)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable UUID id) {
        if (!doctorService.deleteDoctor(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
