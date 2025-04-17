package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionCriteriaConfigRequestDTO {
    private Long subscriptionCriteriaId;
    @NotNull
    private String label;
    @NotNull
    private Long subscriptionConfigId;
}
