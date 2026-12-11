package com.gmp.defect_system.dto;

import com.gmp.defect_system.entity.RepairRecommendation;

import java.time.LocalDateTime;

public record RepairRecommendationResponse(
        Long id,
        String sourceNo,
        Long partId,
        String partName,
        String partNumber,
        String proses,
        Long defectTypeId,
        String defectName,
        String penyebab,
        String tindakanPerbaikan,
        String updatedBy,
        LocalDateTime updatedAt
) {
    public static RepairRecommendationResponse from(RepairRecommendation r) {
        return new RepairRecommendationResponse(r.getId(), r.getSourceNo(),
                r.getPart() == null ? null : r.getPart().getId(), r.getPartName(), r.getPartNumber(), r.getProses(),
                r.getDefectType() == null ? null : r.getDefectType().getId(), r.getDefectName(), r.getPenyebab(),
                r.getTindakanPerbaikan(), r.getUpdatedBy(), r.getUpdatedAt());
    }
}
