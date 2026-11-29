package kigali.clinic.rw.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class SpecializationService {

    private final SpecializationRepository specializationRepository;
    private final DoctorRepository doctorRepository;

    public SpecializationService(
            SpecializationRepository specializationRepository,
            DoctorRepository doctorRepository) {
        this.specializationRepository = specializationRepository;
        this.doctorRepository = doctorRepository;
    }

    public Specialization saveSpecialization(Specialization specialization) {
        specialization.setDoctors(new ArrayList<>());
        return specializationRepository.save(specialization);
    }

    public List<Specialization> getAllSpecializations() {
        return specializationRepository.findAll();
    }

    public List<Specialization> getUnusedSpecializations() {
        return specializationRepository.findUnusedSpecializations();
    }

    public Optional<Specialization> getSpecializationById(UUID id) {
        return specializationRepository.findById(id);
    }

    public Optional<Specialization> updateSpecialization(UUID id, Specialization updatedSpecialization) {
        return specializationRepository.findById(id).map(specialization -> {
            specialization.setName(updatedSpecialization.getName());
            return specializationRepository.save(specialization);
        });
    }

    @Transactional
    public Optional<Specialization> addDoctor(UUID specializationId, UUID doctorId) {
        Optional<Specialization> specializationResult = specializationRepository.findById(specializationId);
        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        if (specializationResult.isEmpty() || doctorResult.isEmpty()) {
            return Optional.empty();
        }

        Specialization specialization = specializationResult.get();
        Doctor doctor = doctorResult.get();
        if (specialization.getDoctors().stream().noneMatch(existing -> existing.getId().equals(doctorId))) {
            specialization.getDoctors().add(doctor);
        }
        return Optional.of(specializationRepository.save(specialization));
    }

    @Transactional
    public Optional<Specialization> removeDoctor(UUID specializationId, UUID doctorId) {
        return specializationRepository.findById(specializationId).map(specialization -> {
            specialization.getDoctors().removeIf(doctor -> doctor.getId().equals(doctorId));
            return specializationRepository.save(specialization);
        });
    }

    public boolean deleteSpecialization(UUID id) {
        return specializationRepository.findById(id)
                .map(specialization -> {
                    specializationRepository.delete(specialization);
                    return true;
                })
                .orElse(false);
    }
}
