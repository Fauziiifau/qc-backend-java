package com.gmp.defect_system.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Satu baris di daftar dokumen FMEA. */
public record FmeaDocumentSummary(
        Long id,
        String fmeaNumber,
        Long partId,
        String partName,
        String itemNumber,
        String customer,
        LocalDate fmeaDate,
        String revision,
        long itemCount,
        Integer maxRpn,
        Integer maxSeverity,
        LocalDateTime createdAt
) {}
