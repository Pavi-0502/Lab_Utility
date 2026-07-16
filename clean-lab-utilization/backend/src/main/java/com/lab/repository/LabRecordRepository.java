package com.lab.repository;

import com.lab.model.LabRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabRecordRepository extends JpaRepository<LabRecord, Long> {

    List<LabRecord> findByLabSystemId(Long systemId);

    List<LabRecord> findBySessionStatus(LabRecord.SessionStatus status);

    Optional<LabRecord> findByLabSystemIdAndSessionStatus(Long systemId, LabRecord.SessionStatus status);

    @Query("SELECT r FROM LabRecord r WHERE r.loginTime BETWEEN :start AND :end")
    List<LabRecord> findByDateRange(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    @Query("SELECT r FROM LabRecord r WHERE DATE(r.loginTime) = DATE(:date)")
    List<LabRecord> findByDate(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(r) FROM LabRecord r WHERE r.sessionStatus = 'ACTIVE'")
    long countActiveSessions();
}
