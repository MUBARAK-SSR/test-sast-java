package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.*;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import org.springframework.http.HttpStatus;
import org.springframework.validation.Errors;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Mapstruct {
    public static SubscriberResponseDTO maptToSubscriberResponseDTO(Subscribers subscriber, Participants participant){
        return SubscriberResponseDTO.builder()
                .state(subscriber.getState())
                .email(participant.getEmail())
                .completName(participant.getCompletName())
                .latitude(participant.getLatitude())
                .longitude(participant.getLongitude())
                .memberNiu(subscriber.getMemberNiu())
                .objectId(participant.getObjectId())
                .subscriberNiu(subscriber.getSubscriberNiu())
                .build();
    }
    public static Tontines mapToTontine(TontineRequestDTO tontineRequestDTO){
        Tontines tontine = new Tontines();
        tontine.setTitle(tontineRequestDTO.getTitle());
        tontine.setTontineId(tontineRequestDTO.getTontineId());
        tontine.setDescription(tontineRequestDTO.getDescription());
        tontine.setCurrency(tontineRequestDTO.getCurrency());
        tontine.setMaxNumberOfUnits(tontineRequestDTO.getMaxNumberOfUnits());
        tontine.setMinNumberOfUnits(tontineRequestDTO.getMinNumberOfUnits());
        tontine.setAmount(tontineRequestDTO.getAmount());
        return tontine;
    }
    public static Cycles mapToCycle(CycleDTO cycleDTO){
        Cycles cycle = new Cycles();
        cycle.setCycleId(cycleDTO.getCycleId());
        cycle.setDayNumber(cycleDTO.getDayNumber());
        cycle.setFrequencyCycle(cycleDTO.getFrequencyCycle());
        cycle.setDay(cycleDTO.getDay());
        cycle.setFrequencyWeek(cycleDTO.getFrequencyWeek());
        cycle.setStartTime(cycleDTO.getStartTime());
        cycle.setEndTime(cycleDTO.getEndTime());
        return cycle;
    }
    public static CycleDTO mapToCycleDTO(Cycles cycle){
        return CycleDTO.builder()
                .cycleId(cycle.getCycleId())
                .dayNumber(cycle.getDayNumber())
                .frequencyCycle(cycle.getFrequencyCycle())
                .day(cycle.getDay())
                .frequencyWeek(cycle.getFrequencyWeek())
                .startTime(cycle.getStartTime())
                .endTime(cycle.getEndTime())
                .build();
    }
    public static ResponseMessage<ErrorMessage> errorsHandle(Errors errors) {
        List<ObjectError> errosToReturn = errors.getAllErrors();
        List<ErrorMessage> errorMessageList = new ArrayList<>();
        errosToReturn.forEach(err->{
            ErrorMessage errorMessage = new ErrorMessage();
            if (err instanceof FieldError fieldError) {
                errorMessage.setField(fieldError.getField());
                errorMessage.setBindingFailure(fieldError.isBindingFailure());
                if (fieldError.getRejectedValue() instanceof String){
                    errorMessage.setRejectedValue((String) fieldError.getRejectedValue());
                }else if (fieldError.getRejectedValue() instanceof Integer){
                    errorMessage.setRejectedValue(String.valueOf(fieldError.getRejectedValue()));
                }
            }
            errorMessage.setDefaultMessage(err.getDefaultMessage());
            errorMessage.setObjectName(err.getObjectName());
            errorMessage.setCode(err.getCode());
            errorMessageList.add(errorMessage);
        });
        ResponseMessage<ErrorMessage> responseMessage = new ResponseMessage<>();
        responseMessage.setCode(HttpStatus.BAD_REQUEST.value());
        responseMessage.setStatus(HttpStatus.BAD_REQUEST.value());
        responseMessage.setMessage("the data supplied is not correct");
        responseMessage.getData().addAll(errorMessageList);
        return responseMessage;
    }

    // Auction configurations
    public static AuctionConfigs mapToAuctionConfig(AuctionConfigRequestDTO auctionConfigRequestDTO) {
        if (auctionConfigRequestDTO == null)
            return null;

        AuctionConfigs auctionConfig = new AuctionConfigs();
        auctionConfig.setAuctionConfigId(auctionConfigRequestDTO.getAuctionConfigId());
        auctionConfig.setAuctionConfigType(auctionConfigRequestDTO.getAuctionConfigType());
        auctionConfig.setCanPresidentEndose(auctionConfigRequestDTO.isCanPresidentEndose());
        auctionConfig.setInitialPrice(auctionConfigRequestDTO.getInitialPrice());
        auctionConfig.setEndoserRequired(auctionConfigRequestDTO.isEndoserRequired());

        return auctionConfig;
    }
    public static AuctionConfigResponseDTO mapToAuctionConfigResponseDTO(AuctionConfigs auctionConfig) {
        if (auctionConfig== null)
            return null;

        AuctionConfigResponseDTO auctionConfigResponseDTO = new AuctionConfigResponseDTO();
        auctionConfigResponseDTO.setAuctionConfigId(auctionConfig.getAuctionConfigId());
        auctionConfigResponseDTO.setAuctionConfigType(auctionConfig.getAuctionConfigType());
        auctionConfigResponseDTO.setInitialPrice(auctionConfig.getInitialPrice());
        auctionConfigResponseDTO.setEndoserRequired(auctionConfig.isEndoserRequired());
        auctionConfigResponseDTO.setCanPresidentEndose(auctionConfig.isCanPresidentEndose());
        //auctionConfigResponseDTO.setCycle(mapToCycleDTO(auctionConfig.getCycle()));

        return auctionConfigResponseDTO;
    }
    public static List<AuctionConfigResponseDTO> mapToAuctionConfigDTOList(List<AuctionConfigs> auctionConfigList) {
        if (auctionConfigList.isEmpty())
            return new ArrayList<>();

        return auctionConfigList.stream()
                .map(Mapstruct::mapToAuctionConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // Contribution configurations
    public static ContributionConfigs mapToContributionConfig(ContributionConfigRequestDTO contributionConfigRequestDTO) {
        if (contributionConfigRequestDTO == null)
            return null;

        ContributionConfigs contributionConfig = new ContributionConfigs();
        contributionConfig.setContributionConfigId(contributionConfigRequestDTO.getContributionConfigId());
        contributionConfig.setAmountPerShare(contributionConfigRequestDTO.getAmountPerShare());
        contributionConfig.setMaxPartNumber(contributionConfigRequestDTO.getMaxPartNumber());
        contributionConfig.setMinValuePerFraction(contributionConfigRequestDTO.getMinValuePerFraction());

        return contributionConfig;
    }
    public static ContributionConfigResponseDTO mapToContributionConfigResponseDTO(ContributionConfigs contributionConfig) {
        if (contributionConfig == null)
            return null;

        ContributionConfigResponseDTO contributionConfigResponseDTO = new ContributionConfigResponseDTO();
        contributionConfigResponseDTO.setContributionConfigId(contributionConfig.getContributionConfigId());
        contributionConfigResponseDTO.setAmountPerShare(contributionConfig.getAmountPerShare());
        contributionConfigResponseDTO.setMaxPartNumber(contributionConfig.getMaxPartNumber());
        contributionConfigResponseDTO.setMinValuePerFraction(contributionConfig.getMinValuePerFraction());
       // contributionConfigResponseDTO.setCycle(mapToCycleDTO(contributionConfig.getCycle()));

        return contributionConfigResponseDTO;
    }
    public static List<ContributionConfigResponseDTO> mapToContributionConfigDTOList(List<ContributionConfigs> contributionConfigList) {
        if (contributionConfigList.isEmpty())
            return new ArrayList<>();

        return contributionConfigList.stream()
                .map(Mapstruct::mapToContributionConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // FinancialBankAccount configurations
    public static FinancialAccountConfigBankAccounts mapToFinancialBankAccountConfig(FinancialAccountConfigRequestDTO financialAccountConfigRequestDTO) {
        if (financialAccountConfigRequestDTO == null)
            return null;

        FinancialAccountConfigBankAccounts financialAccountConfigBankAccount = new FinancialAccountConfigBankAccounts();
        financialAccountConfigBankAccount.setFinancialAccountConfigBankAccountId(financialAccountConfigRequestDTO.getFinancialAccountConfigId());
        financialAccountConfigBankAccount.setBankNumber(financialAccountConfigRequestDTO.getAccountNumber());

        return financialAccountConfigBankAccount;
    }
    public static FinancialAccountConfigResponseDTO mapToFinancialBankAccountConfigResponseDTO(FinancialAccountConfigBankAccounts financialAccountConfigBankAccount) {
        if (financialAccountConfigBankAccount == null)
            return null;

        FinancialAccountConfigResponseDTO financialAccountConfigResponseDTO = new FinancialAccountConfigResponseDTO();
        financialAccountConfigResponseDTO.setFinancialAccountConfigId(financialAccountConfigBankAccount.getFinancialAccountConfigBankAccountId());
        financialAccountConfigResponseDTO.setAccountNumber(financialAccountConfigBankAccount.getBankNumber());
        financialAccountConfigResponseDTO.setOperator(mapToOperatorDTO(financialAccountConfigBankAccount.getOperator()));

        return financialAccountConfigResponseDTO;
    }
    public static List<FinancialAccountConfigResponseDTO> mapToFinancialBankAccountConfigResponseDTOList(List<FinancialAccountConfigBankAccounts> financialAccountConfigBankAccountList) {
        if (financialAccountConfigBankAccountList.isEmpty())
            return new ArrayList<>();

        return financialAccountConfigBankAccountList.stream()
                .map(Mapstruct::mapToFinancialBankAccountConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // FinancialMobileAccount configurations
    public static FinancialAccountConfigMobileAccounts mapToFinancialMobileAccountConfig(FinancialAccountConfigRequestDTO financialAccountConfigRequestDTO) {
        if (financialAccountConfigRequestDTO == null)
            return null;

        FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount = new FinancialAccountConfigMobileAccounts();
        financialAccountConfigMobileAccount.setFinancialAccountConfigMobileAccountId(financialAccountConfigRequestDTO.getFinancialAccountConfigId());
        financialAccountConfigMobileAccount.setMobileNumber(financialAccountConfigRequestDTO.getAccountNumber());

        return financialAccountConfigMobileAccount;
    }
    public static FinancialAccountConfigResponseDTO mapToFinancialMobileAccountConfigResponseDTO(FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount) {
        if (financialAccountConfigMobileAccount == null)
            return null;

        FinancialAccountConfigResponseDTO financialAccountConfigResponseDTO = new FinancialAccountConfigResponseDTO();
        financialAccountConfigResponseDTO.setFinancialAccountConfigId(financialAccountConfigMobileAccount.getFinancialAccountConfigMobileAccountId());
        financialAccountConfigResponseDTO.setAccountNumber(financialAccountConfigMobileAccount.getMobileNumber());
        financialAccountConfigResponseDTO.setOperator(mapToOperatorDTO(financialAccountConfigMobileAccount.getOperator()));

        return financialAccountConfigResponseDTO;
    }
    public static List<FinancialAccountConfigResponseDTO> mapToFinancialMobileAccountConfigResponseDTOList(List<FinancialAccountConfigMobileAccounts> financialAccountConfigMobileAccountList) {
        if (financialAccountConfigMobileAccountList.isEmpty())
            return new ArrayList<>();

        return financialAccountConfigMobileAccountList.stream()
                .map(Mapstruct::mapToFinancialMobileAccountConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // Loan configurations
    public static LoanConfigs mapToLoanConfig(LoanConfigRequestDTO loanConfigRequestDTO) {
        if (loanConfigRequestDTO == null)
            return null;

        LoanConfigs loanConfig = new LoanConfigs();
        loanConfig.setLoanConfigId(loanConfigRequestDTO.getLoanConfigId());
        loanConfig.setDuration(loanConfigRequestDTO.getDuration());
        loanConfig.setInterestRate(loanConfigRequestDTO.getInterestRate());

        return loanConfig;
    }
    public static LoanConfigResponseDTO mapToLoanConfigResponseDTO(LoanConfigs loanConfig) {
        if (loanConfig == null)
            return null;

        LoanConfigResponseDTO loanConfigResponseDTO = new LoanConfigResponseDTO();
        loanConfigResponseDTO.setLoanConfigId(loanConfig.getLoanConfigId());
        loanConfigResponseDTO.setDuration(loanConfig.getDuration());
        loanConfigResponseDTO.setInterestRate(loanConfig.getInterestRate());
       // loanConfigResponseDTO.setCycle(mapToCycleDTO(loanConfig.getCycle()));

        return loanConfigResponseDTO;
    }
    public static List<LoanConfigResponseDTO> mapToLoanConfigDTOList(List<LoanConfigs> loanConfigList) {
        if (loanConfigList.isEmpty())
            return new ArrayList<>();

        return loanConfigList.stream()
                .map(Mapstruct::mapToLoanConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // Operator configurations
    public static Operators mapToOperator(OperatorDTO operatorDTO) {
        if (operatorDTO == null)
            return null;

        Operators operator = new Operators();
        operator.setOperatorId(operatorDTO.getOperatorId());
        operator.setName(operatorDTO.getName());
        operator.setUrl(operatorDTO.getUrl());

        return operator;
    }
    public static OperatorDTO mapToOperatorDTO(Operators operator) {
        if (operator == null)
            return null;

        OperatorDTO operatorDto = new OperatorDTO();
        operatorDto.setOperatorId(operator.getOperatorId());
        operatorDto.setName(operator.getName());
        operatorDto.setUrl(operator.getUrl());

        return operatorDto;
    }
    public static List<OperatorDTO> mapToOperatorsDTOList(List<Operators> operatorList) {
        if (operatorList.isEmpty())
            return new ArrayList<>();

        return operatorList.stream()
                .map(Mapstruct::mapToOperatorDTO)
                .collect(Collectors.toList());
    }

    // Sanction configurations
    public static SanctionConfigs mapToSanctionConfig(SanctionConfigRequestDTO sanctionConfigRequestDTO) {
        if (sanctionConfigRequestDTO == null)
            return null;

        SanctionConfigs sanctionConfig = new SanctionConfigs();
        sanctionConfig.setSanctionConfigId(sanctionConfigRequestDTO.getSanctionConfigId());
        sanctionConfig.setName(sanctionConfigRequestDTO.getName());
        sanctionConfig.setPercentageLevy(sanctionConfigRequestDTO.getPercentageLevy());
        sanctionConfig.setSanctionConfigType(sanctionConfigRequestDTO.getSanctionConfigType());
        sanctionConfig.setValue(sanctionConfigRequestDTO.getValue());

        return sanctionConfig;
    }
    public static SanctionConfigResponseDTO mapToSanctionConfigResponseDTO(SanctionConfigs sanctionConfig) {
        if (sanctionConfig == null)
            return null;

        SanctionConfigResponseDTO sanctionConfigResponseDTO = new SanctionConfigResponseDTO();
        sanctionConfigResponseDTO.setSanctionConfigId(sanctionConfig.getSanctionConfigId());
        sanctionConfigResponseDTO.setName(sanctionConfig.getName());
        sanctionConfigResponseDTO.setPercentageLevy(sanctionConfig.getPercentageLevy());
        sanctionConfigResponseDTO.setSanctionConfigType(sanctionConfig.getSanctionConfigType());
        sanctionConfigResponseDTO.setValue(sanctionConfig.getValue());
        //sanctionConfigResponseDTO.setCycle(mapToCycleDTO(sanctionConfig.getCycle()));

        return sanctionConfigResponseDTO;
    }
    public static List<SanctionConfigResponseDTO> mapToSanctionConfigDTOList(List<SanctionConfigs> sanctionConfigList) {
        if (sanctionConfigList.isEmpty())
            return new ArrayList<>();

        return sanctionConfigList.stream()
                .map(Mapstruct::mapToSanctionConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // Subscription configurations
    public static SubscriptionConfigs mapToSubscriptionConfig(SubscriptionConfigRequestDTO subscriptionConfigRequestDTO) {
        if (subscriptionConfigRequestDTO == null)
            return null;

        SubscriptionConfigs subscriptionConfig = new SubscriptionConfigs();
        subscriptionConfig.setSubscriptionConfigId(subscriptionConfigRequestDTO.getSubscriptionConfigId());
        subscriptionConfig.setAcceptationNote(subscriptionConfigRequestDTO.getAcceptationNote());
        subscriptionConfig.setCanMakeReminder(subscriptionConfigRequestDTO.isCanMakeReminder());
        subscriptionConfig.setObservationTime(subscriptionConfigRequestDTO.getObservationTime());
        subscriptionConfig.setSubscriptionConfigType(subscriptionConfigRequestDTO.getSubscriptionConfigType());
        subscriptionConfig.setSubscriptionDeadline(subscriptionConfigRequestDTO.getSubscriptionDeadline());

        return subscriptionConfig;
    }
    public static SubscriptionConfigReposneDTO mapToSubscriptionConfigResponseDTO(SubscriptionConfigs subscriptionConfig) {
        if (subscriptionConfig == null)
            return null;

        SubscriptionConfigReposneDTO subscriptionConfigReposneDTO = new SubscriptionConfigReposneDTO();
        subscriptionConfigReposneDTO.setSubscriptionConfigId(subscriptionConfig.getSubscriptionConfigId());
        subscriptionConfigReposneDTO.setCanMakeReminder(subscriptionConfig.isCanMakeReminder());
        subscriptionConfigReposneDTO.setObservationTime(subscriptionConfig.getObservationTime());
        subscriptionConfigReposneDTO.setAcceptationNote(subscriptionConfig.getAcceptationNote());
        subscriptionConfigReposneDTO.setSubscriptionConfigType(subscriptionConfig.getSubscriptionConfigType());
        subscriptionConfigReposneDTO.setSubscriptionDeadline(subscriptionConfig.getSubscriptionDeadline());
        //subscriptionConfigReposneDTO.setCycle(mapToCycleDTO(subscriptionConfig.getCycle()));

        return subscriptionConfigReposneDTO;
    }
    public static List<SubscriptionConfigReposneDTO> mapToSubscriptionConfigDTOList(List<SubscriptionConfigs> subscriptionConfigList) {
        if (subscriptionConfigList.isEmpty())
            return new ArrayList<>();

        return subscriptionConfigList.stream()
                .map(Mapstruct::mapToSubscriptionConfigResponseDTO)
                .collect(Collectors.toList());
    }

    // Subscription Criteria configurations
    public static SubscriptionCriteriaConfigs mapToSubscriptionCriteria(SubscriptionCriteriaConfigRequestDTO subscriptionCriteriaConfigRequestDTO) {
        if (subscriptionCriteriaConfigRequestDTO == null)
            return null;

        SubscriptionCriteriaConfigs subscriptionCriteriaConfig = new SubscriptionCriteriaConfigs();
        subscriptionCriteriaConfig.setSubscriptionCriteriaId(subscriptionCriteriaConfigRequestDTO.getSubscriptionConfigId());
        subscriptionCriteriaConfig.setLabel(subscriptionCriteriaConfigRequestDTO.getLabel());

        return subscriptionCriteriaConfig;
    }
    public static SubscriptionCriteriaConfigResponseDTO mapToSubscriptionCriteriaResponseDTO(SubscriptionCriteriaConfigs subscriptionCriteriaConfig) {
        if (subscriptionCriteriaConfig == null)
            return null;

        SubscriptionCriteriaConfigResponseDTO subscriptionCriteriaConfigResponseDTO = new SubscriptionCriteriaConfigResponseDTO();
        subscriptionCriteriaConfigResponseDTO.setSubscriptionCriteriaId(subscriptionCriteriaConfig.getSubscriptionCriteriaId());
        subscriptionCriteriaConfigResponseDTO.setLabel(subscriptionCriteriaConfig.getLabel());
       // subscriptionCriteriaConfigResponseDTO.setSub"scriptionConfig(subscriptionCriteriaConfig.getSubscriptionConfig());
        return subscriptionCriteriaConfigResponseDTO;
    }
    public static List<SubscriptionCriteriaConfigResponseDTO> mapToSubscriptionCriteriaResponseDTOList(List<SubscriptionCriteriaConfigs> subscriptionCriteriaConfigList) {
        if (subscriptionCriteriaConfigList.isEmpty())
            return new ArrayList<>();

        return subscriptionCriteriaConfigList.stream()
                .map(Mapstruct::mapToSubscriptionCriteriaResponseDTO)
                .collect(Collectors.toList());
    }

    // Subscription Form configurations
    public static SubscriptionFormConfigs mapToSubscriptionFormCriteria(SubscriptionFormConfigRequestDTO subscriptionFormConfigRequestDTO) {
        /*if (subscriptionFormConfigRequestDTO == null)
            return null;*/
        SubscriptionFormConfigs subscriptionFormConfig = new SubscriptionFormConfigs();
        subscriptionFormConfig.setFormId(subscriptionFormConfigRequestDTO.getFormId());
        subscriptionFormConfig.setField(subscriptionFormConfigRequestDTO.getField());
        subscriptionFormConfig.setJoinedFile(subscriptionFormConfigRequestDTO.getJoinedFile());
        subscriptionFormConfig.setSubscriptionFormType(subscriptionFormConfigRequestDTO.getSubscriptionFormType());
        subscriptionFormConfig.setRequired(subscriptionFormConfigRequestDTO.isRequired());
        subscriptionFormConfig.setWeight(subscriptionFormConfigRequestDTO.getWeight());

        return subscriptionFormConfig;
    }
    public static SubscriptionFormConfigResponseDTO mapToSubscriptionFormCriteriaResponseDTO(SubscriptionFormConfigs subscriptionFormConfig) {
        if (subscriptionFormConfig == null)
            return null;

        SubscriptionFormConfigResponseDTO subscriptionFormConfigResponseDTO = new SubscriptionFormConfigResponseDTO();
        subscriptionFormConfigResponseDTO.setFormId(subscriptionFormConfig.getFormId());
        subscriptionFormConfigResponseDTO.setField(subscriptionFormConfig.getField());
        subscriptionFormConfigResponseDTO.setRequired(subscriptionFormConfig.isRequired());
        subscriptionFormConfigResponseDTO.setWeight(subscriptionFormConfig.getWeight());
        //subscriptionFormConfigResponseDTO.setSubscriptionCriteria(subscriptionFormConfig.getSubscriptionCriteria());

        return subscriptionFormConfigResponseDTO;
    }
    public static List<SubscriptionFormConfigResponseDTO> mapToSubscriptionFormCriteriaDTOList(List<SubscriptionFormConfigs> subscriptionFormConfigList) {
        if (subscriptionFormConfigList.isEmpty())
            return new ArrayList<>();

        return subscriptionFormConfigList.stream()
                .map(Mapstruct::mapToSubscriptionFormCriteriaResponseDTO)
                .collect(Collectors.toList());
    }
}
