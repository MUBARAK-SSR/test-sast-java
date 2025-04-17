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
public class ContributionConfigDTO {
    private Long contributionConfigId;
    @NotNull(message = "This field must not be null")
    @Size(min=0, max=4, message = "The value must not be less than 0 and greater than 4")
    private String maxPartNumber;
    @NotNull(message = "This field must not be null")
    private BigDecimal amountPerShare;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "This value must not be less than 0")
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
