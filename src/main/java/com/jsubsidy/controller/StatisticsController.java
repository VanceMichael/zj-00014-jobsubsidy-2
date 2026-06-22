package com.jsubsidy.controller;

import com.jsubsidy.dto.ApiResult;
import com.jsubsidy.dto.StatisticsDTO;
import com.jsubsidy.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping("/by-policy-type")
    public ApiResult<List<StatisticsDTO>> byPolicyType() {
        return ApiResult.success(statisticsService.statsByPolicyType());
    }

    @GetMapping("/by-employer-scale")
    public ApiResult<List<StatisticsDTO>> byEmployerScale() {
        return ApiResult.success(statisticsService.statsByEmployerScale());
    }
}
