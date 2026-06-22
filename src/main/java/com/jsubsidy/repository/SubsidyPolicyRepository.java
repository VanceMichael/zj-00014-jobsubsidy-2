package com.jsubsidy.repository;

import com.jsubsidy.entity.PolicyType;
import com.jsubsidy.entity.SubsidyPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubsidyPolicyRepository extends JpaRepository<SubsidyPolicy, Long> {
    List<SubsidyPolicy> findByType(PolicyType type);
    List<SubsidyPolicy> findByActiveTrue();
    Optional<SubsidyPolicy> findByNameAndPeriod(String name, String period);
    List<SubsidyPolicy> findByMutualExclusionGroupAndActiveTrue(String mutualExclusionGroup);
}
