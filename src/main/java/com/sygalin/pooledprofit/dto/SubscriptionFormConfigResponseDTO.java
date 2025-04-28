package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriptionFormType;
import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SubscriptionFormConfigResponseDTO {
    private Long formId;
    private String field;
    @Enumerated(EnumType.STRING)
    private SubscriptionFormType subscriptionFormType;
    private int weight;
    private boolean Required = false;
    private  String joinedFile;
    private Long subscriptionCriteriaConfigId;
}
