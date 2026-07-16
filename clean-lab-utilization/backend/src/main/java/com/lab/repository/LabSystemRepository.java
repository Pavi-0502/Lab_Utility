package com.lab.repository;

import com.lab.model.LabSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabSystemRepository extends JpaRepository<LabSystem, Long> {
    Optional<LabSystem> findByIpAddress(String ipAddress);
    Optional<LabSystem> findBySystemNumber(String systemNumber);
    List<LabSystem> findByStatus(LabSystem.SystemStatus status);
    boolean existsByIpAddress(String ipAddress);
    boolean existsBySystemNumber(String systemNumber);
}
