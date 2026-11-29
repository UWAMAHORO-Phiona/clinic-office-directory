
package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;
    private final SpecializationRepository specializationRepository;

    public DoctorService(
            DoctorRepository doctorRepository,
            OfficeRepository officeRepository,
            SpecializationRepository specializationRepository) {
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
        this.specializationRepository = specializationRepository;
    }

    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Optional<Doctor> getDoctorById(UUID id) {
        return doctorRepository.findById(id);
    }

    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorRepository.findDoctorsBySpecializationName(name);
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepository.findDoctorsWithoutOffice();
    }

    public List<Doctor> searchDoctors(String name) {
        return doctorRepository.searchDoctorsByName(name);
    }

    public boolean hasSpecialization(UUID doctorId, UUID specializationId) {
        return doctorRepository.findById(doctorId)
                .map(doctor -> doctor.getSpecializations().stream()
                        .anyMatch(s -> s.getId().equals(specializationId)))
                .orElse(false);
    }

    public boolean specializationExists(UUID specializationId) {
        return specializationRepository.existsById(specializationId);
    }

    public boolean officeExists(int officeNumber) {
        return officeRepository.findByOfficeNumber(officeNumber).isPresent();
    }

    public boolean officeTakenByOtherDoctor(int officeNumber, UUID doctorId) {
        return doctorRepository.existsByOffice_OfficeNumberAndIdNot(
                officeNumber, doctorId);
    }

    public Optional<Doctor> updateDoctor(UUID id, Doctor updatedDoctor) {
        Optional<Doctor> existingDoctor = doctorRepository.findById(id);

        if (existingDoctor.isEmpty()) {
            return Optional.empty();
        }

        Doctor doctor = existingDoctor.get();
        doctor.setFirstName(updatedDoctor.getFirstName());
        doctor.setLastName(updatedDoctor.getLastName());
        doctor.setDateOfBirth(updatedDoctor.getDateOfBirth());

        if (updatedDoctor.getOffice() != null) {
            UUID officeId = updatedDoctor.getOffice().getId();

            if (officeId == null) {
                return Optional.empty();
            }

            Optional<Office> office = officeRepository.findById(officeId);

            if (office.isEmpty()) {
                return Optional.empty();
            }

            doctor.setOffice(office.get());
        }

        return Optional.of(doctorRepository.save(doctor));
    }

    @Transactional
    public Optional<Doctor> addSpecialization(
            UUID doctorId, UUID specializationId) {

        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        Optional<Specialization> specializationResult =
                specializationRepository.findById(specializationId);

        if (doctorResult.isEmpty() || specializationResult.isEmpty()) {
            return Optional.empty();
        }

        Doctor doctor = doctorResult.get();
        Specialization specialization = specializationResult.get();

        boolean alreadyHasSpecialization =
                doctor.getSpecializations().stream()
                        .anyMatch(s -> s.getId().equals(specializationId));

        if (alreadyHasSpecialization) {
            return Optional.empty();
        }

        doctor.getSpecializations().add(specialization);

        return Optional.of(doctorRepository.save(doctor));
    }

    @Transactional
    public Optional<Doctor> removeSpecialization(
            UUID doctorId, UUID specializationId) {

        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        Optional<Specialization> specializationResult =
                specializationRepository.findById(specializationId);

        if (doctorResult.isEmpty() || specializationResult.isEmpty()) {
            return Optional.empty();
        }

        Doctor doctor = doctorResult.get();

        boolean removed = doctor.getSpecializations()
                .removeIf(s -> s.getId().equals(specializationId));

        if (!removed) {
            return Optional.empty();
        }

        return Optional.of(doctorRepository.save(doctor));
    }

    @Transactional
    public Optional<Doctor> changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        Optional<Office> officeResult =
                officeRepository.findByOfficeNumber(officeNumber);

        if (doctorResult.isEmpty() || officeResult.isEmpty()) {
            return Optional.empty();
        }

        Doctor doctor = doctorResult.get();
        Office targetOffice = officeResult.get();

        if (doctor.getOffice() != null
                && doctor.getOffice().getId().equals(targetOffice.getId())) {
            return Optional.of(doctor);
        }

        if (doctorRepository.existsByOffice_OfficeNumberAndIdNot(
                officeNumber, doctorId)) {
            return Optional.empty();
        }

        doctor.setOffice(targetOffice);

        return Optional.of(doctorRepository.save(doctor));
    }

    public boolean deleteDoctor(UUID id) {
        return doctorRepository.findById(id)
                .map(doctor -> {
                    doctorRepository.delete(doctor);
                    return true;
                })
                .orElse(false);
    }
}
