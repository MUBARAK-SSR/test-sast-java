package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriptionFormType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionFormConfigDTO {
    private Long formId;
    @NotNull(message = "This field must not be null")
    private String field;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "This field must not be null")
    private SubscriptionFormType subscriptionFormType;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private int weight;
    @NotNull(message = "This field must not be null")
    private Long subscriptionCriteriaId;
    private boolean Required = false;
    private  String joinedFile;

    public SubscriptionFormConfigDTO(Long formId, String field, SubscriptionFormType subscriptionFormType, int weight, boolean Required, String joinedFile) {
        this.formId = formId;
        this.field = field;
        this.subscriptionFormType = subscriptionFormType;
        this.weight = weight;
        this.Required = Required;
        this.joinedFile = joinedFile;
    }
}
