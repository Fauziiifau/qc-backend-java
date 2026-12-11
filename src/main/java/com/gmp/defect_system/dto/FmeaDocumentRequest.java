package com.gmp.defect_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Isian header dokumen FMEA. Item Number diambil dari part number, tidak dikirim client. */
public record FmeaDocumentRequest(
        @NotBlank(message = "No. FMEA wajib diisi") @Size(max = 50, message = "No. FMEA maksimal 50 karakter")
        String fmeaNumber,
        @NotNull(message = "Item (part) wajib dipilih")
        Long partId,
        @Size(max = 150, message = "Process Responsibility maksimal 150 karakter")
        String processResponsibility,
        LocalDate keyDate,
        @Size(max = 50, message = "Model Years maksimal 50 karakter")
        String modelYears,
        @Size(max = 100, message = "Customer maksimal 100 karakter")
        String customer,
        @Size(max = 100, message = "Prepared by maksimal 100 karakter")
        String preparedBy,
        @Size(max = 255, message = "Core Team maksimal 255 karakter")
        String coreTeam,
        LocalDate fmeaDate,
        @Size(max = 20, message = "Rev maksimal 20 karakter")
        String revision
) {}
