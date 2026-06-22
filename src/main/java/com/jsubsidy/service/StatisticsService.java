package com.jsubsidy.service;

import com.jsubsidy.dto.StatisticsDTO;
import com.jsubsidy.entity.*;
import com.jsubsidy.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final ApplicationRepository applicationRepository;

    public List<StatisticsDTO> statsByPolicyType() {
        List<Application> all = applicationRepository.findAll();
        Map<PolicyType, List<Application>> grouped = all.stream()
                .collect(Collectors.groupingBy(a -> a.getPolicy().getType()));

        List<StatisticsDTO> result = new ArrayList<>();
        for (Map.Entry<PolicyType, List<Application>> entry : grouped.entrySet()) {
            result.add(buildStats("政策类型", entry.getKey().name(), entry.getValue()));
        }
        return result;
    }

    public List<StatisticsDTO> statsByEmployerScale() {
        List<Application> all = applicationRepository.findAll();
        Map<EmployerScale, List<Application>> grouped = all.stream()
                .collect(Collectors.groupingBy(a -> a.getEmployer().getScale()));

        List<StatisticsDTO> result = new ArrayList<>();
        for (Map.Entry<EmployerScale, List<Application>> entry : grouped.entrySet()) {
            result.add(buildStats("单位规模", entry.getKey().name(), entry.getValue()));
        }
        return result;
    }

    private StatisticsDTO buildStats(String dimension, String value, List<Application> apps) {
        long total = apps.size();
        long approved = apps.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.PENDING_DISBURSEMENT
                        || a.getStatus() == ApplicationStatus.DISBURSED)
                .count();
        long rejected = apps.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.REJECTED)
                .count();
        BigDecimal rate = total > 0
                ? BigDecimal.valueOf(approved).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        BigDecimal totalAmount = apps.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.DISBURSED)
                .map(Application::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return StatisticsDTO.builder()
                .dimension(dimension)
                .dimensionValue(value)
                .totalApplications(total)
                .approvedApplications(approved)
                .rejectedApplications(rejected)
                .approvalRate(rate.setScale(2, RoundingMode.HALF_UP))
                .totalSubsidyAmount(totalAmount.setScale(2, RoundingMode.HALF_UP))
                .build();
    }
}
