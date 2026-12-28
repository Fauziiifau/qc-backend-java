package com.gmp.defect_system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Isian tindakan perbaikan. Bila status DONE, tanggal selesai dan S/O/D sesudah wajib diisi. */
public record FmeaActionRequest(
        @NotBlank(message = "Action Taken wajib diisi")
        String actionTaken,
        @Size(max = 100, message = "PIC maksimal 100 karakter")
        String pic,
        LocalDate targetDate,
        @NotBlank(message = "Status wajib dipilih")
        @Pattern(regexp = "OPEN|IN_PROGRESS|DONE", message = "Status harus Open, In Progress, atau Done")
        String status,
        LocalDate completedDate,
        @Min(value = 1, message = "Severity sesudah harus 1 sampai 10") @Max(value = 10, message = "Severity sesudah harus 1 sampai 10")
        Integer severityAfter,
        @Min(value = 1, message = "Occurrence sesudah harus 1 sampai 10") @Max(value = 10, message = "Occurrence sesudah harus 1 sampai 10")
        Integer occurrenceAfter,
        @Min(value = 1, message = "Detection sesudah harus 1 sampai 10") @Max(value = 10, message = "Detection sesudah harus 1 sampai 10")
        Integer detectionAfter
) {}
