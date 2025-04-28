package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionFormConfigs;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SubscriptionCriteriaConfigResponseDTO {
    private Long subscriptionCriteriaId;
    private String label;
    private Long subscriptionConfigId;
    private List<SubscriptionFormConfigResponseDTO> subscriptionFormConfig = new ArrayList<>();

    public SubscriptionCriteriaConfigResponseDTO(Long subscriptionCriteriaId, String label, Long subscriptionConfigId, Collection<SubscriptionFormConfigs> subscriptionFormConfigList) {
        this.subscriptionCriteriaId = subscriptionCriteriaId;
        this.label = label;
        this.subscriptionConfigId = subscriptionConfigId;
        subscriptionFormConfigList.forEach(c->{
            this.subscriptionFormConfig.add(SubscriptionFormConfigResponseDTO.builder()
                .formId(c.getFormId())
                .field(c.getField())
                .subscriptionFormType(c.getSubscriptionFormType())
                .weight(c.getWeight())
                .Required(c.isRequired())
                .joinedFile(c.getJoinedFile())
                .build());
        });
    }
}
