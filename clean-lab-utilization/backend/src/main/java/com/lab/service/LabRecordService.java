package com.lab.service;

import com.lab.model.LabRecord;
import com.lab.model.LabSystem;
import com.lab.repository.LabRecordRepository;
import com.lab.repository.LabSystemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LabRecordService {

    @Autowired
    private LabRecordRepository labRecordRepository;

    @Autowired
    private LabSystemRepository labSystemRepository;

    /**
     * Called when user submits the form — creates a session record and marks system IN_USE
     */
    public LabRecord startSession(Long systemId, String userName, String rollNumber,
                                   String department, String purpose) {
        LabSystem system = labSystemRepository.findById(systemId)
            .orElseThrow(() -> new RuntimeException("System not found: " + systemId));

        // Check if already active session on this system
        Optional<LabRecord> existing = labRecordRepository
            .findByLabSystemIdAndSessionStatus(systemId, LabRecord.SessionStatus.ACTIVE);
        if (existing.isPresent()) {
            throw new RuntimeException("System already has an active session.");
        }

        LabRecord record = new LabRecord();
        record.setLabSystem(system);
        record.setUserName(userName);
        record.setRollNumber(rollNumber);
        record.setDepartment(department);
        record.setPurpose(purpose);
        record.setLoginTime(LocalDateTime.now());
        record.setSessionStatus(LabRecord.SessionStatus.ACTIVE);

        // Mark system as IN_USE
        system.setStatus(LabSystem.SystemStatus.IN_USE);
        labSystemRepository.save(system);

        return labRecordRepository.save(record);
    }

    /**
     * Called when user logs out normally
     */
    public LabRecord endSession(Long systemId, boolean forceClose) {
        LabRecord record = labRecordRepository
            .findByLabSystemIdAndSessionStatus(systemId, LabRecord.SessionStatus.ACTIVE)
            .orElseThrow(() -> new RuntimeException("No active session for system: " + systemId));

        record.setLogoutTime(LocalDateTime.now());
        record.setSessionStatus(forceClose ? LabRecord.SessionStatus.FORCE_CLOSED : LabRecord.SessionStatus.COMPLETED);
        record.calculateDuration();

        // Free the system
        LabSystem system = record.getLabSystem();
        system.setStatus(LabSystem.SystemStatus.ACTIVE);
        labSystemRepository.save(system);

        return labRecordRepository.save(record);
    }

    public List<LabRecord> getAllRecords() {
        return labRecordRepository.findAll();
    }

    public List<LabRecord> getRecordsByDate(LocalDateTime date) {
        return labRecordRepository.findByDate(date);
    }

    public List<LabRecord> getRecordsByDateRange(LocalDateTime start, LocalDateTime end) {
        return labRecordRepository.findByDateRange(start, end);
    }

    public List<LabRecord> getRecordsBySystem(Long systemId) {
        return labRecordRepository.findByLabSystemId(systemId);
    }

    public List<LabRecord> getActiveSessions() {
        return labRecordRepository.findBySessionStatus(LabRecord.SessionStatus.ACTIVE);
    }

    public long countActiveSessions() {
        return labRecordRepository.countActiveSessions();
    }

    public Optional<LabRecord> getActiveSessionForSystem(Long systemId) {
        return labRecordRepository.findByLabSystemIdAndSessionStatus(systemId, LabRecord.SessionStatus.ACTIVE);
    }
}
