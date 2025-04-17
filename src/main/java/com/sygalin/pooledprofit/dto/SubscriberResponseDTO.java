package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data @Builder
public class SubscriberResponseDTO {
    private String subscriberNiu;
    private String objectId;
    private String memberNiu;
    private String completName;
    private String email;
    private float longitude;
    private float latitude;
    private SubscriberStateType state;
    private float unitPart;
}
