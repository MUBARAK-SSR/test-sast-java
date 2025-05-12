package com.sygalin.pooledprofit.web.api;

import com.sygalin.pooledprofit.configurations.*;
import com.sygalin.pooledprofit.dto.*;
import com.sygalin.pooledprofit.entities.*;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import com.sygalin.pooledprofit.services.SubscriberService;
import com.sygalin.pooledprofit.services.TontineService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("v1/api/tontines")
@AllArgsConstructor
public class TontinesController {
    private TontineService tontineService;
    private SubscriberService subscriberService;
    private Validator validator;
    @GetMapping("/type-of-tontines")
    public ResponseMessage<TypesOfTontines> getAllTypeOfTontine(){
        ResponseMessage<TypesOfTontines> responseMessage = new ResponseMessage<>();
        responseMessage.setCode(HttpStatus.OK.value());
        responseMessage.setStatus(HttpStatus.OK.value());
        List<TypesOfTontines> allTypeOfTontine = tontineService.getAllTypeOfTontine();
        responseMessage.getData().addAll(allTypeOfTontine);
        return responseMessage;
    }
    @GetMapping("/operating-modes")
    public ResponseMessage<OperatingModes> getAllOperatingModes(){
        ResponseMessage<OperatingModes> responseMessage = new ResponseMessage<>();
        responseMessage.setCode(HttpStatus.OK.value());
        responseMessage.setStatus(HttpStatus.OK.value());
        responseMessage.getData().addAll(tontineService.getAllOperantingMode());
        return responseMessage;
    }
    @GetMapping("")
    public ResponseMessage<?> getAllTontines(@RequestParam(name = "from",defaultValue = "association") String from,HttpServletRequest request) throws AppException {
        try {
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            List<TontineDAOResponseDTO> all = new ArrayList<>();
            switch (from.toUpperCase()){
                case "ASSOCIATIONZ":
                    all =tontineService.getAll(identification, belong) ;
                break;
                case "ME":
                    String memberNiu = (String) request.getAttribute("memberNiu");
                    if (memberNiu==null || memberNiu.isEmpty())
                        throw new AppException("We can't identify you.",HttpStatus.BAD_REQUEST.value());
                    all = tontineService.getMy(identification,belong,memberNiu);
                break;
            }
            ResponseMessage<TontineDAOResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.getData().addAll(all);
            return responseMessage;
        }catch (Exception e){
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @PostMapping("")
    public ResponseMessage<?> saveTontine(@RequestBody TontineRequestDTO tontineRequestDTO,HttpServletRequest request) throws AppException {
        try{
            String associationId = (String) request.getAttribute("identification");
            if (associationId == null || associationId.isEmpty()){
                    throw new  AppException("We can't find an association where this governing body can be added.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsTontineRequestDTO = new BeanPropertyBindingResult(tontineRequestDTO, "tontineRequestDTO");
            validator.validate(tontineRequestDTO,errorsTontineRequestDTO);
            if (errorsTontineRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsTontineRequestDTO);
            }
            Tontines tontine = Mapstruct.mapToTontine(tontineRequestDTO);
            TypesOfTontines typeOfTontineById = tontineService.getTypeOfTontineById(tontineRequestDTO.getTypeOfTontine());
            OperatingModes operatingModeById = tontineService.getOperatingModeById(tontineRequestDTO.getOperatingMode());
            tontine.setTypesOfTontine(typeOfTontineById);
            tontine.setOperatingMode(operatingModeById);
            tontine.setBelongsTo(BelongsTo.ASSOCIATION);
            tontine.setIdentificationBelong(associationId);
            Tontines saved = tontineService.save(tontine);
            if (saved!=null){
                List<Offices> allWorkstationFromSystem = tontineService.getAllWorkstation(tontine, true);
                List<Offices> workstationList= new ArrayList<>();
                allWorkstationFromSystem.forEach(w->{
                    Offices office = new Offices();
                    office.setTontine(tontine);
                    office.setHead(w.isHead());
                    office.setLevel(w.getLevel());
                    office.setWorkstationLabel(w.getWorkstationLabel());
                    office.setActive(true);
                    office.setComeFromSystem(false);
                    workstationList.add(office);
                });
                tontineService.saveAllWorkstation(workstationList);
            }
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add("Registration successfully completed.");
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }
    }
    @PostMapping("{tontineId}/cycles")
    public ResponseMessage<?> saveCycle(@RequestBody CycleDTO cycleDTO,@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsCycleRequestDTO = new BeanPropertyBindingResult(cycleDTO, "cycleDTO");
            validator.validate(cycleDTO,errorsCycleRequestDTO);
            if (errorsCycleRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsCycleRequestDTO);
            }
            Cycles cycles = Mapstruct.mapToCycle(cycleDTO);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            cycles.setTontine(tontine);
            cycles=tontineService.saveCycle(cycles);
            ResponseMessage<CycleDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().add(Mapstruct.mapToCycleDTO(cycles));
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @GetMapping("/joins")
    public ResponseMessage<?> getAllRequestToJoin(HttpServletRequest request) throws AppException {
        try {
            String objectId = (String) request.getAttribute("objectId");
            if (objectId==null || objectId.isEmpty()){
                throw new AppException("Sorry, we're having trouble identifying you.",HttpStatus.BAD_REQUEST.value());
            }
            List<RequestToJoinResponseDTO> requestToJoinResponseDTOList = tontineService.allInviteAdresseToMe(objectId);
            ResponseMessage<RequestToJoinResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.getData().addAll(requestToJoinResponseDTOList);
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }
    }
    @PostMapping("{tontineId}/joins")
    public ResponseMessage<?> saveRequestToJoin(@RequestParam(name = "for") String joinFor,@PathVariable(name = "tontineId") String tontineIdParam, @RequestBody InviteFromGodFatherRequestDTO requestDTO,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            String  officeAssociationMember = (String) request.getAttribute("officeAssociationMember");
            String subscriberNiu = (String) request.getAttribute("subscriber");
            if(joinFor.equalsIgnoreCase("SUBSCRIBTION"))
                tontineId = requestDTO.getTontineId();
            System.out.println("tontine "+tontineId +"identification "+identification);
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsRequestDTO = new BeanPropertyBindingResult(requestDTO, "requestDTO");
            validator.validate(requestDTO,errorsRequestDTO);
            if (errorsRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsRequestDTO);
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Participants participant = new Participants();
            participant.setCompletName(requestDTO.getCompletName());
            participant.setObjectId(requestDTO.getObjectId());
            participant.setEmail(requestDTO.getEmail());
            participant.setLongitude(requestDTO.getLongitude());
            participant.setLatitude(requestDTO.getLatitude());
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            switch (joinFor.toUpperCase()){
                case "SUBSCRIBTION":
                   /* if (officeAssociationMember == null || officeAssociationMember.isEmpty()){
                        throw new  AppException("The only authorised request is from a member of the association's executive committee.",HttpStatus.BAD_REQUEST.value());
                    }*/
                    if (subscriberService.verifyParticipantInAssoEase(participant)){
                        participant=subscriberService.saveParticipant(participant);
                        RequestToJoins requestToJoins = new RequestToJoins();
                        requestToJoins.setTontine(tontine);
                        requestToJoins.setFromOfficeMember(officeAssociationMember);
                        requestToJoins.setParticipant(participant);
                        requestToJoins.setType(RequestJoinType.SUBSCRIBTION);
                        requestToJoins.setNextUsers(List.of(participant.getObjectId()));
                        tontineService.inviteToJoin(requestToJoins);
                        responseMessage.setMessage("An invitation to join the tontine "+tontine.getTitle()+" was sent to "+participant.getCompletName()+".");
                    }else {
                        throw new AppException("We were unable to send out the invitation due to missing information.",HttpStatus.BAD_REQUEST.value());
                    }
                break;
                case "INVITATION" :
                    if (subscriberNiu == null || subscriberNiu.isEmpty()){
                        throw new  AppException("You must be a tontine subscriber to send out invitations.",HttpStatus.BAD_REQUEST.value());
                    }
                    if (subscriberService.verifyParticipantInAssoEase(participant)){
                        Subscribers subscriber= subscriberService.getObjectById(subscriberNiu, tontine);
                        if (subscriber==null)
                            throw new AppException("You must be a tontine subscriber to send out invitations.",HttpStatus.BAD_REQUEST.value());
                        RequestToJoins requestToJoins = new RequestToJoins();
                        requestToJoins.setTontine(tontine);
                        requestToJoins.setType(RequestJoinType.INVITATION);
                        requestToJoins.setNextUsers(List.of(participant.getObjectId()));
                        requestToJoins.setFromSubscriber(subscriber);
                        tontineService.inviteToJoin(requestToJoins);
                    }else {
                        throw new AppException("We were unable to send out the invitation due to missing information.",HttpStatus.BAD_REQUEST.value());
                    }
                break;
            }
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            return responseMessage;
        }catch (AppException e){
            e.printStackTrace();
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @PutMapping("/join")
    public ResponseMessage<?> validatedJoinRequestFromOfficeCommittee(@RequestBody ValidationJoinResquestDTO validationJoinResquestDTO,HttpServletRequest request) throws AppException {
        try {
            String objectId = (String) request.getAttribute("objectId");
            String memberNiu = (String) request.getAttribute("memberNiu");
            if (objectId==null || objectId.isEmpty() || memberNiu==null || memberNiu.isEmpty()){
                throw new AppException("Sorry, we're having trouble identifying you.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsvalidationJoinResquestDTO = new BeanPropertyBindingResult(validationJoinResquestDTO, "requestDTO");
            validator.validate(validationJoinResquestDTO,errorsvalidationJoinResquestDTO);
            if (errorsvalidationJoinResquestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsvalidationJoinResquestDTO);
            }
            if (!tontineService.verifyMemberExistInAssoEase(memberNiu))
                throw new AppException("This member does not exist in AssoEase.",HttpStatus.BAD_REQUEST.value());
            Participants participant = subscriberService.getParcipantByObjectIdOrEmail(objectId);
            System.out.println("response "+validationJoinResquestDTO.isResponse());
            RequestToJoins requestToJoin = tontineService.getRequestToJoinById(validationJoinResquestDTO.getRequestId(), participant);
            if (requestToJoin.isClosed()){
                throw new AppException("this invitation has already been processed.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
            requestToJoin.setValidated(validationJoinResquestDTO.isResponse());
            requestToJoin.setMemberNiu(memberNiu);
            requestToJoin.setDesiredNumberUnits(validationJoinResquestDTO.getDesiredNumberUnits());
            tontineService.validatedOrRejectRequestToJoin(requestToJoin,null,objectId,validationJoinResquestDTO.isResponse()? ActionRequest.VALIDATED:ActionRequest.REJECTED);
            if (requestToJoin.getType().equals(RequestJoinType.SUBSCRIBTION) && validationJoinResquestDTO.isResponse()){
                Subscribers subscriber = new Subscribers();
                subscriber.setTontine(requestToJoin.getTontine());
                subscriber.setDate(LocalDateTime.now());
                subscriber.setUser(participant);
                subscriber.setRequest(requestToJoin);
                subscriber.setObjectId(participant.getObjectId());
                subscriber.setState(SubscriberStateType.Active);
                subscriber.setMemberNiu(requestToJoin.getMemberNiu());
                subscriberService.save(subscriber);
            }
            ResponseMessage<String> responseMessage=new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setMessage("your confirmation has been registered.");
            responseMessage.getData().add("your confirmation has been registered.");
            return responseMessage;
        }catch (AppException e){
            e.printStackTrace();
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @PostMapping("{tontineId}/offices/workstations")
    public ResponseMessage<?> saveOfficeWorkstations(@RequestBody WorkstationRequestDTO workstationRequestDTO,@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsWorkstationRequestDTO = new BeanPropertyBindingResult(workstationRequestDTO, "workstationRequestDTO");
            validator.validate(workstationRequestDTO,errorsWorkstationRequestDTO);
            if (errorsWorkstationRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsWorkstationRequestDTO);
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Offices workstation = new Offices();
            workstation.setActive(workstationRequestDTO.isActive());
            workstation.setWorkstationLabel(workstationRequestDTO.getWorkstationLabel());
            workstation.setHead(workstationRequestDTO.isHead());
            workstation.setLevel(workstationRequestDTO.getLevel());
            workstation.setTontine(tontine);
            ResponseMessage<Offices> responseMessage=new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().addAll(tontineService.saveAllWorkstation(List.of(workstation)));
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @GetMapping("{tontineId}/offices/workstations")
    public ResponseMessage<?> getOfficeWorkstations(@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<Offices> responseMessage=new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().addAll(tontineService.getAllWorkstation(tontine,false));
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @PutMapping("{tontineId}/offices/workstations")
    public ResponseMessage<?> updateOfficeWorkstations(@RequestBody WorkstationRequestDTO workstationRequestDTO,@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            if (workstationRequestDTO.getOfficeId()==null)
                throw new AppException("We're having difficulty finding this job.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            Errors errorsWorkstationRequestDTO = new BeanPropertyBindingResult(workstationRequestDTO, "workstationRequestDTO");
            validator.validate(workstationRequestDTO,errorsWorkstationRequestDTO);
            if (errorsWorkstationRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsWorkstationRequestDTO);
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Offices workstationById = tontineService.getWorkstationById(workstationRequestDTO.getOfficeId(), tontine);
            workstationById.setActive(workstationRequestDTO.isActive());
            workstationById.setWorkstationLabel(workstationRequestDTO.getWorkstationLabel());
            workstationById.setHead(workstationRequestDTO.isHead());
            workstationById.setLevel(workstationRequestDTO.getLevel());
            ResponseMessage<Offices> responseMessage=new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().add(tontineService.updateWorkstation(workstationById));
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @GetMapping("{tontineId}/offices/propositions")
    public ResponseMessage<?> getTontineOfficeProposition(HttpServletRequest request,@PathVariable(name = "tontineId") String tontineIdParam) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            OfficesPropositionsResponseDTO officesPropositionsResponseDTO = tontineService.getPrositionOffice(tontine);
            ResponseMessage<OfficesPropositionsResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.getData().add(officesPropositionsResponseDTO);
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }
    }
    @PutMapping("{tontineId}/offices/propositions")
    public ResponseMessage<?> validationOrRejectValidation(@RequestBody List<@NotNull OfficeValidationDTO> officeValidationDTOList,@PathVariable(name = "tontineId") String tontineIdParam, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            String subscriberNiu = (String) request.getAttribute("subscriber");
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null || subscriberNiu== null || subscriberNiu.isEmpty()){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errorsValidationRequestDTO = new BeanPropertyBindingResult(officeValidationDTOList, "validationRequest");
            validator.validate(officeValidationDTOList,errorsValidationRequestDTO);
            if (errorsValidationRequestDTO.hasErrors()){
                return Mapstruct.errorsHandle(errorsValidationRequestDTO);
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            OfficesPropositionsResponseDTO officesPropositionsResponseDTO = tontineService.getPrositionOffice(tontine);
            Map<Long,PropositionOfficeTempDTO> officesChoiceMap = new HashMap<>();
            officesPropositionsResponseDTO.getPropositions().forEach(p->{
                officesChoiceMap.put(p.getOffice().getOfficeId(),p);
            });
            OfficePropositions propositionOffice = tontineService.getPropositionOffice(tontine);
            if (propositionOffice==null)
                throw new AppException("There is no proposal for an office.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            Subscribers subscriber = subscriberService.getObjectById(subscriberNiu, tontine);
            OfficePropositions officePropositions = tontineService.validationAndRejectPropositionOffice(subscriber, propositionOffice, officesChoiceMap, officeValidationDTOList);
            if (officePropositions!=null){
                List<Offices> allWorkstation = tontineService.getAllWorkstation(tontine, false);
                int subscribeSize = subscriberService.getSizeByTontine(tontine, SubscriberStateType.SUSPENDED);
                System.out.println("Size "+subscribeSize);
                tontineService.verifyValidationOfficeAndApply(tontine,allWorkstation,subscribeSize,officesChoiceMap);
            }
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setMessage("Your validation has been registered.");
            responseMessage.getData().add("Your validation has been registered.");
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @DeleteMapping("{tontineId}/offices/propositions")
    public ResponseMessage<?> deleteTontineOfficeProposition(@RequestParam(name = "proposition") Long propositionId,@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            OfficePropositions propositionOffice = tontineService.getPropositionOffice(tontine);
            if (propositionOffice==null)
                throw new AppException("We can't find a proposal available.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            propositionOffice.setActive(false);
            tontineService.updatePropositionOffice(propositionOffice);
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The proposal has been withdrawn.");
            responseMessage.getData().add("The proposal has been withdrawn.");
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @PostMapping("{tontineId}/offices/propositions")
    public ResponseMessage<?> saveTontineOfficeProposition(@RequestBody List<PropositionForOfficeRequestDTO> propositionForOfficeRequestDTOList,@PathVariable(name = "tontineId") String tontineIdParam,HttpServletRequest request) throws AppException {
        try{
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            String  officeAssociationMember = (String) request.getAttribute("officeAssociationMember");
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty()){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            /*if (officeAssociationMember==null || officeAssociationMember.isEmpty()){
                throw new AppException("You are not authorised to perform this action.",HttpStatus.FORBIDDEN.value());
            }*/
            List<Long> idOfficeList = new ArrayList<>();
            List<String> subscriberNiuList = new ArrayList<>();
            propositionForOfficeRequestDTOList.forEach(po->{
                idOfficeList.add(po.getOfficeId());
                subscriberNiuList.add(po.getSubscriberNiu());
            });
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            List<Offices> officeByTontineAndIdList = tontineService.getOfficeByTontineAndIdList(tontine, idOfficeList);
            Map<Long,Offices> officesMap = new HashMap<>();
            officeByTontineAndIdList.forEach(o->{
                officesMap.put(o.getOfficeId(),o);
            });
            Map<String,Subscribers> subscribersMap = new HashMap<>();
            List<Subscribers> subscribersList = subscriberService.getByTontineAnIdList(tontine, subscriberNiuList);
            subscribersList.forEach(subscriber -> {
                subscribersMap.put(subscriber.getSubscriberNiu(),subscriber);
            } );
            tontineService.savePropositionOffice(subscribersMap,officesMap,propositionForOfficeRequestDTOList,tontine,officeAssociationMember);
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Your proposal has been registered, we will notify the subscribers so that they can validate it.");
            responseMessage.getData().add("Your proposal has been registered, we will notify the subscribers so that they can validate it.");
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }
    }
    @GetMapping("{tontineId}/offices")
    public ResponseMessage<?> getTontineOffice(HttpServletRequest request,@PathVariable(name = "tontineId") String tontineIdParam) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty()){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ExercisePeriod activeExercisePeriod = tontineService.getActiveExercisePeriod(tontine);
            List<OfficeMemberResponseDTO> allOfficeMember = tontineService.getAllOfficeMember(activeExercisePeriod);
            ResponseMessage<OfficeMemberResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.getData().addAll(allOfficeMember);
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @GetMapping("{tontineId}/subscribers")
    ResponseMessage<?> getAllSubscriberTontine(HttpServletRequest request,@PathVariable(name = "tontineId") String tontineIdParam) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if (request.getAttribute("belong")==null)
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("Sorry, we can't find any tontines.",HttpStatus.BAD_REQUEST.value());
            }
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<SubscriberResponseDTO> responseMessage=new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.getData().addAll(tontineService.getAllSubscriber(tontine));
            return responseMessage;
        }catch (AppException e){
            throw new AppException(e.getMessage(),e.getStatus());
        }catch (Exception e){
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

}
