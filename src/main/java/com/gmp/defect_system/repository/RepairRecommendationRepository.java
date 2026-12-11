package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.RepairRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRecommendationRepository extends JpaRepository<RepairRecommendation, Long> {

    /** Pencarian + filter di server. Parameter teks sudah diubah ke huruf kecil oleh service. */
    @Query(value = "SELECT r FROM RepairRecommendation r LEFT JOIN FETCH r.part LEFT JOIN FETCH r.defectType " +
            "WHERE (:q IS NULL OR LOWER(r.partName) LIKE :q OR LOWER(r.partNumber) LIKE :q OR LOWER(r.proses) LIKE :q " +
            "   OR LOWER(r.defectName) LIKE :q OR LOWER(r.penyebab) LIKE :q OR LOWER(r.tindakanPerbaikan) LIKE :q) " +
            "AND (:partNumber IS NULL OR LOWER(TRIM(r.partNumber)) = :partNumber) " +
            "AND (:proses IS NULL OR LOWER(TRIM(r.proses)) = :proses) " +
            "AND (:defect IS NULL OR LOWER(TRIM(r.defectName)) = :defect)",
            countQuery = "SELECT COUNT(r) FROM RepairRecommendation r " +
            "WHERE (:q IS NULL OR LOWER(r.partName) LIKE :q OR LOWER(r.partNumber) LIKE :q OR LOWER(r.proses) LIKE :q " +
            "   OR LOWER(r.defectName) LIKE :q OR LOWER(r.penyebab) LIKE :q OR LOWER(r.tindakanPerbaikan) LIKE :q) " +
            "AND (:partNumber IS NULL OR LOWER(TRIM(r.partNumber)) = :partNumber) " +
            "AND (:proses IS NULL OR LOWER(TRIM(r.proses)) = :proses) " +
            "AND (:defect IS NULL OR LOWER(TRIM(r.defectName)) = :defect)")
    Page<RepairRecommendation> search(@Param("q") String q, @Param("partNumber") String partNumber,
                                      @Param("proses") String proses, @Param("defect") String defect,
                                      Pageable pageable);

    /** Kandidat auto-isi: baris dengan defect type tersebut, atau tanpa defect type (dicocokkan lewat nama). */
    @Query("SELECT r FROM RepairRecommendation r LEFT JOIN FETCH r.part " +
            "WHERE r.defectType.id = :defectTypeId OR r.defectType IS NULL ORDER BY r.id ASC")
    List<RepairRecommendation> findCandidates(@Param("defectTypeId") Long defectTypeId);

    @Query("SELECT DISTINCT r.proses FROM RepairRecommendation r ORDER BY r.proses")
    List<String> findDistinctProses();

    @Query("SELECT DISTINCT r.defectName FROM RepairRecommendation r ORDER BY r.defectName")
    List<String> findDistinctDefectNames();

    @Query("SELECT DISTINCT r.partNumber, r.partName FROM RepairRecommendation r WHERE r.partNumber IS NOT NULL ORDER BY r.partName")
    List<Object[]> findDistinctParts();
}
