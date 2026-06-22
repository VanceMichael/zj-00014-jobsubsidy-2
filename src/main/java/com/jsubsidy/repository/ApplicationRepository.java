package com.jsubsidy.repository;

import com.jsubsidy.entity.Application;
import com.jsubsidy.entity.ApplicationStatus;
import com.jsubsidy.entity.EmployerScale;
import com.jsubsidy.entity.PolicyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByEmployerIdAndPolicyIdAndPeriod(Long employerId, Long policyId, String period);

    List<Application> findByEmployerId(Long employerId);

    List<Application> findByStatus(ApplicationStatus status);

    @Query("SELECT a FROM Application a WHERE a.policy.type = :policyType")
    List<Application> findByPolicyType(@Param("policyType") PolicyType policyType);

    @Query("SELECT a FROM Application a WHERE a.employer.scale = :scale")
    List<Application> findByEmployerScale(@Param("scale") EmployerScale scale);

    @Query("SELECT a FROM Application a WHERE a.employer.id IN (SELECT e.id FROM Employer e WHERE e.scale = :scale)")
    List<Application> findByScale(@Param("scale") EmployerScale scale);
}
