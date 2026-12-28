package com.gmp.defect_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Satu baris failure mode pada dokumen FMEA (kolom body formulir). */
@Entity
@Table(name = "fmea_items", indexes = {
        @Index(name = "idx_fmea_items_document", columnList = "document_id"),
        @Index(name = "idx_fmea_items_defect_type", columnList = "defect_type_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FmeaItem {

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_VALIDATED = "VALIDATED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private FmeaDocument document;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "process_function", nullable = false, length = 150)
    private String processFunction;

    @Column(columnDefinition = "TEXT")
    private String requirement;

    @Column(name = "potential_failure_mode", nullable = false, columnDefinition = "TEXT")
    private String potentialFailureMode;

    @Column(name = "potential_effect", columnDefinition = "TEXT")
    private String potentialEffect;

    @Min(1) @Max(10)
    @Column(nullable = false)
    private Integer severity;

    @Column(length = 20)
    private String classification;

    @Column(name = "potential_cause", columnDefinition = "TEXT")
    private String potentialCause;

    @Column(name = "control_preventive", columnDefinition = "TEXT")
    private String controlPreventive;

    @Min(1) @Max(10)
    @Column(nullable = false)
    private Integer occurrence;

    @Column(name = "control_detection", columnDefinition = "TEXT")
    private String controlDetection;

    @Min(1) @Max(10)
    @Column(nullable = false)
    private Integer detection;

    @Column(nullable = false)
    private Integer rpn; // S x O x D, selalu dihitung di server

    @Column(name = "recommended_action", columnDefinition = "TEXT")
    private String recommendedAction;

    @Column(length = 150)
    private String responsibility;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "poka_yoke", columnDefinition = "TEXT")
    private String pokaYoke; // diisi manual oleh admin/QC per failure mode

    @ManyToOne
    @JoinColumn(name = "defect_type_id")
    private DefectType defectType; // penghubung ke data NG, boleh null

    @Column(name = "validation_status", nullable = false, length = 20)
    private String validationStatus = STATUS_DRAFT;

    @Column(name = "validated_by", length = 100)
    private String validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
