package com.lab.controller;

import com.lab.model.LabRecord;
import com.lab.service.LabRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = "*")
public class LabRecordController {

    @Autowired
    private LabRecordService labRecordService;

    /**
     * POST /api/records/start — User submits form to start session
     * Body: { systemId, userName, rollNumber, department, purpose }
     */
    @PostMapping("/start")
    public ResponseEntity<?> startSession(@RequestBody Map<String, Object> body) {
        try {
            Long systemId = Long.parseLong(body.get("systemId").toString());
            String userName   = body.get("userName").toString();
            String rollNumber = body.get("rollNumber").toString();
            String department = body.get("department").toString();
            String purpose    = body.get("purpose").toString();

            LabRecord record = labRecordService.startSession(
                systemId, userName, rollNumber, department, purpose);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/records/end/{systemId} — End session (normal logout)
     */
    @PostMapping("/end/{systemId}")
    public ResponseEntity<?> endSession(@PathVariable Long systemId,
                                         @RequestParam(defaultValue = "false") boolean forceClose) {
        try {
            LabRecord record = labRecordService.endSession(systemId, forceClose);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<LabRecord>> getAllRecords() {
        return ResponseEntity.ok(labRecordService.getAllRecords());
    }

    @GetMapping("/date")
    public ResponseEntity<List<LabRecord>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return ResponseEntity.ok(labRecordService.getRecordsByDate(date));
    }

    @GetMapping("/range")
    public ResponseEntity<List<LabRecord>> getByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(labRecordService.getRecordsByDateRange(start, end));
    }

    @GetMapping("/system/{systemId}")
    public ResponseEntity<List<LabRecord>> getBySystem(@PathVariable Long systemId) {
        return ResponseEntity.ok(labRecordService.getRecordsBySystem(systemId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<LabRecord>> getActiveSessions() {
        return ResponseEntity.ok(labRecordService.getActiveSessions());
    }

    @GetMapping("/active/system/{systemId}")
    public ResponseEntity<?> getActiveSession(@PathVariable Long systemId) {
        return labRecordService.getActiveSessionForSystem(systemId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(Map.of(
            "activeSessions", labRecordService.countActiveSessions(),
            "totalRecords", labRecordService.getAllRecords().size()
        ));
    }
}
