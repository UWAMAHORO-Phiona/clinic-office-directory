package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public Prescription savePrescription(Appointment appointment, Prescription prescription) {
        prescription.setAppointment(appointment);
        prescription.setIssuedDate(LocalDate.now());
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getPrescriptionsForAppointment(UUID appointmentId) {
        return prescriptionRepository.findByAppointment_IdOrderByIssuedDateDesc(appointmentId);
    }

    public List<Prescription> getPrescriptionsForPatient(String ssNumber) {
    return prescriptionRepository.findByPatientSsNumberOrderByIssuedDateDesc(ssNumber);

    }

    public boolean appointmentHasPrescriptions(UUID appointmentId) {
        return prescriptionRepository.existsByAppointment_Id(appointmentId);
    }

    public Optional<Prescription> updatePrescription(UUID id, Prescription updatedPrescription) {
        return prescriptionRepository.findById(id).map(prescription -> {
            prescription.setMedicineName(updatedPrescription.getMedicineName());
            prescription.setDosage(updatedPrescription.getDosage());
            prescription.setDurationDays(updatedPrescription.getDurationDays());
            return prescriptionRepository.save(prescription);
        });
    }

    public boolean deletePrescription(UUID id) {
        return prescriptionRepository.findById(id)
                .map(prescription -> {
                    prescriptionRepository.delete(prescription);
                    return true;
                })
                .orElse(false);
    }

    public long countPrescriptions() {
        return prescriptionRepository.count();
    }
}
