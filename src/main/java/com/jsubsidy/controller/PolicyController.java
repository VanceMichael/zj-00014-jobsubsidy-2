package com.jsubsidy.controller;

import com.jsubsidy.dto.ApiResult;
import com.jsubsidy.entity.JobCategory;
import com.jsubsidy.entity.PolicyType;
import com.jsubsidy.entity.SubsidyPolicy;
import com.jsubsidy.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {
    private final PolicyService policyService;

    @GetMapping
    public ApiResult<List<SubsidyPolicy>> list() {
        return ApiResult.success(policyService.findAll());
    }

    @GetMapping("/active")
    public ApiResult<List<SubsidyPolicy>> listActive() {
        return ApiResult.success(policyService.findActive());
    }

    @GetMapping("/{id}")
    public ApiResult<SubsidyPolicy> detail(@PathVariable Long id) {
        return ApiResult.success(policyService.findById(id));
    }

    @GetMapping("/type/{type}")
    public ApiResult<List<SubsidyPolicy>> listByType(@PathVariable PolicyType type) {
        return ApiResult.success(policyService.findByType(type));
    }

    @PostMapping
    public ApiResult<SubsidyPolicy> create(@RequestBody SubsidyPolicy policy) {
        return ApiResult.success(policyService.save(policy));
    }
}
