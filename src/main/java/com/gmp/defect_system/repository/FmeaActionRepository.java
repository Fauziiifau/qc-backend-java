package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.FmeaAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FmeaActionRepository extends JpaRepository<FmeaAction, Long> {

    @Query("SELECT a FROM FmeaAction a WHERE a.item.id = :itemId ORDER BY a.createdAt ASC, a.id ASC")
    List<FmeaAction> findHistory(@Param("itemId") Long itemId);

    @Query("SELECT a FROM FmeaAction a WHERE a.item.document.id = :documentId")
    List<FmeaAction> findByDocument(@Param("documentId") Long documentId);

    /** Tindakan DONE pada satu dokumen, terbaru lebih dahulu (untuk kolom Action Results). */
    @Query("SELECT a FROM FmeaAction a JOIN FETCH a.item i WHERE i.document.id = :documentId AND a.status = 'DONE' " +
            "ORDER BY a.completedDate DESC, a.id DESC")
    List<FmeaAction> findDoneByDocument(@Param("documentId") Long documentId);


}
