package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.*;
import com.sygalin.pooledprofit.dto.*;
import com.sygalin.pooledprofit.entities.*;

import java.util.List;
import java.util.Map;

public interface TontineService {
    Tontines save(Tontines tontines);
    Tontines getById(String id, String identificationBelong, BelongsTo belongsTo);
    Tontines getByIdWithoutBelong(String id, String identificationBelong);
    Tontines getByIdAndState(String id, String identificationBelong, BelongsTo belongsTo, TontineState state);
    List<TontineDAOResponseDTO> getAll(String identificationBelong, BelongsTo belongsTo);
    List<TontineDAOResponseDTO> getMy(String identificationBelong, BelongsTo belongsTo,String memberNIU);
    RequestToJoins inviteToJoin(RequestToJoins request) throws AppException;
    List<RequestToJoinResponseDTO> allInviteAdresseToMe(String nextUser);
    TransactionRequestToJoin validatedOrRejectRequestToJoin(RequestToJoins request, List<String> nextUser, String objectIdWhoValidated, ActionRequest actionRequest);
    RequestToJoins getRequestToJoinById(Long id,Participants participant);
    List<SubscriberResponseDTO> getAllSubscriber(Tontines tontine);
    List<Offices> saveAllWorkstation(List<Offices> officesList);
    List<Offices> getAllWorkstation(Tontines tontine,boolean isComeFromSystem);
    Offices getWorkstationById(Long id,Tontines tontine);
    Offices updateWorkstation(Offices office);
    OfficePropositions savePropositionOffice(Map<String,Subscribers> subscribersMap, Map<Long,Offices> officesMap, List<PropositionForOfficeRequestDTO> propositionForOfficeRequestDTOList,Tontines tontine,String objectIdToRunRecord) throws AppException;
    OfficePropositions getPropositionOffice(Tontines tontine);
    OfficePropositions getPropositionOfficeById(Tontines tontine,Long id);
    OfficesPropositionsResponseDTO getPrositionOffice(Tontines tontine);
    OfficePropositions updatePropositionOffice(OfficePropositions officeProposition);
    OfficePropositions validationAndRejectPropositionOffice(Subscribers validatedBy,OfficePropositions officeProposition,Map<Long,PropositionOfficeTempDTO> officesChoicesMap,List<OfficeValidationDTO> officeValidationDTOList) throws AppException;
    void verifyValidationOfficeAndApply(Tontines tontine,List<Offices> officeList,int subscriberSize,Map<Long,PropositionOfficeTempDTO> officesChoicesMap) throws AppException;
    void addSubscriberToOffice(Subscribers subscriber, Offices office);
    Cycles saveCycle(Cycles cycle);
    Cycles getActiveCycle(Tontines tontines);
    Cycles updateCycle(Cycles cycle);
    Cycles getCycleById(Tontines tontine, Long id);
    ExercisePeriod saveExercisePeriod(ExercisePeriod exercisePeriod);
    ExercisePeriod getActiveExercisePeriod(Tontines tontine);
    ExercisePeriod getPeriodById(String periodId,Tontines tontine);
    List<Offices> getOfficeByTontineAndIdList(Tontines tontine,List<Long> idList);
    List<OfficeMemberResponseDTO> getAllOfficeMember(ExercisePeriod exercisePeriod);
    TypesOfTontines getTypeOfTontineById(Long id);
    List<TypesOfTontines> getAllTypeOfTontine();
    OperatingModes getOperatingModeById(Long id);
    List<OperatingModes> getAllOperantingMode();
    boolean verifyMemberExistInAssoEase(String memberNiu);
}
