package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.FinancialAccountType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FinancialAccountConfigRequestDTO {
    private String financialAccountConfigId;
    @NotNull
    private String accountNumber;
    @NotNull
    private Long operatorId;
    @NotNull
    @Enumerated(EnumType.ORDINAL)
    private FinancialAccountType financialAccountType;
}
