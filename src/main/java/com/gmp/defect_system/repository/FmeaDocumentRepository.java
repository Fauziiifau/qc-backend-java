package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.FmeaDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FmeaDocumentRepository extends JpaRepository<FmeaDocument, Long> {

    @Query("SELECT d FROM FmeaDocument d JOIN FETCH d.part ORDER BY d.createdAt DESC, d.id DESC")
    List<FmeaDocument> findAllWithPart();

    /** Dokumen lain dengan nomor FMEA sama (abaikan huruf besar/kecil dan spasi di ujung). */
    @Query("SELECT d FROM FmeaDocument d JOIN FETCH d.part " +
            "WHERE LOWER(TRIM(d.fmeaNumber)) = :number AND (:excludeId IS NULL OR d.id <> :excludeId)")
    List<FmeaDocument> findSameNumber(@Param("number") String normalizedNumber, @Param("excludeId") Long excludeId);
}
