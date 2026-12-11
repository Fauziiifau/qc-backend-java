package com.gmp.defect_system.dto;

import com.gmp.defect_system.entity.FmeaDocument;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Dokumen FMEA lengkap dengan item-itemnya. */
public record FmeaDocumentResponse(
        Long id,
        String fmeaNumber,
        Long partId,
        String partName,
        String itemNumber,
        String processResponsibility,
        LocalDate keyDate,
        String modelYears,
        String customer,
        String preparedBy,
        String coreTeam,
        LocalDate fmeaDate,
        String revision,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<FmeaItemResponse> items
) {
    public static FmeaDocumentResponse from(FmeaDocument d, List<FmeaItemResponse> items) {
        return new FmeaDocumentResponse(d.getId(), d.getFmeaNumber(), d.getPart().getId(),
                d.getPart().getPartName(), d.getItemNumber(), d.getProcessResponsibility(), d.getKeyDate(),
                d.getModelYears(), d.getCustomer(), d.getPreparedBy(), d.getCoreTeam(), d.getFmeaDate(),
                d.getRevision(), d.getCreatedBy(), d.getCreatedAt(), d.getUpdatedAt(), items);
    }
}
