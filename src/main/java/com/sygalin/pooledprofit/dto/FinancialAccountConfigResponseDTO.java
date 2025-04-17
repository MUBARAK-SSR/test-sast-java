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
public class FinancialAccountConfigResponseDTO {
    private String financialAccountConfigId;
    private String accountNumber;
    private OperatorDTO operator;
}
