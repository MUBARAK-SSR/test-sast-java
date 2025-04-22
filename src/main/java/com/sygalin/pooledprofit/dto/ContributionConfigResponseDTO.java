package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ContributionConfigResponseDTO {
    private Long contributionConfigId;
    private int maxPartNumber;
    private BigDecimal amountPerShare;
    private Long minValuePerFraction;
    private CycleDTO cycle;
}
