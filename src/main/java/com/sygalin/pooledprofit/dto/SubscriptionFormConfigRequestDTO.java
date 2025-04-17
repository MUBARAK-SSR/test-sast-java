package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriptionFormType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionFormConfigRequestDTO {
    private Long formId;
    @NotNull
    private String field;
    @Enumerated(EnumType.STRING)
    @NotNull
    private SubscriptionFormType subscriptionFormType;
    @NotNull
    private int weight;
    @NotNull
    private Long subscriptionCriteriaId;
    private boolean Required = false;
    private  String joinedFile;
}
