package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.FinancialAccountType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FinancialAccountConfigDTO {
    private String financialAccountConfigId;
    @NotNull(message = "This field must not be null")
    private String accountNumber;
    @NotNull(message = "This field must not be null")
    private Long operatorId;
    @NotNull(message = "This field must not be null")
    private String tontineId;
    @NotNull(message = "This field must not be null")
    private FinancialAccountType financialAccountType;
}
