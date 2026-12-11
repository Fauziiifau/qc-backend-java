package com.gmp.defect_system.dto;

/**
 * Hasil auto-isi Potential Cause dan Recommended Action.
 * matchLevel: PART (part + proses + defect), PROSES_DEFECT (proses + defect saja), NONE (tidak ada).
 */
public record RecommendationSuggestion(String matchLevel, Long recommendationId, String penyebab, String tindakanPerbaikan) {

    public static RecommendationSuggestion none() {
        return new RecommendationSuggestion("NONE", null, null, null);
    }
}
