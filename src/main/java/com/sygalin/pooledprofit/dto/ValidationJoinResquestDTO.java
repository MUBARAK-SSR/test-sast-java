package com.sygalin.pooledprofit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data @Builder
public class ValidationJoinResquestDTO {
   private Long requestId;
   private float desiredNumberUnits;
   private boolean response;
}
