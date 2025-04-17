package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.Offices;
import com.sygalin.pooledprofit.entities.Subscribers;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data @Builder
public class PropositionOfficeTempDTO {
    private Offices office;
    private Subscribers subscriber;
}
