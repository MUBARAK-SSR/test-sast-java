package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.InviteNextStepType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
public class RequestToJoinResponseDTO {
    private Long requestId;
    private String tontineId;
    private String tontineTile;
    private SubscriberResponseDTO godFather;
    private InviteNextStepType nextStep;

    public RequestToJoinResponseDTO(Long requestId, String tontineId, String tontineTile,String subscriberNiu,String objectId,String completName) {
        this.requestId = requestId;
        this.tontineId = tontineId;
        this.tontineTile = tontineTile;
        this.godFather = SubscriberResponseDTO.builder()
                .subscriberNiu(subscriberNiu)
                .objectId(objectId)
                .completName(completName)
                .build();
    }
}
