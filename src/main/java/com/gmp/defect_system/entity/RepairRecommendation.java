package com.gmp.defect_system.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** Library penyebab dan tindakan perbaikan per part, proses, dan jenis defect. */
@Entity
@Table(name = "repair_recommendations", indexes = {
        @Index(name = "idx_repair_rec_defect_type", columnList = "defect_type_id"),
        @Index(name = "idx_repair_rec_part", columnList = "part_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_no", length = 10)
    private String sourceNo; // nomor urut part di file sumber

    @Column(name = "part_name", length = 150)
    private String partName;

    @Column(name = "part_number", length = 60)
    private String partNumber;

    @ManyToOne
    @JoinColumn(name = "part_id")
    private Part part; // boleh null bila part number tidak ada di master part

    @Column(nullable = false, length = 100)
    private String proses;

    @Column(name = "defect_name", nullable = false, length = 100)
    private String defectName;

    @ManyToOne
    @JoinColumn(name = "defect_type_id")
    private DefectType defectType; // boleh null bila jenis defect tidak ada di master

    @Column(nullable = false, columnDefinition = "TEXT")
    private String penyebab;

    @Column(name = "tindakan_perbaikan", nullable = false, columnDefinition = "TEXT")
    private String tindakanPerbaikan;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
