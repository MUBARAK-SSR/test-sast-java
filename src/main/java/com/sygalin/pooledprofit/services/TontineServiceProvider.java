package com.sygalin.pooledprofit.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sygalin.pooledprofit.configurations.*;
import com.sygalin.pooledprofit.dao.*;
import com.sygalin.pooledprofit.dto.*;
import com.sygalin.pooledprofit.dto.system.PersonResponseDTO;
import com.sygalin.pooledprofit.entities.*;
import com.sygalin.pooledprofit.feignclients.MemberServiceFeignClient;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TontineServiceProvider implements TontineService{
    private TontineDAO tontineDAO;
    private SubscriberDAO subscriberDAO;
    private RequestToJoinDAO requestToJoinDAO;
    private CyclesDAO cyclesDAO;
    private ExercisePeriodDAO exercisePeriodDAO;
    private OfficeMemberDAO officeMemberDAO;
    private TypesOfTontineDAO typesOfTontineDAO;
    private OperatingModeDAO operatingModeDAO;
    private TransactionRequestToJoinDAO transactionRequestToJoinDAO;
    private OfficesDAO officesDAO;
    private ObjectMapper objectMapper;
    private OfficesPropositionsDAO officesPropositionsDAO;
    private OfficePropositionValidationsDAO officePropositionValidationsDAO;
    private MemberServiceFeignClient memberServiceFeignClient;
    private Environment env;
    @Override
    @Transactional
    public Tontines save(Tontines tontines) {
        tontines.setTontineId(UUID.randomUUID().toString());
        return tontineDAO.save(tontines);
    }

    @Override
    @Transactional(readOnly = true)
    public Tontines getById(String id, String identificationBelong, BelongsTo belongsTo) {
        return tontineDAO.findByBelongsToAndIdentificationBelongAndTontineId(belongsTo,identificationBelong,id).orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public Tontines getByIdWithoutBelong(String id, String identificationBelong) {
        return tontineDAO.findByIdentificationBelongAndTontineId(identificationBelong,id).orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public Tontines getByIdAndState(String id, String identificationBelong, BelongsTo belongsTo, TontineState state) {
        return tontineDAO.findByBelongsToAndIdentificationBelongAndTontineIdAndState(belongsTo,identificationBelong,id,state);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TontineDAOResponseDTO> getAll(String identificationBelong, BelongsTo belongsTo) {
        List<Object[]> results = tontineDAO.selectAllTontineWithCycles(belongsTo, identificationBelong);
        return constructTontineMapper(results);
    }
    protected List<TontineDAOResponseDTO> constructTontineMapper(List<Object[]> results){
        Map<Tontines, List<Cycles>> tontineCyclesMap = results.stream()
                .collect(Collectors.groupingBy(
                        result -> (Tontines) result[0],
                        Collectors.mapping(
                                result -> (Cycles) result[1],
                                Collectors.filtering(c -> c != null, Collectors.toList())
                        )
                ));
        return tontineCyclesMap.entrySet().stream()
                .map(entry -> {
                    Tontines t = entry.getKey();
                    List<Cycles> cycles = entry.getValue();
                    TontineDAOResponseDTO tontineDAOResponseDTO = new TontineDAOResponseDTO();
                    tontineDAOResponseDTO.setTontineId(t.getTontineId());
                    tontineDAOResponseDTO.setTitle(t.getTitle());
                    tontineDAOResponseDTO.setDescription(t.getDescription());
                    tontineDAOResponseDTO.setAmount(t.getAmount());
                    tontineDAOResponseDTO.setMinNumberOfUnits(t.getMinNumberOfUnits());
                    tontineDAOResponseDTO.setMaxNumberOfUnits(t.getMaxNumberOfUnits());
                    tontineDAOResponseDTO.setSubscriberSize(0);
                    List<CycleDTO> cycleDTOs = cycles.stream()
                            .map(c -> CycleDTO.builder()
                                    .cycleId(c.getCycleId())
                                    .startTime(c.getStartTime())
                                    .endTime(c.getEndTime())
                                    .frequencyCycle(c.getFrequencyCycle())
                                    .frequencyWeek(c.getFrequencyWeek())
                                    .dayNumber(c.getDayNumber())
                                    .day(c.getDay())
                                    .state(c.getState())
                                    .tontineId(t.getTontineId())
                                    .build())
                            .collect(Collectors.toList());
                    tontineDAOResponseDTO.setCycles(cycleDTOs);

                    return tontineDAOResponseDTO;
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<TontineDAOResponseDTO> getMy(String identificationBelong, BelongsTo belongsTo, String memberNIU) {
        List<Object[]> results = tontineDAO.selectAllMyTontineWithCycles(belongsTo, identificationBelong,memberNIU);
        return constructTontineMapper(results);
    }

    @Override
    @Transactional
    public RequestToJoins inviteToJoin(RequestToJoins request) throws AppException {
        RequestToJoins requestToJoins = getRequestToJoins(request.getTontine(), request.getParticipant());
        if (requestToJoins!=null){
            if (requestToJoins.isValidated() || requestToJoins.isClosed() || (requestToJoins.isValidated()&&!requestToJoins.isClosed()))
                throw new AppException("The member already has an invitation or an invitation is being processed for this member.", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        return requestToJoinDAO.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestToJoinResponseDTO> allInviteAdresseToMe(String nextUser) {
        List<Object[]> objects = requestToJoinDAO.selectRequestAdressedToMeById(nextUser);
        List<RequestToJoinResponseDTO> requestToJoinResponseDTOList = new ArrayList<>();
        objects.forEach(o->{
            requestToJoinResponseDTOList.add(new RequestToJoinResponseDTO((Long) o[0],(String) o[1], (String) o[2],(String) o[3],(String) o[4],(String) o[5]));
        });
        return requestToJoinResponseDTOList;
    }

    @Override
    @Transactional
    public TransactionRequestToJoin validatedOrRejectRequestToJoin(RequestToJoins request, List<String> nextUser,String objectIdWhoValidated, ActionRequest actionRequest) {
        if(request.getType().equals(RequestJoinType.SUBSCRIBTION)){
            if (nextUser==null){
                TransactionRequestToJoin transactionRequestToJoin = new TransactionRequestToJoin();
                transactionRequestToJoin.setRequest(request);
                transactionRequestToJoin.setIdentification(objectIdWhoValidated);
                transactionRequestToJoin.setAction(actionRequest);
                transactionRequestToJoin= transactionRequestToJoinDAO.save(transactionRequestToJoin);
                request.setClosed(true);
                requestToJoinDAO.save(request);
                return transactionRequestToJoin;
            }
        } else if (request.getType().equals(RequestJoinType.INVITATION)) {

        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public RequestToJoins getRequestToJoinById(Long id, Participants participant) {
        return requestToJoinDAO.findByRequestJoinIdAndParticipant(id,participant).orElseThrow();
    }
    @Transactional(readOnly = true)
    protected boolean verifyIfInviteExist(Tontines tontine, Participants participant,boolean isValidated,boolean isClosed){
        return requestToJoinDAO.countByTontineAndParticipantAndValidatedAndClosed(tontine,participant,isValidated,isClosed)>0;
    }
    @Transactional(readOnly = true)
    protected RequestToJoins getRequestToJoins(Tontines tontine,Participants participant){
        return requestToJoinDAO.findByTontineAndParticipant(tontine,participant);
    }
    @Override
    @Transactional(readOnly = true)
    public List<SubscriberResponseDTO> getAllSubscriber(Tontines tontine) {
        return subscriberDAO.selectAll(tontine);
    }

    @Override
    @Transactional
    public List<Offices> saveAllWorkstation(List<Offices> officesList) {
        return officesDAO.saveAll(officesList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Offices> getAllWorkstation(Tontines tontine,boolean isComeFromSystem) {
        return officesDAO.findByTontineAndActiveAndComeFromSystem(tontine,true,isComeFromSystem);
    }

    @Override
    @Transactional(readOnly = true)
    public Offices getWorkstationById(Long id, Tontines tontine) {
        return officesDAO.findByOfficeIdAndTontineAndActiveAndComeFromSystem(id,tontine,true,false).orElseThrow();
    }

    @Override
    @Transactional
    public Offices updateWorkstation(Offices office) {
        return officesDAO.save(office);
    }

    @Override
    @Transactional
    public OfficePropositions savePropositionOffice(Map<String,Subscribers> subscribersMap, Map<Long,Offices> officesMap, List<PropositionForOfficeRequestDTO> propositionForOfficeRequestDTOList,Tontines tontine,String objectIdToRunRecord) throws AppException {
        try{
            if (getPropositionOffice(tontine)!=null)
                throw new AppException("A previous proposal has already been registered, please delete it and propose another one.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            List<String> propositionOfficeTempDTOList = new ArrayList<>();
            propositionForOfficeRequestDTOList.forEach(po->{
                System.out.println("subscrib "+po.getSubscriberNiu()+" "+subscribersMap.containsKey(po.getSubscriberNiu())+" office "+po.getOfficeId()+" "+officesMap.containsKey(po.getOfficeId()));
                if (subscribersMap.containsKey(po.getSubscriberNiu())&&officesMap.containsKey(po.getOfficeId())){
                    try {
                    PropositionOfficeTempDTO propositionOfficeTempDTO = PropositionOfficeTempDTO.builder()
                            .office(officesMap.get(po.getOfficeId()))
                            .subscriber(subscribersMap.get(po.getSubscriberNiu()))
                            .build();
                        System.out.println("Value "+objectMapper.writeValueAsString(propositionOfficeTempDTO));
                        propositionOfficeTempDTOList.add(objectMapper.writeValueAsString(propositionOfficeTempDTO));
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    }
                }
            });
            OfficePropositions officeProposition = new OfficePropositions();
            officeProposition.setPropositions(propositionOfficeTempDTOList);
            officeProposition.setDateProposition(LocalDateTime.now());
            officeProposition.setTontine(tontine);
            officeProposition.setNextUser(List.of("ALL"));
            officeProposition.setMemberWhoSubmitted(objectIdToRunRecord);
            officeProposition.setActive(true);
            return officesPropositionsDAO.save(officeProposition);
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OfficePropositions getPropositionOffice(Tontines tontine) {
        return officesPropositionsDAO.findByTontineAndActive(tontine,true);
    }

    @Override
    @Transactional(readOnly = true)
    public OfficePropositions getPropositionOfficeById(Tontines tontine, Long id) {
        return officesPropositionsDAO.findByTontineAndPropositionIdAndActive(tontine,id,true).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public OfficesPropositionsResponseDTO getPrositionOffice(Tontines tontine) {
        OfficePropositions propositionOffice = getPropositionOffice(tontine);
        if (propositionOffice!=null){
            OfficesPropositionsResponseDTO officesPropositionsResponseDTO = new OfficesPropositionsResponseDTO();
            officesPropositionsResponseDTO.setDateProposition(propositionOffice.getDateProposition());
            officesPropositionsResponseDTO.setPropositionId(propositionOffice.getPropositionId());
            officesPropositionsResponseDTO.setDoneDate(propositionOffice.getDoneDate());
            officesPropositionsResponseDTO.setMemberWhoSubmitted(propositionOffice.getMemberWhoSubmitted());
            propositionOffice.getPropositions().forEach(p->{
                try {
                    PropositionOfficeTempDTO propositionOfficeTempDTO = objectMapper.readValue(p, PropositionOfficeTempDTO.class);
                    officesPropositionsResponseDTO.getPropositions().add(propositionOfficeTempDTO);
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            });
            return officesPropositionsResponseDTO;
      }
        return null;
    }

    @Override
    @Transactional
    public OfficePropositions updatePropositionOffice(OfficePropositions officeProposition) {
        return officesPropositionsDAO.save(officeProposition);
    }

    @Override
    @Transactional
    public OfficePropositions validationAndRejectPropositionOffice(Subscribers validatedBy,OfficePropositions officeProposition, Map<Long, PropositionOfficeTempDTO> officesChoicesMap,List<OfficeValidationDTO> officeValidationDTOList) throws AppException {
       try{
           List<OfficePropositionValidations> officePropositionValidationsList = new ArrayList<>();
           Map<Long, Boolean> allValidationMap = getAllSubscriberValidationOfficeProposition(validatedBy, officeProposition);
           officeValidationDTOList.forEach(ov->{
               if(officesChoicesMap.containsKey(ov.getOfficeId()) && !allValidationMap.containsKey(ov.getOfficeId())){
                   OfficePropositionValidations officePropositionValidation = new OfficePropositionValidations();
                   officePropositionValidation.setDate(LocalDateTime.now());
                   officePropositionValidation.setOfficeProposition(officeProposition);
                   officePropositionValidation.setProposition(officesChoicesMap.get(ov.getOfficeId()).getSubscriber());
                   officePropositionValidation.setOffice(officesChoicesMap.get(ov.getOfficeId()).getOffice());
                   officePropositionValidation.setValidated(ov.isValidated());
                   officePropositionValidation.setSubscriber(validatedBy);
                   officePropositionValidationsList.add(officePropositionValidation);
               }
           });
           if (!officePropositionValidationsList.isEmpty()){
               officePropositionValidationsDAO.saveAll(officePropositionValidationsList);
           }
           return officeProposition;
       }catch (Exception e){
           throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
       }
    }
    @Transactional(readOnly = true)
    protected Map<Long,Boolean> getAllSubscriberValidationOfficeProposition(Subscribers subscriber,OfficePropositions officePropositions){
        List<OfficePropositionValidations> validations = officePropositionValidationsDAO.findBySubscriberAndOfficeProposition(subscriber, officePropositions);
        Map<Long,Boolean> validationMap = new HashMap<>();
        validations.forEach(v->{
            validationMap.put(v.getOffice().getOfficeId(),v.isValidated());
        });
        return validationMap;
    }

    @Override
    @Transactional
    public void verifyValidationOfficeAndApply(Tontines tontine,List<Offices> officeList,int subscriberSize,Map<Long,PropositionOfficeTempDTO> officesChoicesMap) throws AppException {
        try{
            List<Object[]> results = officePropositionValidationsDAO.countValidationsByOffices(officeList);
            Map<Long,Long> validationCounts = new HashMap<>();
            for (Object[] result : results){
                Long officeId = (Long) result[0];
                Long count = (Long) result[1];
                System.out.println("validation "+officeId+" v="+count);
                validationCounts.put(officeId,count);
            }
            List<OfficeMembers> officeMembersList = new ArrayList<>();
            officeList.forEach(o->{
                System.out.println("validation2 "+o.getOfficeId()+" v="+validationCounts.get(o.getOfficeId()));
                if (validationCounts.containsKey(o.getOfficeId()) && officesChoicesMap.containsKey(o.getOfficeId())){
                    if (validationCounts.get(o.getOfficeId())==subscriberSize){
                        OfficeMembers officeMember= new OfficeMembers();
                        officeMember.setOffice(officesChoicesMap.get(o.getOfficeId()).getOffice());
                        officeMember.setSubscriber(officesChoicesMap.get(o.getOfficeId()).getSubscriber());
                        officeMember.setDate(LocalDateTime.now());
                        officeMembersList.add(officeMember);
                    }
                }
            });
            if (!officeMembersList.isEmpty()){
                System.out.println("Is not empty");
                ExercisePeriod activeExercisePeriod = getActiveExercisePeriod(tontine);
                if(activeExercisePeriod==null){
                    ExercisePeriod exercisePeriod = new ExercisePeriod();
                    exercisePeriod.setTontine(tontine);
                    exercisePeriod.setStartDate(LocalDateTime.now());
                    activeExercisePeriod = saveExercisePeriod(exercisePeriod);
                }
                saveOfficeMember(officeMembersList,activeExercisePeriod);
            }

        }catch (Exception e){
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Transactional
    protected List<OfficeMembers> saveOfficeMember(List<OfficeMembers> officeMembersList,ExercisePeriod exercisePeriod){
        List<OfficeMemberResponseDTO> allOfficeMember = getAllOfficeMember(exercisePeriod);
        List<OfficeMembers> finalOfficeMemberToSavedList = new ArrayList<>();
        Map<Long,Long> officeMemberMap = new HashMap<>();
        allOfficeMember.forEach(om->{
            officeMemberMap.put(om.getOfficeId(),om.getOfficeId());
        });
        officeMembersList.forEach(o->{
            if (!officeMemberMap.containsKey(o.getOffice().getOfficeId())){
                o.setOfficeMemberNiu(UUID.randomUUID().toString());
                o.setExercisePeriod(exercisePeriod);
                finalOfficeMemberToSavedList.add(o);
            }
        });
        return officeMemberDAO.saveAll(finalOfficeMemberToSavedList);
    }

    @Override
    public void addSubscriberToOffice(Subscribers subscriber, Offices office) {

    }
    @Transactional(readOnly = true)
    protected int getValidationOfficeSize(Offices office,boolean isValidated){
        return officePropositionValidationsDAO.countByOfficeAndValidated(office,isValidated);
    }
    @Transactional
    protected List<OfficeMembers> saveOfficeMembers(List<OfficeMembers> officeMembersList){
        return officeMemberDAO.saveAll(officeMembersList);
    }

    @Override
    @Transactional
    public Cycles saveCycle(Cycles cycle) {
        cycle.setState(TontineState.SUSPENDED);
        return cyclesDAO.save(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public Cycles getActiveCycle(Tontines tontines) {
        return cyclesDAO.findByTontineAndState(tontines,TontineState.IN_PROGRESS);
    }

    @Override
    @Transactional
    public Cycles updateCycle(Cycles cycle) {
        return cyclesDAO.save(cycle);
    }

    @Override
    @Transactional
    public Cycles getCycleById(Tontines tontine, Long id) {
        return cyclesDAO.findByTontineAndCycleId(tontine,id);
    }

    @Override
    @Transactional
    public ExercisePeriod saveExercisePeriod(ExercisePeriod exercisePeriod) {
        ExercisePeriod activeExercisePeriod = getActiveExercisePeriod(exercisePeriod.getTontine());
        if (activeExercisePeriod!=null)
            return activeExercisePeriod;
        exercisePeriod.setExercisePeriodNiu(UUID.randomUUID().toString());
        return exercisePeriodDAO.save(exercisePeriod);
    }

    @Override
    @Transactional(readOnly = true)
    public ExercisePeriod getActiveExercisePeriod(Tontines tontine) {
        return exercisePeriodDAO.findByTontineAndEndDateIsNull(tontine);
    }

    @Override
    @Transactional(readOnly = true)
    public ExercisePeriod getPeriodById(String periodId, Tontines tontine) {
        return exercisePeriodDAO.findByExercisePeriodNiuAndTontine(periodId,tontine);
    }
    @Override
    @Transactional(readOnly = true)
    public List<Offices> getOfficeByTontineAndIdList(Tontines tontine, List<Long> idList) {
        return officesDAO.findByTontineAndComeFromSystemAndOfficeIdIn(tontine,false, idList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficeMemberResponseDTO> getAllOfficeMember(ExercisePeriod exercisePeriod) {
        return officeMemberDAO.selectAll(exercisePeriod);
    }

    @Override
    @Transactional(readOnly = true)
    public TypesOfTontines getTypeOfTontineById(Long id) {
        return typesOfTontineDAO.findById(id).orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypesOfTontines> getAllTypeOfTontine() {
        return typesOfTontineDAO.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public OperatingModes getOperatingModeById(Long id) {
        return operatingModeDAO.findById(id).orElseThrow();
    }

    @Override
    public List<OperatingModes> getAllOperantingMode() {
        return operatingModeDAO.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyMemberExistInAssoEase(String memberNiu) {
        try {
            String clientSecret = env.getProperty("application.CLIENT-SECRET");
            clientSecret = Base64.getEncoder().encodeToString(clientSecret.getBytes());
            ResponseEntity<ResponseMessage<PersonResponseDTO>> memberEntity = memberServiceFeignClient.getMember(clientSecret,memberNiu);
            List<PersonResponseDTO> data = Objects.requireNonNull(memberEntity.getBody()).getData();
            if (data.isEmpty())
                return false;
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
