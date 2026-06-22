package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationEmployeeDTO {
    private String employeeName;
    private String idCard;
    private String jobCategoryName;
    private Integer insuredMonths;
    private Integer onJobMonths;
    private Boolean isNewHire;
}
