package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SanctionConfigType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SanctionConfigDTO {
    private Long sanctionConfigId;
    @NotNull(message = "This field must not be null")
    private String name;
    @Enumerated(EnumType.ORDINAL)
    @NotNull(message = "This field must not be null")
    private SanctionConfigType sanctionConfigType;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private BigDecimal value;
    @NotNull(message = "This field must not be null")
    private Float percentageLevy;
    @NotNull(message = "This field must not be null")
    private Long cycleId;

    public SanctionConfigDTO(Long sanctionConfigId, String name, SanctionConfigType sanctionConfigType, BigDecimal value, Float percentageLevy) {
        this.sanctionConfigId = sanctionConfigId;
        this.name = name;
        this.sanctionConfigType = sanctionConfigType;
        this.value = value;
        this.percentageLevy = percentageLevy;
    }
}
