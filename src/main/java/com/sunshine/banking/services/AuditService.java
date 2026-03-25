package com.sunshine.banking.services;


import com.sunshine.banking.entities.AuditLog;
import com.sunshine.banking.models.AuditLogDTO;
import com.sunshine.banking.models.AuditType;
import com.sunshine.banking.models.StatementDTO;
import com.sunshine.banking.repositories.AuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditService {
    private final AuditRepository auditRepository;

    @Transactional
    public void  createAuditLog(AuditType type, Long transactionId, String description, String createdBy){
        AuditLog audit = new AuditLog();
        audit.setAuditType(type);
        audit.setTransactionId(transactionId);
        audit.setDescription(description);
        audit.setCreatedBy(createdBy);
        auditRepository.save(audit);
        log.debug(String.format("Auditing Log created for transaction Id %d.", transactionId));
    }

    @Transactional(readOnly = true)
    public List<AuditLogDTO> loadAllAuditLogs() {
        List<AuditLog> auditLogsInDB = auditRepository.findAll();
        return auditLogsInDB.stream().map(
                t-> new AuditLogDTO(t.getId(), t.getAuditType(),t.getTransactionId(), t.getDescription(), t.getCreatedBy(), t.getCreatedAt()))
                .toList();
    }
}
