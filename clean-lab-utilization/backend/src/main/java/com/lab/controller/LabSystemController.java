package com.lab.controller;

import com.lab.model.LabSystem;
import com.lab.service.LabSystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/systems")
@CrossOrigin(origins = "*")
public class LabSystemController {

    @Autowired
    private LabSystemService labSystemService;

    @PostMapping
    public ResponseEntity<?> addSystem(@RequestBody LabSystem system) {
        try {
            LabSystem saved = labSystemService.addSystem(system);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<LabSystem>> getAllSystems() {
        return ResponseEntity.ok(labSystemService.getAllSystems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSystem(@PathVariable Long id) {
        return labSystemService.getSystemById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ip/{ip}")
    public ResponseEntity<?> getSystemByIp(@PathVariable String ip) {
        return labSystemService.getSystemByIp(ip)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public ResponseEntity<List<LabSystem>> getActiveSystems() {
        return ResponseEntity.ok(labSystemService.getActiveSystems());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestParam LabSystem.SystemStatus status) {
        try {
            LabSystem updated = labSystemService.updateSystemStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSystem(@PathVariable Long id) {
        labSystemService.deleteSystem(id);
        return ResponseEntity.ok(Map.of("message", "System deleted successfully"));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(Map.of(
            "totalSystems", labSystemService.getTotalSystems(),
            "activeSystems", labSystemService.getActiveSystemsCount()
        ));
    }
}
