package com.sygalin.pooledprofit.dto.system;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Builder @Data
public class StatusResponseDTO {
    private Long statusId;
    private String designation;
}
