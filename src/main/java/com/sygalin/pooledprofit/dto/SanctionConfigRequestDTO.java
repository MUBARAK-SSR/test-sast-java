package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SanctionConfigType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SanctionConfigRequestDTO {
    private Long sanctionConfigId;
    @NotNull
    private String name;
    @Enumerated(EnumType.ORDINAL)
    @NotNull
    private SanctionConfigType sanctionConfigType;
    private BigDecimal value;
    private Float percentageLevy;
    private Long cycleId;
}
