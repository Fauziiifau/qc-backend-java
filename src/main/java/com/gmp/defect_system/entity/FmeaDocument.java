package com.gmp.defect_system.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Header dokumen FMEA proses, mengikuti formulir FMEA perusahaan. */
@Entity
@Table(name = "fmea_documents", indexes = @Index(name = "idx_fmea_documents_part", columnList = "part_id"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FmeaDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tidak unique: dokumen contoh perusahaan memakai nomor yang sama.
    @Column(name = "fmea_number", nullable = false, length = 50)
    private String fmeaNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    @Column(name = "item_number", length = 50)
    private String itemNumber;

    @Column(name = "process_responsibility", length = 150)
    private String processResponsibility;

    @Column(name = "key_date")
    private LocalDate keyDate;

    @Column(name = "model_years", length = 50)
    private String modelYears;

    @Column(length = 100)
    private String customer;

    @Column(name = "prepared_by", length = 100)
    private String preparedBy;

    @Column(name = "core_team", length = 255)
    private String coreTeam;

    @Column(name = "fmea_date")
    private LocalDate fmeaDate;

    @Column(length = 20)
    private String revision;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
