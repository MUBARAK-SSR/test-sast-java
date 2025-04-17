package com.sygalin.pooledprofit.dto.system;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

@AllArgsConstructor @NoArgsConstructor
@Builder @Data
public class MemberResponseDTO {
    private String memberNiu;
    private LocalDateTime dateBecameMember;
    private String associationId;
    private String personId;
    private String completName;
    private StatusResponseDTO state;
    private String countryOfResidence;
    private String cityOfResidence;
    private String phoneNumber;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateOfBirth;
    private String countryFrom;
    private String email;

}
