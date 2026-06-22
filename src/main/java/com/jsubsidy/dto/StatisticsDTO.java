package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsDTO {
    private String dimension;
    private String dimensionValue;
    private Long totalApplications;
    private Long approvedApplications;
    private Long rejectedApplications;
    private BigDecimal approvalRate;
    private BigDecimal totalSubsidyAmount;
}
