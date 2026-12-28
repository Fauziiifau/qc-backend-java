package com.gmp.defect_system.dto;

import java.util.List;

/** Pilihan filter tab Rekomendasi Perbaikan dan saran proses di form item FMEA. */
public record RecommendationOptions(List<PartOption> parts, List<String> proses, List<String> defects) {
    public record PartOption(String partNumber, String partName) {}
}
