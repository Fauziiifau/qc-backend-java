package com.gmp.defect_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Riwayat tindakan perbaikan per item FMEA (kolom Action Results di formulir). */
@Entity
@Table(name = "fmea_actions", indexes = @Index(name = "idx_fmea_actions_item", columnList = "item_id"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FmeaAction {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_DONE = "DONE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private FmeaItem item;

    @Column(name = "action_taken", nullable = false, columnDefinition = "TEXT")
    private String actionTaken;

    @Column(length = 100)
    private String pic;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(nullable = false, length = 20)
    private String status = STATUS_OPEN; // OPEN, IN_PROGRESS, DONE

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Min(1) @Max(10)
    @Column(name = "severity_after")
    private Integer severityAfter;

    @Min(1) @Max(10)
    @Column(name = "occurrence_after")
    private Integer occurrenceAfter;

    @Min(1) @Max(10)
    @Column(name = "detection_after")
    private Integer detectionAfter;

    @Column(name = "rpn_after")
    private Integer rpnAfter;

    // Nilai item saat tindakan selesai, supaya perbandingan sebelum/sesudah tidak bergeser bila item direvisi.
    @Column(name = "severity_before")
    private Integer severityBefore;

    @Column(name = "occurrence_before")
    private Integer occurrenceBefore;

    @Column(name = "detection_before")
    private Integer detectionBefore;

    @Column(name = "rpn_before")
    private Integer rpnBefore;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
