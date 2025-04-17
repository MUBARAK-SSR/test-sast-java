package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.Participants;
import com.sygalin.pooledprofit.entities.Subscribers;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class OfficeMemberResponseDTO {
    private Long officeId;
    private String workstationLabel;
    private int level;
    private boolean head;
    private SubscriberResponseDTO subscriber;
    public OfficeMemberResponseDTO(Long officeId, String workstationLabel, int level, boolean head, Subscribers subscriber, Participants participant) {
        this.officeId = officeId;
        this.workstationLabel = workstationLabel;
        this.level = level;
        this.head = head;
        this.subscriber = Mapstruct.maptToSubscriberResponseDTO(subscriber,participant);
    }
}
