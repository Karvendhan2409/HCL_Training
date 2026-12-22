package com.hcl.training.security.controller;

import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/public/info")
    public Map<String, String> publicInfo() {
        return Map.of("message", "This endpoint is public");
    }

    @GetMapping("/student/profile")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public Map<String, String> studentProfile() {
        return Map.of("message", "Authenticated student profile");
    }

    @GetMapping("/admin/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminReports() {
        return Map.of("message", "Administrator report");
    }
}
