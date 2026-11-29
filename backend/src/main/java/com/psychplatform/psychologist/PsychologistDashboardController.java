package com.psychplatform.psychologist;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The psychologist's private area. "/psychologist" (singular) is the logged-in psychologist's own
 * space; "/psychologists" (plural) is the public directory. The frontend will mirror this split.
 */
@RestController
@RequestMapping("/api/v1/psychologist")
@PreAuthorize("hasRole('PSYCHOLOGIST')") // applies to every method in this controller
public class PsychologistDashboardController {

    private final PsychologistService service;

    public PsychologistDashboardController(PsychologistService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(@AuthenticationPrincipal Jwt jwt) {
        return service.dashboardFor(Long.valueOf(jwt.getSubject()));
    }
}
