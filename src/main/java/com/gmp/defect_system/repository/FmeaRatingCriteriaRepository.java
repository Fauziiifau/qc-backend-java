package com.gmp.defect_system.repository;

import com.gmp.defect_system.entity.FmeaRatingCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FmeaRatingCriteriaRepository extends JpaRepository<FmeaRatingCriteria, Long> {
    List<FmeaRatingCriteria> findAllByOrderByTypeAscRatingDesc();
}
