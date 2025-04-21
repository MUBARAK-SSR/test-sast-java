package com.sygalin.pooledprofit.feignclients;


import com.sygalin.pooledprofit.dto.system.PersonResponseDTO;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "memberServiceFeignClient", url = "http://")
public interface MemberServiceFeignClient {
    @GetMapping(value = "/v1/api/systems/members/{member-niu}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ResponseMessage<PersonResponseDTO>> getMember(@RequestHeader("X-CLIENT") String clientId,@PathVariable(name = "member-niu") String memberNiu);
}
