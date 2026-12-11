package com.gmp.defect_system.entity;

import jakarta.persistence.*;
import lombok.*;

/** Tabel peringkat 1-10 Severity, Occurrence, Detection sesuai instruksi kerja FMEA perusahaan. */
@Entity
@Table(name = "fmea_rating_criteria",
        uniqueConstraints = @UniqueConstraint(name = "uk_fmea_rating_criteria_type_rating", columnNames = {"type", "rating"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FmeaRatingCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1)
    private String type; // S = Severity, O = Occurrence, D = Detection

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "category_label", length = 100)
    private String categoryLabel; // contoh: SANGAT PARAH, Tinggi

    @Column(columnDefinition = "TEXT")
    private String description;
}
