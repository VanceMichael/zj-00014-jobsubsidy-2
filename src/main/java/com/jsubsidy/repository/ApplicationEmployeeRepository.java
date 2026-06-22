package com.jsubsidy.repository;

import com.jsubsidy.entity.ApplicationEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationEmployeeRepository extends JpaRepository<ApplicationEmployee, Long> {
    List<ApplicationEmployee> findByApplicationId(Long applicationId);

    @Query("SELECT ae.idCard FROM ApplicationEmployee ae WHERE ae.application.id = :applicationId")
    List<String> findIdCardsByApplicationId(@Param("applicationId") Long applicationId);

    @Query("SELECT ae FROM ApplicationEmployee ae WHERE ae.application.employer.id = :employerId AND ae.application.period = :period AND ae.application.policy.type IN :policyTypes")
    List<ApplicationEmployee> findByEmployerAndPeriodAndPolicyTypes(@Param("employerId") Long employerId, @Param("period") String period, @Param("policyTypes") List<com.jsubsidy.entity.PolicyType> policyTypes);
}
