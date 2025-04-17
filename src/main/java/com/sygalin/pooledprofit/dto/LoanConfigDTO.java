package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoanConfigDTO {
    private Long loanConfigId;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private Long duration;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less tha, 0")
    private Float interestRate;
    @NotNull(message = "This field must not be null")
    private Long cycleId;

    public LoanConfigDTO(Long loanConfigId, Long duration, Float interestRate) {
        this.loanConfigId = loanConfigId;
        this.duration = duration;
        this.interestRate = interestRate;
    }
}
