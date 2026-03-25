package com.sunshine.banking.controllers;

import com.sunshine.banking.models.AuditLogDTO;
import com.sunshine.banking.models.StatementDTO;
import com.sunshine.banking.services.AuditService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auditing")
@Slf4j
@AllArgsConstructor
public class AuditsController{
    private final AuditService auditService;

    @GetMapping
    public List<AuditLogDTO> loadAllAuditLogs() {
        return auditService.loadAllAuditLogs();
    }

}
