package com.gmp.defect_system.dto;

/** Satu item FMEA di tabel prioritas Risk Analysis, digabung dengan data NG / Pareto bila terhubung. */
public record RiskItemRow(
        int priorityRank,
        Long itemId,
        Long documentId,
        String fmeaNumber,
        Long partId,
        String partName,
        String processFunction,
        String potentialFailureMode,
        Long defectTypeId,
        String defectName,
        long ngQuantity,
        Double cumulativePercentage,
        boolean paretoCandidate,
        Integer severity,
        Integer occurrence,
        Integer detection,
        Integer rpn,
        boolean severityFlag,
        boolean occurrenceFlag,
        String recommendedAction,
        String pokaYoke,
        String validationStatus
) {}
