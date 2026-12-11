package com.gmp.defect_system.dto;

import java.time.LocalDate;
import java.util.List;

/** Gabungan Pareto defect (ng_data) dan item FMEA dengan aturan prioritas perusahaan. */
public record RiskAnalysisResponse(
        LocalDate startDate,
        LocalDate endDate,
        Long partId,
        long totalNg,
        Rules rules,
        List<DefectParetoRow> pareto,
        List<RiskItemRow> items,
        List<DefectParetoRow> uncoveredDefects
) {
    /** Ambang yang dipakai backend, ditampilkan juga di keterangan halaman. */
    public record Rules(int severityPriority, int occurrenceStrict, double paretoCutoff) {}
}
