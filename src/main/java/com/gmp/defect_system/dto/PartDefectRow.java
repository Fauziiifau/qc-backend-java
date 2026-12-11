package com.gmp.defect_system.dto;

/** Hasil agregasi NG per part dan jenis defect (dengan ID) untuk Pareto Risk Analysis. */
public record PartDefectRow(
        Long partId,
        String partName,
        String partNumber,
        Long defectTypeId,
        String defectName,
        Long quantity
) {}
