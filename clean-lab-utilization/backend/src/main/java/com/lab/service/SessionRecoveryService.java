package com.lab.service;

import com.lab.model.LabRecord;
import com.lab.model.LabSystem;
import com.lab.repository.LabRecordRepository;
import com.lab.repository.LabSystemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

/**
 * Handles sessions that were never closed because the PC was shut down abruptly.
 *
 * Two strategies:
 *  1. On startup  — close any ACTIVE sessions left over from before the server restarted.
 *  2. Scheduled   — every minute, close sessions idle for more than `session.timeout.minutes`
 *                   (default 480 min / 8 hours). Handles cases where the server stayed up
 *                   but the client PC was powered off without logging out.
 */
@Service
@EnableScheduling
public class SessionRecoveryService {

    @Autowired
    private LabRecordRepository labRecordRepository;

    @Autowired
    private LabSystemRepository labSystemRepository;

    /**
     * Maximum idle time (minutes) before an ACTIVE session is force-closed.
     * Override in application.properties:  session.timeout.minutes=480
     */
    @Value("${session.timeout.minutes:480}")
    private long sessionTimeoutMinutes;

    // -------------------------------------------------------------------------
    // 1. Run once at startup — recover sessions orphaned by a server restart
    // -------------------------------------------------------------------------
    @EventListener(ApplicationReadyEvent.class)
    public void recoverOrphanedSessionsOnStartup() {
        List<LabRecord> activeSessions = labRecordRepository.findBySessionStatus(LabRecord.SessionStatus.ACTIVE);
        if (!activeSessions.isEmpty()) {
            System.out.println("[SessionRecovery] Server restarted. Found " + activeSessions.size()
                    + " orphaned session(s) — force-closing them now.");
            for (LabRecord record : activeSessions) {
                forceClose(record, "Server restart — PC likely shut down without logout");
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2. Run every 60 seconds — close sessions that have been idle too long
    // -------------------------------------------------------------------------
    @Scheduled(fixedDelay = 60_000)
    public void closeTimedOutSessions() {
        List<LabRecord> activeSessions = labRecordRepository.findBySessionStatus(LabRecord.SessionStatus.ACTIVE);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(sessionTimeoutMinutes);

        for (LabRecord record : activeSessions) {
            if (record.getLoginTime().isBefore(cutoff)) {
                System.out.println("[SessionRecovery] Session ID " + record.getId()
                        + " has been active for >" + sessionTimeoutMinutes
                        + " min — force-closing (PC likely shut down).");
                forceClose(record, "Timeout — PC shut down without logout");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Shared helper: set logoutTime = loginTime + actual elapsed time, mark FORCE_CLOSED
    // -------------------------------------------------------------------------
    private void forceClose(LabRecord record, String reason) {
        // Use the current time as the effective logout time.
        // If the session is very old (startup recovery), cap it at loginTime + timeout
        // so we don't record a 3-day session when the PC was only used for an hour.
        LocalDateTime effectiveLogout;
        LocalDateTime maxLogout = record.getLoginTime().plusMinutes(sessionTimeoutMinutes);
        LocalDateTime now = LocalDateTime.now();

        effectiveLogout = now.isAfter(maxLogout) ? maxLogout : now;

        record.setLogoutTime(effectiveLogout);
        record.setSessionStatus(LabRecord.SessionStatus.FORCE_CLOSED);

        // Calculate duration
        long minutes = Duration.between(record.getLoginTime(), effectiveLogout).toMinutes();
        record.setDurationMinutes(minutes);

        labRecordRepository.save(record);

        // Free the system
        LabSystem system = record.getLabSystem();
        if (system != null) {
            system.setStatus(LabSystem.SystemStatus.ACTIVE);
            labSystemRepository.save(system);
        }

        System.out.println("[SessionRecovery] Closed session ID " + record.getId()
                + " | User: " + record.getUserName()
                + " | Duration: " + minutes + " min"
                + " | Reason: " + reason);
    }
}
