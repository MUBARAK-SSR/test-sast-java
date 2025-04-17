package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import com.sygalin.pooledprofit.dto.SubscriberResponseDTO;
import com.sygalin.pooledprofit.entities.Participants;
import com.sygalin.pooledprofit.entities.RequestToJoins;
import com.sygalin.pooledprofit.entities.Subscribers;
import com.sygalin.pooledprofit.entities.Tontines;

import java.util.List;

public interface SubscriberService {
    Participants saveParticipant(Participants participant);
    boolean verifyParticipantInAssoEase(Participants participant);
    Participants getParcipantByObjectIdOrEmail(String identification);
    Subscribers save(Subscribers subscriber) throws AppException;
    SubscriberResponseDTO getById(String subscriberNiu, Tontines tontine);
    Subscribers getObjectById(String subscriberNiu, Tontines tontine);
    Subscribers getObjectByParticipantAndTontine(Participants participant,Tontines tontine);
    Subscribers validatedInviteToJoinTontine(Tontines tontine, RequestToJoins request,Participants participant) throws AppException;
    List<Subscribers> getByTontineAnIdList(Tontines tontine,List<String> idList);
    int getSizeByTontine(Tontines tontine, SubscriberStateType state);
}
