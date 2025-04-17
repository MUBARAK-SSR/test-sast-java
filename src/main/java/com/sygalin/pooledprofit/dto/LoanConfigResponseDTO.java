package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoanConfigResponseDTO {
    private Long loanConfigId;
    private Long duration;
    private Float interestRate;
    private CycleDTO cycle;
}
