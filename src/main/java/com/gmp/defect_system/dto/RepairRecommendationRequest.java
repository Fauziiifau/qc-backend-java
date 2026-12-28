package com.gmp.defect_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Isian library rekomendasi. Bila partId diisi, nama dan nomor part diambil dari master part.
 * Bila defectTypeId diisi, nama defect diambil dari master jenis defect.
 */
public record RepairRecommendationRequest(
        Long partId,
        @Size(max = 60, message = "Part number maksimal 60 karakter")
        String partNumber,
        @Size(max = 150, message = "Nama part maksimal 150 karakter")
        String partName,
        @NotBlank(message = "Proses wajib diisi") @Size(max = 100, message = "Proses maksimal 100 karakter")
        String proses,
        Long defectTypeId,
        @Size(max = 100, message = "Jenis defect maksimal 100 karakter")
        String defectName,
        @NotBlank(message = "Penyebab wajib diisi")
        String penyebab,
        @NotBlank(message = "Tindakan perbaikan wajib diisi")
        String tindakanPerbaikan
) {}
