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
    public static AuctionConfigs mapToAuctionConfig(AuctionConfigDTO auctionConfigDTO) {
        if (auctionConfigDTO == null) {
            return null;
        }
        AuctionConfigs auctionConfig = new AuctionConfigs();
        auctionConfig.setAuctionConfigId(auctionConfigDTO.getAuctionConfigId());
        auctionConfig.setAuctionConfigType(auctionConfigDTO.getAuctionConfigType());
        auctionConfig.setCanPresidentEndose(auctionConfigDTO.isCanPresidentEndose());
        auctionConfig.setInitialPrice(auctionConfigDTO.getInitialPrice());
        auctionConfig.setEndoserRequired(auctionConfigDTO.isEndoserRequired());

        return auctionConfig;
    }

    public static AuctionConfigDTO mapToAuctionConfigDTO(AuctionConfigs auctionConfig) {
        if (auctionConfig== null) {
            return null;
        }
        AuctionConfigDTO auctionConfigDTO = new AuctionConfigDTO();
        auctionConfigDTO.setAuctionConfigId(auctionConfig.getAuctionConfigId());
        auctionConfigDTO.setAuctionConfigType(auctionConfig.getAuctionConfigType());
        auctionConfigDTO.setInitialPrice(auctionConfig.getInitialPrice());
        auctionConfigDTO.setEndoserRequired(auctionConfig.isEndoserRequired());
        auctionConfigDTO.setCanPresidentEndose(auctionConfig.isCanPresidentEndose());

        return auctionConfigDTO;
    }

    public static List<AuctionConfigDTO> mapToAuctionConfigDTOList(List<AuctionConfigs> auctionConfigList) {
        if (auctionConfigList == null) {
            return null;
        }
        return auctionConfigList.stream()
                .map(Mapstruct::mapToAuctionConfigDTO)
                .collect(Collectors.toList());
    }

    // Contribution configurations
    public static ContributionConfigs mapToContributionConfig(ContributionConfigDTO contributionConfigDTO) {
        if (contributionConfigDTO == null) {
            return null;
        }
        ContributionConfigs contributionConfig = new ContributionConfigs();
        contributionConfig.setContributionConfigId(contributionConfigDTO.getContributionConfigId());
        contributionConfig.setAmountPerShare(contributionConfigDTO.getAmountPerShare());
        contributionConfig.setMaxPartNumber(contributionConfigDTO.getMaxPartNumber());
        contributionConfig.setMinValuePerFraction(contributionConfigDTO.getMinValuePerFraction());

        return contributionConfig;
    }

    public static ContributionConfigDTO mapToContributionConfigDTO(ContributionConfigs contributionConfig) {
        if (contributionConfig == null) {
            return null;
        }
        ContributionConfigDTO contributionConfigDTO = new ContributionConfigDTO();
        contributionConfigDTO.setContributionConfigId(contributionConfig.getContributionConfigId());
        contributionConfigDTO.setAmountPerShare(contributionConfig.getAmountPerShare());
        contributionConfigDTO.setMaxPartNumber(contributionConfig.getMaxPartNumber());
        contributionConfigDTO.setMinValuePerFraction(contributionConfig.getMinValuePerFraction());

        return contributionConfigDTO;
    }

    public static List<ContributionConfigDTO> mapToContributionConfigDTOList(List<ContributionConfigs> contributionConfigList) {
        if (contributionConfigList == null) {
            return null;
        }
        return contributionConfigList.stream()
                .map(Mapstruct::mapToContributionConfigDTO)
                .collect(Collectors.toList());
    }

    // FinancialBankAccount configurations
    public static FinancialAccountConfigBankAccounts mapToFinancialBankAccountConfig(FinancialAccountConfigDTO financialAccountConfigDTO) {
        if (financialAccountConfigDTO == null) {
            return null;
        }
        FinancialAccountConfigBankAccounts financialAccountConfigBankAccount = new FinancialAccountConfigBankAccounts();
        financialAccountConfigBankAccount.setFinancialAccountConfigBankAccountId(financialAccountConfigDTO.getFinancialAccountConfigId());
        financialAccountConfigBankAccount.setBankNumber(financialAccountConfigDTO.getAccountNumber());

        return financialAccountConfigBankAccount;
    }

    public static FinancialAccountConfigDTO mapToFinancialBankAccountConfigDTO(FinancialAccountConfigBankAccounts financialAccountConfigBankAccount) {
        if (financialAccountConfigBankAccount == null) {
            return null;
        }
        FinancialAccountConfigDTO financialAccountConfigDTO = new FinancialAccountConfigDTO();
        financialAccountConfigDTO.setFinancialAccountConfigId(financialAccountConfigBankAccount.getFinancialAccountConfigBankAccountId());
        financialAccountConfigDTO.setAccountNumber(financialAccountConfigBankAccount.getBankNumber());

        return financialAccountConfigDTO;
    }

    public static List<FinancialAccountConfigDTO> mapToFinancialBankAccountConfigDTOList(List<FinancialAccountConfigBankAccounts> financialAccountConfigBankAccountList) {
        if (financialAccountConfigBankAccountList == null) {
            return null;
        }
        return financialAccountConfigBankAccountList.stream()
                .map(Mapstruct::mapToFinancialBankAccountConfigDTO)
                .collect(Collectors.toList());
    }

    // FinancialMobileAccount configurations
    public static FinancialAccountConfigMobileAccounts mapToFinancialMobileAccountConfig(FinancialAccountConfigDTO financialAccountConfigDTO) {
        if (financialAccountConfigDTO == null) {
            return null;
        }
        FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount = new FinancialAccountConfigMobileAccounts();
        financialAccountConfigMobileAccount.setFinancialAccountConfigMobileAccountId(financialAccountConfigDTO.getFinancialAccountConfigId());
        financialAccountConfigMobileAccount.setMobileNumber(financialAccountConfigDTO.getAccountNumber());

        return financialAccountConfigMobileAccount;
    }

    public static FinancialAccountConfigDTO mapToFinancialMobileAccountConfigDTO(FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount) {
        if (financialAccountConfigMobileAccount == null) {
            return null;
        }
        FinancialAccountConfigDTO financialAccountConfigDTO = new FinancialAccountConfigDTO();
        financialAccountConfigDTO.setFinancialAccountConfigId(financialAccountConfigMobileAccount.getFinancialAccountConfigMobileAccountId());
        financialAccountConfigDTO.setAccountNumber(financialAccountConfigMobileAccount.getMobileNumber());

        return financialAccountConfigDTO;
    }

    public static List<FinancialAccountConfigDTO> mapToFinancialMobileAccountConfigDTOList(List<FinancialAccountConfigMobileAccounts> financialAccountConfigMobileAccountList) {
        if (financialAccountConfigMobileAccountList == null) {
            return null;
        }
        return financialAccountConfigMobileAccountList.stream()
                .map(Mapstruct::mapToFinancialMobileAccountConfigDTO)
                .collect(Collectors.toList());
    }

    // Form configurations
    public static SubscriptionFormConfigs mapToSubscriptionFormCriteria(SubscriptionFormConfigDTO subscriptionFormConfigDTO) {
        if (subscriptionFormConfigDTO == null) {
            return null;
        }
        SubscriptionFormConfigs subscriptionFormConfig = new SubscriptionFormConfigs();
        subscriptionFormConfig.setFormId(subscriptionFormConfigDTO.getFormId());
        subscriptionFormConfig.setField(subscriptionFormConfigDTO.getField());
        subscriptionFormConfig.setJoinedFile(subscriptionFormConfigDTO.getJoinedFile());
        subscriptionFormConfig.setSubscriptionFormType(subscriptionFormConfigDTO.getSubscriptionFormType());
        subscriptionFormConfig.setRequired(subscriptionFormConfigDTO.isRequired());
        subscriptionFormConfig.setWeight(subscriptionFormConfigDTO.getWeight());

        return subscriptionFormConfig;
    }

    public static SubscriptionFormConfigDTO mapToSubscriptionFormCriteriaDTO(SubscriptionFormConfigs subscriptionFormConfig) {
        if (subscriptionFormConfig == null) {
            return null;
        }
        SubscriptionFormConfigDTO subscriptionFormConfigDTO = new SubscriptionFormConfigDTO();
        subscriptionFormConfigDTO.setFormId(subscriptionFormConfig.getFormId());
        subscriptionFormConfigDTO.setField(subscriptionFormConfig.getField());
        subscriptionFormConfigDTO.setRequired(subscriptionFormConfig.isRequired());
        subscriptionFormConfigDTO.setWeight(subscriptionFormConfig.getWeight());

        return subscriptionFormConfigDTO;
    }

    public static List<SubscriptionFormConfigDTO> mapToSubscriptionFormCriteriaDTOList(List<SubscriptionFormConfigs> subscriptionFormConfigList) {
        if (subscriptionFormConfigList.isEmpty()) {
            return null;
        }
        return subscriptionFormConfigList.stream()
                .map(Mapstruct::mapToSubscriptionFormCriteriaDTO)
                .collect(Collectors.toList());
    }

    // Loan configurations
    public static LoanConfigs mapToLoanConfig(LoanConfigDTO loanConfigDTO) {
        if (loanConfigDTO == null) {
            return null;
        }
        LoanConfigs loanConfig = new LoanConfigs();
        loanConfig.setLoanConfigId(loanConfigDTO.getLoanConfigId());
        loanConfig.setDuration(loanConfigDTO.getDuration());
        loanConfig.setInterestRate(loanConfigDTO.getInterestRate());

        return loanConfig;
    }

    public static LoanConfigDTO mapToLoanConfigDTO(LoanConfigs loanConfig) {
        if (loanConfig == null) {
            return null;
        }
        LoanConfigDTO loanConfigDTO = new LoanConfigDTO();
        loanConfigDTO.setLoanConfigId(loanConfig.getLoanConfigId());
        loanConfigDTO.setDuration(loanConfig.getDuration());
        loanConfigDTO.setInterestRate(loanConfig.getInterestRate());

        return loanConfigDTO;
    }

    public static List<LoanConfigDTO> mapToLoanConfigDTOList(List<LoanConfigs> loanConfigList) {
        if (loanConfigList.isEmpty()) {
            return null;
        }
        return loanConfigList.stream()
                .map(Mapstruct::mapToLoanConfigDTO)
                .collect(Collectors.toList());
    }

    // Operator configurations
    public static Operators mapToOperator(OperatorDTO operatorDTO) {
        if (operatorDTO == null) {
            return null;
        }
        Operators operator = new Operators();
        operator.setOperatorId(operatorDTO.getOperatorId());
        operator.setName(operatorDTO.getName());
        operator.setUrl(operatorDTO.getUrl());

        return operator;
    }

    public static OperatorDTO mapToOperatorDTO(Operators operator) {
        if (operator == null) {
            return null;
        }
        OperatorDTO operatorDto = new OperatorDTO();
        operatorDto.setOperatorId(operator.getOperatorId());
        operatorDto.setName(operator.getName());
        operatorDto.setUrl(operator.getUrl());

        return operatorDto;
    }

    public static List<OperatorDTO> mapToOperatorsDTOList(List<Operators> operatorList) {
        if (operatorList.isEmpty()) {
            return null;
        }
        return operatorList.stream()
                .map(Mapstruct::mapToOperatorDTO)
                .collect(Collectors.toList());
    }

    // Sanction configurations
    public static SanctionConfigs mapToSanctionConfig(SanctionConfigDTO sanctionConfigDTO) {
        if (sanctionConfigDTO == null) {
            return null;
        }
        SanctionConfigs sanctionConfig = new SanctionConfigs();
        sanctionConfig.setSanctionConfigId(sanctionConfigDTO.getSanctionConfigId());
        sanctionConfig.setName(sanctionConfigDTO.getName());
        sanctionConfig.setPercentageLevy(sanctionConfigDTO.getPercentageLevy());
        sanctionConfig.setSanctionConfigType(sanctionConfigDTO.getSanctionConfigType());
        sanctionConfig.setValue(sanctionConfigDTO.getValue());

        return sanctionConfig;
    }

    public static SanctionConfigDTO mapToSanctionConfigDTO(SanctionConfigs sanctionConfig) {
        if (sanctionConfig == null) {
            return null;
        }
        SanctionConfigDTO sanctionConfigDTO = new SanctionConfigDTO();
        sanctionConfigDTO.setSanctionConfigId(sanctionConfig.getSanctionConfigId());
        sanctionConfigDTO.setName(sanctionConfig.getName());
        sanctionConfigDTO.setPercentageLevy(sanctionConfig.getPercentageLevy());
        sanctionConfigDTO.setSanctionConfigType(sanctionConfig.getSanctionConfigType());
        sanctionConfigDTO.setValue(sanctionConfig.getValue());

        return sanctionConfigDTO;
    }

    public static List<SanctionConfigDTO> mapToSanctionConfigDTOList(List<SanctionConfigs> sanctionConfigList) {
        if (sanctionConfigList.isEmpty()) {
            return null;
        }
        return sanctionConfigList.stream()
                .map(Mapstruct::mapToSanctionConfigDTO)
                .collect(Collectors.toList());
    }

    // Subscription configurations
    public static SubscriptionConfigs mapToSubscriptionConfig(SubscriptionConfigDTO subscriptionConfigDTO) {
        if (subscriptionConfigDTO == null) {
            return null;
        }
        SubscriptionConfigs subscriptionConfig = new SubscriptionConfigs();
        subscriptionConfig.setSubscriptionConfigId(subscriptionConfigDTO.getSubscriptionConfigId());
        subscriptionConfig.setAcceptationNote(subscriptionConfigDTO.getAcceptationNote());
        subscriptionConfig.setCanMakeReminder(subscriptionConfigDTO.isCanMakeReminder());
        subscriptionConfig.setObservationTime(subscriptionConfigDTO.getObservationTime());
        subscriptionConfig.setSubscriptionConfigType(subscriptionConfigDTO.getSubscriptionConfigType());
        subscriptionConfig.setSubscriptionDeadline(subscriptionConfigDTO.getSubscriptionDeadline());

        return subscriptionConfig;
    }

    public static SubscriptionConfigDTO mapToSubscriptionConfigDTO(SubscriptionConfigs subscriptionConfig) {
        if (subscriptionConfig == null) {
            return null;
        }
        SubscriptionConfigDTO subscriptionConfigDTO = new SubscriptionConfigDTO();
        subscriptionConfigDTO.setSubscriptionConfigId(subscriptionConfig.getSubscriptionConfigId());
        subscriptionConfigDTO.setCanMakeReminder(subscriptionConfig.isCanMakeReminder());
        subscriptionConfigDTO.setObservationTime(subscriptionConfig.getObservationTime());
        subscriptionConfigDTO.setAcceptationNote(subscriptionConfig.getAcceptationNote());
        subscriptionConfigDTO.setSubscriptionConfigType(subscriptionConfig.getSubscriptionConfigType());
        subscriptionConfigDTO.setSubscriptionDeadline(subscriptionConfig.getSubscriptionDeadline());

        return subscriptionConfigDTO;
    }

    public static List<SubscriptionConfigDTO> mapToSubscriptionConfigDTOList(List<SubscriptionConfigs> subscriptionConfigList) {
        if (subscriptionConfigList.isEmpty()) {
            return null;
        }
        return subscriptionConfigList.stream()
                .map(Mapstruct::mapToSubscriptionConfigDTO)
                .collect(Collectors.toList());
    }

    // Subscription Criteria configurations
    public static SubscriptionCriteriaConfigs mapToSubscriptionCriteria(SubscriptionCriteriaConfigDTO subscriptionCriteriaConfigDTO) {
        if (subscriptionCriteriaConfigDTO == null) {
            return null;
        }
        SubscriptionCriteriaConfigs subscriptionCriteriaConfig = new SubscriptionCriteriaConfigs();
        subscriptionCriteriaConfig.setSubscriptionCriteriaId(subscriptionCriteriaConfigDTO.getSubscriptionConfigId());
        subscriptionCriteriaConfig.setLabel(subscriptionCriteriaConfigDTO.getLabel());

        return subscriptionCriteriaConfig;
    }

    public static SubscriptionCriteriaConfigDTO mapToSubscriptionCriteriaDTO(SubscriptionCriteriaConfigs subscriptionCriteriaConfig) {
        if (subscriptionCriteriaConfig == null) {
            return null;
        }
        SubscriptionCriteriaConfigDTO subscriptionCriteriaConfigDTO = new SubscriptionCriteriaConfigDTO();
        subscriptionCriteriaConfigDTO.setSubscriptionConfigId(subscriptionCriteriaConfig.getSubscriptionCriteriaId());
        subscriptionCriteriaConfigDTO.setLabel(subscriptionCriteriaConfig.getLabel());

        return subscriptionCriteriaConfigDTO;
    }

    public static List<SubscriptionCriteriaConfigDTO> mapToSubscriptionCriteriaDTOList(List<SubscriptionCriteriaConfigs> subscriptionCriteriaConfigList) {
        if (subscriptionCriteriaConfigList.isEmpty()) {
            return null;
        }
        return subscriptionCriteriaConfigList.stream()
                .map(Mapstruct::mapToSubscriptionCriteriaDTO)
                .collect(Collectors.toList());
    }
}
