package com.gmp.defect_system.dto;

import com.gmp.defect_system.entity.FmeaItem;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FmeaItemResponse(
        Long id,
        Long documentId,
        Integer sortOrder,
        String processFunction,
        String requirement,
        String potentialFailureMode,
        String potentialEffect,
        Integer severity,
        String classification,
        String potentialCause,
        String controlPreventive,
        Integer occurrence,
        String controlDetection,
        Integer detection,
        Integer rpn,
        String recommendedAction,
        String responsibility,
        LocalDate targetDate,
        String pokaYoke,
        Long defectTypeId,
        String defectTypeName,
        String validationStatus,
        String validatedBy,
        LocalDateTime validatedAt,
        String createdBy,
        LocalDateTime updatedAt,
        FmeaActionResponse actionResult // tindakan DONE terakhir (kolom Action Results), boleh null
) {
    public static FmeaItemResponse from(FmeaItem i) {
        return from(i, null);
    }

    public static FmeaItemResponse from(FmeaItem i, FmeaActionResponse actionResult) {
        return new FmeaItemResponse(i.getId(), i.getDocument().getId(), i.getSortOrder(), i.getProcessFunction(),
                i.getRequirement(), i.getPotentialFailureMode(), i.getPotentialEffect(), i.getSeverity(),
                i.getClassification(), i.getPotentialCause(), i.getControlPreventive(), i.getOccurrence(),
                i.getControlDetection(), i.getDetection(), i.getRpn(), i.getRecommendedAction(), i.getResponsibility(),
                i.getTargetDate(), i.getPokaYoke(),
                i.getDefectType() == null ? null : i.getDefectType().getId(),
                i.getDefectType() == null ? null : i.getDefectType().getName(),
                i.getValidationStatus(), i.getValidatedBy(), i.getValidatedAt(), i.getCreatedBy(), i.getUpdatedAt(),
                actionResult);
    }
}
