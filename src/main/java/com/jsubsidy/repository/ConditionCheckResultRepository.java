package com.jsubsidy.repository;

import com.jsubsidy.entity.ConditionCheckResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConditionCheckResultRepository extends JpaRepository<ConditionCheckResult, Long> {
    List<ConditionCheckResult> findByApplicationId(Long applicationId);
}
