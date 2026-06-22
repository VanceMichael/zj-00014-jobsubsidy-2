package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateClaimWarningDTO {
    private String idCard;
    private String employeeName;
    private Integer claimCount;
    private List<ClaimRecord> claims;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClaimRecord {
        private Long applicationId;
        private String employerName;
        private String policyName;
        private String period;
        private String status;
    }
}
