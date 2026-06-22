package com.jsubsidy.repository;

import com.jsubsidy.entity.ApplicationFlow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationFlowRepository extends JpaRepository<ApplicationFlow, Long> {
    List<ApplicationFlow> findByApplicationIdOrderByCreateTimeAsc(Long applicationId);
}
