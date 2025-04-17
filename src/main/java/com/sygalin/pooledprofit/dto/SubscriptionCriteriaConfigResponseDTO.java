package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionCriteriaConfigResponseDTO {
    private Long subscriptionCriteriaId;
    private String label;
    private SubscriptionConfigs subscriptionConfig;
}
