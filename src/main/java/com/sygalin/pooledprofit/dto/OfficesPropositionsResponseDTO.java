package com.sygalin.pooledprofit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor @NoArgsConstructor
@Data
public class OfficesPropositionsResponseDTO {
    private Long propositionId;
    private LocalDateTime dateProposition;
    private LocalDateTime doneDate;
    private String memberWhoSubmitted;
    private List<PropositionOfficeTempDTO> propositions=new ArrayList<>();
}
