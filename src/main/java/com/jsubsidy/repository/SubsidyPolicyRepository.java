package com.jsubsidy.repository;

import com.jsubsidy.entity.PolicyType;
import com.jsubsidy.entity.SubsidyPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubsidyPolicyRepository extends JpaRepository<SubsidyPolicy, Long> {
    List<SubsidyPolicy> findByType(PolicyType type);
    List<SubsidyPolicy> findByActiveTrue();
}
