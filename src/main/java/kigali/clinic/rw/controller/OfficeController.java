package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

@RestController
@RequestMapping({"/api/office", "/api/offices"})
public class OfficeController {

    @Autowired
    private OfficeService officeService;

    @PostMapping({"", "/save"})
    public ResponseEntity<Office> saveOffice(@RequestBody Office office) {
        Office savedOffice = officeService.saveOffice(office);
        return new ResponseEntity<>(savedOffice, HttpStatus.CREATED);
    }

    @GetMapping
    public List<Office> getAllOffices() {
        return officeService.getAllOffices();
    }

    @GetMapping("/free")
    public List<Office> getFreeOffices() {
        return officeService.getFreeOffices();
    }

    @GetMapping("/busiest")
    public ResponseEntity<?> getBusiestOffice() {
        Optional<Object[]> busiestOffice = officeService.getBusiestOffice();

        if (busiestOffice.isEmpty()) {
            return ResponseEntity.ok("No appointments yet");
        }

        return ResponseEntity.ok(busiestOffice.get());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Office> getOfficeById(@PathVariable UUID id) {
        return officeService.getOfficeById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Office> updateOffice(
            @PathVariable UUID id,
            @RequestBody Office office) {
        return officeService.updateOffice(id, office)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffice(@PathVariable UUID id) {
        if (!officeService.deleteOffice(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}