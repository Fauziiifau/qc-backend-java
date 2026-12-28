package com.gmp.defect_system.dto;

import com.gmp.defect_system.entity.FmeaAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Satu tindakan perbaikan beserta perbandingan sebelum/sesudah.
 * detectionOnly = true bila S dan O tidak berubah dan hanya D yang turun (kurang dianjurkan oleh panduan).
 */
public record FmeaActionResponse(
        Long id,
        Long itemId,
        String actionTaken,
        String pic,
        LocalDate targetDate,
        String status,
        LocalDate completedDate,
        Integer severityBefore,
        Integer occurrenceBefore,
        Integer detectionBefore,
        Integer rpnBefore,
        Integer severityAfter,
        Integer occurrenceAfter,
        Integer detectionAfter,
        Integer rpnAfter,
        boolean detectionOnly,
        String createdBy,
        LocalDateTime createdAt
) {
    public static FmeaActionResponse from(FmeaAction a) {
        boolean detectionOnly = FmeaAction.STATUS_DONE.equals(a.getStatus())
                && a.getSeverityBefore() != null && a.getSeverityBefore().equals(a.getSeverityAfter())
                && a.getOccurrenceBefore() != null && a.getOccurrenceBefore().equals(a.getOccurrenceAfter())
                && a.getDetectionBefore() != null && a.getDetectionAfter() != null
                && a.getDetectionAfter() < a.getDetectionBefore();
        return new FmeaActionResponse(a.getId(), a.getItem().getId(), a.getActionTaken(), a.getPic(), a.getTargetDate(),
                a.getStatus(), a.getCompletedDate(), a.getSeverityBefore(), a.getOccurrenceBefore(),
                a.getDetectionBefore(), a.getRpnBefore(), a.getSeverityAfter(), a.getOccurrenceAfter(),
                a.getDetectionAfter(), a.getRpnAfter(), detectionOnly, a.getCreatedBy(), a.getCreatedAt());
    }
}
