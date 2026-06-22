package com.jsubsidy.controller;

import com.jsubsidy.dto.ApiResult;
import com.jsubsidy.dto.ApplicationDetailDTO;
import com.jsubsidy.dto.ApplicationReviewDTO;
import com.jsubsidy.dto.ApplicationSubmitDTO;
import com.jsubsidy.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping("/submit")
    public ApiResult<ApplicationDetailDTO> submit(@Valid @RequestBody ApplicationSubmitDTO dto) {
        return ApiResult.success(applicationService.submit(dto));
    }

    @GetMapping
    public ApiResult<List<ApplicationDetailDTO>> list() {
        return ApiResult.success(applicationService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResult<ApplicationDetailDTO> detail(@PathVariable Long id) {
        return ApiResult.success(applicationService.getDetail(id));
    }

    @PostMapping("/first-review-pass")
    public ApiResult<ApplicationDetailDTO> firstReviewPass(@Valid @RequestBody ApplicationReviewDTO dto) {
        return ApiResult.success(applicationService.firstReviewPass(dto.getApplicationId(), dto.getOperator(), dto.getComment()));
    }

    @PostMapping("/re-review-pass")
    public ApiResult<ApplicationDetailDTO> reReviewPass(@Valid @RequestBody ApplicationReviewDTO dto) {
        return ApiResult.success(applicationService.reReviewPass(dto.getApplicationId(), dto.getOperator(), dto.getComment()));
    }

    @PostMapping("/approve")
    public ApiResult<ApplicationDetailDTO> approve(@Valid @RequestBody ApplicationReviewDTO dto) {
        return ApiResult.success(applicationService.approve(dto.getApplicationId(), dto.getOperator(), dto.getComment()));
    }

    @PostMapping("/disburse")
    public ApiResult<ApplicationDetailDTO> disburse(@Valid @RequestBody ApplicationReviewDTO dto) {
        return ApiResult.success(applicationService.disburse(dto.getApplicationId(), dto.getOperator(), dto.getComment()));
    }

    @PostMapping("/reject")
    public ApiResult<ApplicationDetailDTO> reject(@Valid @RequestBody ApplicationReviewDTO dto) {
        return ApiResult.success(applicationService.reject(dto.getApplicationId(), dto.getOperator(), dto.getRejectReason()));
    }

    @PostMapping("/{id}/correct")
    public ApiResult<ApplicationDetailDTO> correctAndResubmit(@PathVariable Long id, @RequestBody List<com.jsubsidy.dto.EmployeeInfoDTO> employees) {
        return ApiResult.success(applicationService.correctAndResubmit(id, employees));
    }
}
