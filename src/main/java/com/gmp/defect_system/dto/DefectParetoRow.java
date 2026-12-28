package com.gmp.defect_system.dto;

/** Satu baris Pareto kombinasi part + jenis defect. */
public record DefectParetoRow(
        Long partId,
        String partName,
        String partNumber,
        Long defectTypeId,
        String defectName,
        long quantity,
        double percentage,
        double cumulativePercentage,
        boolean paretoCandidate
) {}
