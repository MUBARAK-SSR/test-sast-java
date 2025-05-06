package com.sygalin.pooledprofit.web.api;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dto.system.MemberTokenResponseDTO;
import com.sygalin.pooledprofit.entities.Participants;
import com.sygalin.pooledprofit.entities.Subscribers;
import com.sygalin.pooledprofit.entities.Tontines;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import com.sygalin.pooledprofit.security.TokenManager;
import com.sygalin.pooledprofit.services.SubscriberService;
import com.sygalin.pooledprofit.services.TontineService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@AllArgsConstructor
public class SSOController {
    private TontineService tontineService;
    private TokenManager tokenManager;
    private SubscriberService subscriberService;
    @PostMapping("/token")
    public ResponseMessage<?> getTontineToken(HttpServletRequest request) throws AppException {
        String memberToken = request.getHeader("X-MK");
        String tontineId = request.getHeader("tontine");
        try {
            System.out.println(" time "+ LocalTime.now());
            if (memberToken==null || memberToken.isEmpty() || tontineId==null || tontineId.isEmpty()){
                throw new AppException("Sorry, we are unable to process your request due to authorisation issues.", HttpStatus.BAD_REQUEST.value());
            }
            ArrayList<String> claimsKey = new ArrayList<>();
            claimsKey.add("A-KEY");
            claimsKey.add("U-KEY");
            claimsKey.add("MNIU");
            claimsKey.add("STATE");
            claimsKey.add("VOTING");
            Map<String, String> claims = tokenManager.getClaims(claimsKey, memberToken);
            String associationId = claims.get("A-KEY");
            System.out.println("association "+associationId);
            associationId = associationId.substring(1,associationId.length()-1);

            String objectId = claims.get("U-KEY");
            objectId = objectId.substring(1,objectId.length()-1);

            String memberNiu = claims.get("MNIU");
            memberNiu = memberNiu.substring(1,memberNiu.length()-1);

            String state = claims.get("STATE");
            state = state.substring(1,state.length()-1);
            Tontines tontine = tontineService.getByIdWithoutBelong(tontineId, associationId);
            System.out.println("Tontineeeeeeeeeeeeee");
            Participants participant = subscriberService.getParcipantByObjectIdOrEmail(objectId);
            if (participant==null)
                throw new AppException("We're having trouble identifying you.",HttpStatus.BAD_REQUEST.value());
            Subscribers subscriber = subscriberService.getObjectByParticipantAndTontine(participant, tontine);
            if (subscriber==null)
                throw new AppException("We're having trouble identifying you.",HttpStatus.BAD_REQUEST.value());
            Map<String,String> claimsToGenerated = new HashMap<>();
            claimsToGenerated.put("SNIU", subscriber.getSubscriberNiu());
            claimsToGenerated.put("TE",tontine.getTontineId());
            claimsToGenerated.put("BELONG",tontine.getBelongsTo().toString());
            claimsToGenerated.put("MNIU", subscriber.getMemberNiu());
            String token = tokenManager.generateToken(claimsToGenerated);
            ResponseMessage<MemberTokenResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().add(MemberTokenResponseDTO.builder().accessToken(token).build());
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            if (e.getLocalizedMessage().contains("Token has expired")){
                throw new AppException(e.getLocalizedMessage()+" Concern Member",HttpStatus.BAD_REQUEST.value());
            }else
                throw new AppException(e.getLocalizedMessage(),HttpStatus.BAD_REQUEST.value());
        }
    }
}
