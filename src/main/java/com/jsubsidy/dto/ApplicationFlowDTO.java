package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationFlowDTO {
    private String fromStatus;
    private String toStatus;
    private String operator;
    private String comment;
    private LocalDateTime createTime;
}
