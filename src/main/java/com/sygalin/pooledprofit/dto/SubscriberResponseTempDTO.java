package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data @Builder
public class SubscriberResponseTempDTO {
    private String subscriberNiu;
    private String objectId;
    private String memberNiu;
    private SubscriberStateType state;
    private String tontineId;
}
