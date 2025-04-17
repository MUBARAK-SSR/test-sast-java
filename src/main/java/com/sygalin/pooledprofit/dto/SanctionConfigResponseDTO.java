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
public class SanctionConfigResponseDTO {
    private Long sanctionConfigId;
    private String name;
    @Enumerated(EnumType.STRING)
    private SanctionConfigType sanctionConfigType;
    private BigDecimal value;
    private Float percentageLevy;
    private CycleDTO cycle;
}
