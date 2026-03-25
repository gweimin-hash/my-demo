package com.sunshine.banking.models;

import java.time.LocalDateTime;

public record AuditLogDTO(Long ID, AuditType auditType,Long transactionId, String description, String createdBy, LocalDateTime createdAt ){}
