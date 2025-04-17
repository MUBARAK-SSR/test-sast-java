package com.sygalin.pooledprofit.dto.system;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
public class MemberTokenResponseDTO {
    private String accessToken;
}
