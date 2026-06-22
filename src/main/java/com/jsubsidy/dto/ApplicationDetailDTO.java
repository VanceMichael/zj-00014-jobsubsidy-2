package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDetailDTO {
    private Long id;
    private String employerName;
    private String socialCreditCode;
    private String policyName;
    private String policyType;
    private String period;
    private String status;
    private BigDecimal totalAmount;
    private Integer correctionCount;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<ConditionCheckResultDTO> checkResults;
    private List<ApplicationFlowDTO> flows;
    private List<ApplicationEmployeeDTO> employees;
}
