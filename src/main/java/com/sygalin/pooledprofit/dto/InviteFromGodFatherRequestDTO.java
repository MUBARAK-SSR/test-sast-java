package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class InviteFromGodFatherRequestDTO {
    @NotEmpty
    private String tontineId;
    @NotEmpty
    private String objectId;
    @NotEmpty
    private String email;
    @NotEmpty
    private String memberNiu;
    @NotEmpty
    private String completName;
    private float longitude;
    private float latitude;
}
