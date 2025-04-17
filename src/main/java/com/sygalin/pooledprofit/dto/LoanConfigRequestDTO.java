package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoanConfigRequestDTO {
    private Long loanConfigId;
    @NotNull
    private Long duration;
    @NotNull
    private Float interestRate;
    private Long cycleId;
}
