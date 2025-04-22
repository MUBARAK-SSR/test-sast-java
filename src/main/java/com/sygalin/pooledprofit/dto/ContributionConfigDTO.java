package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ContributionConfigDTO {
    private Long contributionConfigId;
    @NotNull(message = "This field must not be null")
    private String maxPartNumber;
    @NotNull(message = "This field must not be null")
    private BigDecimal amountPerShare;
    @NotNull(message = "This field must not be null")
    private Long minValuePerFraction;
    @NotNull(message = "This field must not be null")
    private Long cycleId;

    public ContributionConfigDTO(Long contributionConfigId, String maxPartNumber, BigDecimal amountPerShare, Long minValuePerFraction) {
        this.contributionConfigId = contributionConfigId;
        this.maxPartNumber = maxPartNumber;
        this.amountPerShare = amountPerShare;
        this.minValuePerFraction = minValuePerFraction;
    }
}
