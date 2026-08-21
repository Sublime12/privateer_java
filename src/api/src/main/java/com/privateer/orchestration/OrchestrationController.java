package com.privateer.orchestration;

import com.privateer.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
public class OrchestrationController {

    private final DockerOrchestrationService orchestrationService;
    private final SecurityUtils securityUtils;

    public OrchestrationController(DockerOrchestrationService orchestrationService, SecurityUtils securityUtils) {
        this.orchestrationService = orchestrationService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/orchestrations/summary")
    public ResponseEntity<List<OrchestrationSummaryDTO>> getOrchestrationSummary(HttpServletRequest request) {
        Integer userId = securityUtils.requireUserId(request);
        return ResponseEntity.ok(orchestrationService.getOrchestrationSummary(userId));
    }

    @PostMapping("/orchestrations/{challenge_id}")
    public ResponseEntity<Map<String, Object>> configureOrchestration(
            HttpServletRequest request,
            @PathVariable("challenge_id") Integer challengeId,
            @RequestParam("internal_port") int internalPort,
            @RequestParam("hostname_base") String hostnameBase,
            @RequestParam(name = "mode", defaultValue = "per_user") String mode,
            @RequestParam("bundle") MultipartFile bundle) {
        Integer userId = securityUtils.requireUserId(request);
        Map<String, Object> result = orchestrationService.configureOrchestration(
                challengeId, internalPort, hostnameBase, mode, bundle, userId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/instances/{challenge_id}")
    public ResponseEntity<Map<String, Object>> startInstance(
            HttpServletRequest request,
            @PathVariable("challenge_id") Integer challengeId) {
        Integer userId = securityUtils.requireUserId(request);
        Map<String, Object> result = orchestrationService.startInstance(challengeId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @DeleteMapping("/instances/{instance_id}")
    public ResponseEntity<Void> stopInstance(
            HttpServletRequest request,
            @PathVariable("instance_id") Integer instanceId) {
        Integer userId = securityUtils.requireUserId(request);
        orchestrationService.stopInstance(instanceId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orchestrations/dashboard")
    public ResponseEntity<OrchestrationDashboardDTO> getOrchestrationDashboard(HttpServletRequest request) {
        securityUtils.requireUserId(request);
        return ResponseEntity.ok(orchestrationService.getDashboardStats());
    }

    @DeleteMapping("/orchestrations/{challenge_id}")
    public ResponseEntity<Void> deleteOrchestration(
            HttpServletRequest request,
            @PathVariable("challenge_id") Integer challengeId) {
        securityUtils.requireUserId(request);
        orchestrationService.deleteOrchestration(challengeId);
        return ResponseEntity.noContent().build();
    }
}
