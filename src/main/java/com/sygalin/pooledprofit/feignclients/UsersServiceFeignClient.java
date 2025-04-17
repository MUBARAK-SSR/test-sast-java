package com.sygalin.pooledprofit.feignclients;


import com.sygalin.pooledprofit.dto.system.PersonResponseDTO;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "usersServiceFeignClient", url = "http://")
public interface UsersServiceFeignClient {
    @GetMapping(value = "/v1/api/systems/users/{person-id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ResponseMessage<PersonResponseDTO>> getUser(@RequestHeader("X-CLIENT") String clientId,@PathVariable(name = "person-id") String personId);
    @PostMapping(value = "/v1/api/systems/users", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ResponseMessage<PersonResponseDTO>> getAllUserByListId(@RequestHeader("X-CLIENT") String clientId,@RequestBody List<String> listUserId);

    @GetMapping(value = "/v1/api/systems/users/token", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ResponseMessage<PersonResponseDTO>> getUserByToken(@RequestHeader("X-CLIENT") String clientId,@RequestHeader("X-AEA") String token);

}
