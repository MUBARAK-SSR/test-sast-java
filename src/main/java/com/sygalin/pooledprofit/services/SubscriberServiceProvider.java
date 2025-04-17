package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import com.sygalin.pooledprofit.dao.ParticipantDAO;
import com.sygalin.pooledprofit.dao.RequestToJoinDAO;
import com.sygalin.pooledprofit.dao.SubscriberDAO;
import com.sygalin.pooledprofit.dao.TransactionRequestToJoinDAO;
import com.sygalin.pooledprofit.dto.SubscriberResponseDTO;
import com.sygalin.pooledprofit.dto.system.PersonResponseDTO;
import com.sygalin.pooledprofit.entities.*;
import com.sygalin.pooledprofit.feignclients.UsersServiceFeignClient;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional
public class SubscriberServiceProvider implements SubscriberService{
    private ParticipantDAO participantDAO;
    private SubscriberDAO subscriberDAO;
    private UsersServiceFeignClient userClient;
    private RequestToJoinDAO requestToJoinDAO;
    private TransactionRequestToJoinDAO transactionRequestToJoinDAO;
    private Environment env;
    @Override
    public Participants saveParticipant(Participants participant) {
        Participants parcipantByObjectIdOrEmail = getParcipantByObjectIdOrEmail(participant.getObjectId());
        if (parcipantByObjectIdOrEmail!=null)
            return parcipantByObjectIdOrEmail;
        return participantDAO.save(participant);
    }

    @Override
    public boolean verifyParticipantInAssoEase(Participants participant) {
        try {
            String clientSecret = env.getProperty("application.CLIENT-SECRET");
            clientSecret = Base64.getEncoder().encodeToString(clientSecret.getBytes());
            ResponseEntity<ResponseMessage<PersonResponseDTO>> userResponseEntity = userClient.getUser(clientSecret,participant.getObjectId());
            PersonResponseDTO personResponseDTO = Objects.requireNonNull(userResponseEntity.getBody()).getData().get(0);
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Participants getParcipantByObjectIdOrEmail(String identification) {
        return participantDAO.findByEmailOrObjectId(identification,identification);
    }

    @Override
    public Subscribers save(Subscribers subscriber) throws AppException {
        Subscribers subscriberObjectByParticipantAndTontine = getObjectByParticipantAndTontine(subscriber.getUser(), subscriber.getTontine());
        if (subscriberObjectByParticipantAndTontine!=null)
            throw new AppException("This member is already a tontine subscriber.", HttpStatus.INTERNAL_SERVER_ERROR.value());
        subscriber.setSubscriberNiu(UUID.randomUUID().toString());
        return subscriberDAO.save(subscriber);
    }


    @Override
    public SubscriberResponseDTO getById(String subscriberNiu, Tontines tontine) {
        return subscriberDAO.selectById(tontine,subscriberNiu);
    }
    @Override
    public Subscribers getObjectById(String subscriberNiu, Tontines tontine) {
        return subscriberDAO.findBySubscriberNiuAndTontine(subscriberNiu, tontine);
    }

    @Override
    public Subscribers validatedInviteToJoinTontine(Tontines tontine, RequestToJoins request, Participants participant) throws AppException {
        Subscribers subscriber = new Subscribers();
        subscriber.setTontine(tontine);
        subscriber.setDate(LocalDateTime.now());
        subscriber.setUser(participant);
        subscriber.setRequest(request);
        subscriber.setObjectId(participant.getObjectId());
        subscriber.setState(SubscriberStateType.Active);
        subscriber.setMemberNiu(request.getMemberNiu());
        subscriber=save(subscriber);
        request.setClosed(true);
        request.setValidated(true);
        request=requestToJoinDAO.save(request);
        TransactionRequestToJoin transactionRequestToJoin = new TransactionRequestToJoin();
        transactionRequestToJoin.setIdentification(participant.getObjectId());
        transactionRequestToJoin.setRequest(request);
        transactionRequestToJoinDAO.save(transactionRequestToJoin);
        return subscriber;
    }

    @Override
    public List<Subscribers> getByTontineAnIdList(Tontines tontine, List<String> idList) {
        return subscriberDAO.findByTontineAndSubscriberNiuIn(tontine,idList);
    }

    @Override
    public int getSizeByTontine(Tontines tontine, SubscriberStateType state) {
        return subscriberDAO.selectSizeByTontine(tontine,state);
    }

    public Subscribers getObjectByParticipantAndTontine(Participants participant, Tontines tontine){
        return subscriberDAO.findByUserAndTontine(participant, tontine);
    }
}
