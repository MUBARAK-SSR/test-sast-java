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
    @Size(min=0, max=4, message = "The value must not be less than 0 and greater than 4")
    private int maxPartNumber;
    private BigDecimal amountPerShare;
    @NotNull(message = "This field must not be null")
    private Long minValuePerFraction;
    private CycleDTO cycle;
}
