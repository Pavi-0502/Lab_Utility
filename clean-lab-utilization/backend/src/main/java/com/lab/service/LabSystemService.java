package com.lab.service;

import com.lab.model.LabSystem;
import com.lab.repository.LabSystemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class LabSystemService {

    @Autowired
    private LabSystemRepository labSystemRepository;

    public LabSystem addSystem(LabSystem system) {
        if (labSystemRepository.existsByIpAddress(system.getIpAddress())) {
            throw new RuntimeException("IP Address already registered: " + system.getIpAddress());
        }
        if (labSystemRepository.existsBySystemNumber(system.getSystemNumber())) {
            throw new RuntimeException("System number already registered: " + system.getSystemNumber());
        }
        return labSystemRepository.save(system);
    }

    public List<LabSystem> getAllSystems() {
        return labSystemRepository.findAll();
    }

    public Optional<LabSystem> getSystemById(Long id) {
        return labSystemRepository.findById(id);
    }

    public Optional<LabSystem> getSystemByIp(String ip) {
        return labSystemRepository.findByIpAddress(ip);
    }

    public List<LabSystem> getActiveSystems() {
        return labSystemRepository.findByStatus(LabSystem.SystemStatus.ACTIVE);
    }

    public LabSystem updateSystemStatus(Long id, LabSystem.SystemStatus status) {
        LabSystem system = labSystemRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("System not found: " + id));
        system.setStatus(status);
        return labSystemRepository.save(system);
    }

    public void deleteSystem(Long id) {
        labSystemRepository.deleteById(id);
    }

    public long getTotalSystems() {
        return labSystemRepository.count();
    }

    public long getActiveSystemsCount() {
        return labSystemRepository.findByStatus(LabSystem.SystemStatus.ACTIVE).size()
             + labSystemRepository.findByStatus(LabSystem.SystemStatus.IN_USE).size();
    }
}
