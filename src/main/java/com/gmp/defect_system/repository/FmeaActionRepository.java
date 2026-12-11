package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.FmeaAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FmeaActionRepository extends JpaRepository<FmeaAction, Long> {

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM FmeaAction a WHERE a.item.id = :itemId")
    void deleteByItemId(@Param("itemId") Long itemId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM FmeaAction a WHERE a.item.id IN (SELECT i.id FROM FmeaItem i WHERE i.document.id = :documentId)")
    void deleteByDocumentId(@Param("documentId") Long documentId);
}
