package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionCriteriaConfigDTO {
    private Long subscriptionCriteriaId;
    @NotNull(message = "This field must not be null")
    private String label;
    @NotNull(message = "This field must not be null")
    private Long subscriptionConfigId;

    public SubscriptionCriteriaConfigDTO(Long subscriptionCriteriaId, String label) {
        this.subscriptionCriteriaId = subscriptionCriteriaId;
        this.label = label;
    }
}
