package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.FmeaItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FmeaItemRepository extends JpaRepository<FmeaItem, Long> {

    @Query("SELECT i FROM FmeaItem i LEFT JOIN FETCH i.defectType " +
            "WHERE i.document.id = :documentId ORDER BY i.sortOrder ASC, i.id ASC")
    List<FmeaItem> findByDocumentIdOrdered(@Param("documentId") Long documentId);

    long countByDocumentId(Long documentId);

    /** Item FMEA untuk Risk Analysis, semua part atau satu part saja. */
    @Query("SELECT i FROM FmeaItem i JOIN FETCH i.document d JOIN FETCH d.part LEFT JOIN FETCH i.defectType " +
            "WHERE (:partId IS NULL OR d.part.id = :partId)")
    List<FmeaItem> findForRiskAnalysis(@Param("partId") Long partId);

    /** Ringkasan per dokumen: [documentId, jumlah item, RPN tertinggi, S tertinggi]. */
    @Query("SELECT i.document.id, COUNT(i), MAX(i.rpn), MAX(i.severity) FROM FmeaItem i GROUP BY i.document.id")
    List<Object[]> summarizeByDocument();
}
