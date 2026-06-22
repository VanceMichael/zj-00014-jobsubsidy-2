package com.jsubsidy.repository;

import com.jsubsidy.entity.Employer;
import com.jsubsidy.entity.EmployerScale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployerRepository extends JpaRepository<Employer, Long> {
    Optional<Employer> findBySocialCreditCode(String socialCreditCode);
    List<Employer> findByScale(EmployerScale scale);
}
