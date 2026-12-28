package com.gmp.defect_system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Isian satu baris item FMEA. RPN tidak diterima dari client, selalu dihitung server. */
public record FmeaItemRequest(
        Integer sortOrder,
        @NotBlank(message = "Process Function wajib diisi") @Size(max = 150, message = "Process Function maksimal 150 karakter")
        String processFunction,
        String requirement,
        @NotBlank(message = "Potential Failure Mode wajib diisi")
        String potentialFailureMode,
        String potentialEffect,
        @NotNull(message = "Severity wajib dipilih")
        @Min(value = 1, message = "Severity harus 1 sampai 10") @Max(value = 10, message = "Severity harus 1 sampai 10")
        Integer severity,
        @Size(max = 20, message = "Classification maksimal 20 karakter")
        String classification,
        String potentialCause,
        String controlPreventive,
        @NotNull(message = "Occurrence wajib dipilih")
        @Min(value = 1, message = "Occurrence harus 1 sampai 10") @Max(value = 10, message = "Occurrence harus 1 sampai 10")
        Integer occurrence,
        String controlDetection,
        @NotNull(message = "Detection wajib dipilih")
        @Min(value = 1, message = "Detection harus 1 sampai 10") @Max(value = 10, message = "Detection harus 1 sampai 10")
        Integer detection,
        String recommendedAction,
        @Size(max = 150, message = "Responsibility maksimal 150 karakter")
        String responsibility,
        LocalDate targetDate,
        String pokaYoke,
        Long defectTypeId
) {}
