package com.lab.controller;

import com.lab.model.LabSystem;
import com.lab.repository.LabSystemRepository;
import com.lab.service.LabRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

@Controller
public class FormController {

    @Autowired
    private LabSystemRepository labSystemRepository;

    @Autowired
    private LabRecordService labRecordService;

    /**
     * GET /form
     * Auto-detects calling PC by its IP address.
     * Redirects to user-form.html with the correct systemId, systemNumber, ip params.
     * The batch script on each PC opens: http://<SERVER>:8080/form
     */
    @GetMapping("/form")
    public String showForm(HttpServletRequest request) {
        String clientIp = getClientIp(request);

        Optional<LabSystem> system = labSystemRepository.findByIpAddress(clientIp);

        if (system.isPresent()) {
            LabSystem s = system.get();
            // Redirect to static user-form.html with query params
            return String.format(
                "redirect:/user-form.html?systemId=%d&systemNumber=%s&ip=%s",
                s.getId(), s.getSystemNumber(), s.getIpAddress()
            );
        } else {
            // PC not registered — show error page
            return "redirect:/user-form.html?error=unregistered&ip=" + clientIp;
        }
    }

    /**
     * POST /api/records/end-by-ip/{ip}
     * Called by the watchdog batch script when Chrome is force-closed.
     * Ends the active session for this PC.
     */
    @PostMapping("/api/records/end-by-ip/{ip}")
    @ResponseBody
    public ResponseEntity<?> endSessionByIp(
            @PathVariable String ip,
            @RequestParam(defaultValue = "false") boolean forceClose) {
        try {
            Optional<LabSystem> system = labSystemRepository.findByIpAddress(ip);
            if (system.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            var record = labRecordService.endSession(system.get().getId(), forceClose);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            // No active session is fine — PC might have been idle
            return ResponseEntity.ok(Map.of("message", "No active session or already ended."));
        }
    }

    /**
     * Extracts real client IP (handles proxies/load balancers too)
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // If multiple IPs from proxy chain, take the first
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
