package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeRepo;

    public Office saveOffice(Office office) {
        return officeRepo.save(office);
    }

    public List<Office> getAllOffices() {
        return officeRepo.findAll();
    }

    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }

    public Optional<Object[]> getBusiestOffice() {
        List<Object[]> result = officeRepo.findBusiestOffice();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public Optional<Office> getOfficeById(UUID id) {
        return officeRepo.findById(id);
    }

    public Optional<Office> updateOffice(UUID id, Office updatedOffice) {
        return officeRepo.findById(id).map(office -> {
            office.setName(updatedOffice.getName());
            office.setOfficeNumber(updatedOffice.getOfficeNumber());
            return officeRepo.save(office);
        });
    }

    public boolean deleteOffice(UUID id) {
        Optional<Office> office = officeRepo.findById(id);

        if (office.isEmpty()) {
            return false;
        }

        officeRepo.delete(office.get());
        return true;
    }
}