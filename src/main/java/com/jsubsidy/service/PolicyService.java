package com.jsubsidy.service;

import com.jsubsidy.entity.PolicyType;
import com.jsubsidy.entity.SubsidyPolicy;
import com.jsubsidy.repository.SubsidyPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {
    private final SubsidyPolicyRepository policyRepository;

    public List<SubsidyPolicy> findAll() {
        return policyRepository.findAll();
    }

    public List<SubsidyPolicy> findActive() {
        return policyRepository.findByActiveTrue();
    }

    public SubsidyPolicy findById(Long id) {
        return policyRepository.findById(id).orElseThrow(() -> new RuntimeException("政策不存在: " + id));
    }

    public List<SubsidyPolicy> findByType(PolicyType type) {
        return policyRepository.findByType(type);
    }

    public SubsidyPolicy save(SubsidyPolicy policy) {
        return policyRepository.save(policy);
    }
}
