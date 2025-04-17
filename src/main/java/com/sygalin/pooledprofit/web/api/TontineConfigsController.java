package com.sygalin.pooledprofit.web.api;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.BelongsTo;
import com.sygalin.pooledprofit.configurations.FinancialAccountType;
import com.sygalin.pooledprofit.dto.*;
import com.sygalin.pooledprofit.entities.*;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import com.sygalin.pooledprofit.services.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(path = "/v1/api/manager/tontines/settings")
@AllArgsConstructor
public class TontineConfigsController {
    private Validator validator;
    private AuctionConfigService auctionConfigService;
    private ContributionConfigService contributionConfigService;
    private FinancialAccountConfigService financialAccountConfigService;
    private LoanConfigService loanConfigService;
    private SanctionConfigService sanctionConfigService;
    private SubscriptionConfigService subscriptionConfigService;
    private TontineService tontineService;

    // Auction Configurations
    @GetMapping("/auctions")
    public ResponseMessage<AuctionConfigDTO> getAuction(@RequestParam Long cycleId, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if (tontineId == null || tontineId.isEmpty()){
                throw new  AppException("We can't find a tontine where this auction configuration belongs.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            AuctionConfigs data = auctionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active auction configuration found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<AuctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @PostMapping("/auctions")
    public ResponseMessage<?> saveAuction(@RequestBody AuctionConfigDTO auction, @RequestParam Long cycleId, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new  AppException("We can't find a tontine where this auction configuration can be added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(auction, "auction");
            validator.validate(auction,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            AuctionConfigs auctionConfig = Mapstruct.mapToAuctionConfig(auction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            auctionConfig.setCycle(cycle);
            auctionConfig = auctionConfigService.save(auctionConfig);

            ResponseMessage<AuctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigDTO(auctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/auctions")
    public ResponseMessage<?> updateAuction(@RequestParam Long cycleId, @RequestParam Long id, @RequestBody AuctionConfigDTO auction, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId==null || tontineId.isEmpty()){
                throw new AppException("This auction configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(auction, "auction");
            validator.validate(auction,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            AuctionConfigs auctionConfig = Mapstruct.mapToAuctionConfig(auction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            auctionConfig.setCycle(cycle);
            auctionConfig = auctionConfigService.update(id,auctionConfig);

            ResponseMessage<AuctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigDTO(auctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/auction")
    public ResponseMessage<?> deleteAuction(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if (tontineId==null || tontineId.isEmpty()){
                throw new AppException("this auction configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            AuctionConfigs data = auctionConfigService.delete(cycle,id);

            ResponseMessage<AuctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Contribution Configurations
    @GetMapping("/contributions")
    public ResponseMessage<ContributionConfigDTO> getContribution(@RequestParam Long cycleId, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if (tontineId == null || tontineId.isEmpty()){
                throw new  AppException("We can't find a tontine where this contribution configuration belongs.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            ContributionConfigs data = contributionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active contribution configuration found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<ContributionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToContributionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/contributions")
    public ResponseMessage<?> saveContribution(HttpServletRequest request, @RequestParam Long cycleId, @RequestBody ContributionConfigDTO contribution) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if( tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this contribution configuration can be added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(contribution, "contribution");
            validator.validate(contribution,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            ContributionConfigs contributionConfig = Mapstruct.mapToContributionConfig(contribution);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            contributionConfig.setCycle(cycle);
            contributionConfig = contributionConfigService.save(contributionConfig);

            ResponseMessage<ContributionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToContributionConfigDTO(contributionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/contributions")
    public ResponseMessage<?> updateContribution(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id, @RequestBody ContributionConfigDTO contribution) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This contribution configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(contribution, "auction");
            validator.validate(contribution,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            ContributionConfigs contributionConfig = Mapstruct.mapToContributionConfig(contribution);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            contributionConfig.setCycle(cycle);
            contributionConfig = contributionConfigService.update(id,contributionConfig);

            ResponseMessage<ContributionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToContributionConfigDTO(contributionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/contributions")
    public ResponseMessage<?> deleteContribution(HttpServletRequest request,@RequestParam Long cycleId, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This contribution configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            ContributionConfigs data = contributionConfigService.delete(cycle,id);

            ResponseMessage<ContributionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToContributionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Loan configurations
    @GetMapping("/loans")
    public ResponseMessage<LoanConfigDTO> getLoan(HttpServletRequest request, @RequestParam Long cycleId) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this loan configuration belongs",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            LoanConfigs data = loanConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active loan configuration found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<LoanConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToLoanConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/loans")
    public ResponseMessage<?> saveLoan(HttpServletRequest request,@RequestParam Long cycleId, @RequestBody LoanConfigDTO loan) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this loan configuration can't be added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(loan, "loan");
            validator.validate(loan,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            LoanConfigs loanConfig = Mapstruct.mapToLoanConfig(loan);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            loanConfig.setCycle(cycle);
            loanConfig = loanConfigService.save(loanConfig);

            ResponseMessage<LoanConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToLoanConfigDTO(loanConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/loans")
    public ResponseMessage<?> updateLoan(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id, @RequestBody LoanConfigDTO loan) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");
            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This loan configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(loan, "loan");
            validator.validate(loan,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            LoanConfigs loanConfig = Mapstruct.mapToLoanConfig(loan);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            loanConfig.setCycle(cycle);
            loanConfig = loanConfigService.update(id,loanConfig);

            ResponseMessage<LoanConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToLoanConfigDTO(loanConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/loans")
    public ResponseMessage<?> deleteLoan(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This loan configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            LoanConfigs data = loanConfigService.delete(cycle,id);

            ResponseMessage<LoanConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToLoanConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Sanction configuréations
    @GetMapping("/sanctions")
    public ResponseMessage<SanctionConfigDTO> getSanction(HttpServletRequest request, @RequestParam Long cycleId) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this sanction configuration belongs.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SanctionConfigs data = sanctionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active sanction configuration found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SanctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/sanctions")
    public ResponseMessage<?> saveSanction(HttpServletRequest request, @RequestParam Long cycleId, @RequestBody SanctionConfigDTO sanction) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this sanction configuration can be added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(sanction, "sanction");
            validator.validate(sanction,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SanctionConfigs sanctionConfig = Mapstruct.mapToSanctionConfig(sanction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            sanctionConfig.setCycle(cycle);
            sanctionConfig = sanctionConfigService.save(sanctionConfig);

            ResponseMessage<SanctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigDTO(sanctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/sanctions")
    public ResponseMessage<?> updateSanction(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id, @RequestBody SanctionConfigDTO sanction) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This sanction configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(sanction, "sanction");
            validator.validate(sanction,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SanctionConfigs sanctionConfig = Mapstruct.mapToSanctionConfig(sanction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            sanctionConfig.setCycle(cycle);
            sanctionConfig = sanctionConfigService.update(id,sanctionConfig);

            ResponseMessage<SanctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigDTO(sanctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/sanctions")
    public ResponseMessage<?> deleteSanction(HttpServletRequest request,@RequestParam Long cycleId, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This sanction configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SanctionConfigs data = sanctionConfigService.delete(cycle,id);

            ResponseMessage<SanctionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Subscription configurations
    @GetMapping("/subscriptions")
    public ResponseMessage<SubscriptionConfigDTO> getSubscription(HttpServletRequest request, @RequestParam Long cycleId) throws AppException{
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this subscription configuration belongs.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SubscriptionConfigs data = subscriptionConfigService.getSubscriptionConfigEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active subscription configuration found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }


    @PostMapping("/subscriptions")
    public ResponseMessage<?> saveSubscription(HttpServletRequest request, @RequestParam Long cycleId, @RequestBody SubscriptionConfigDTO subscription) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontine");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong =(BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new  AppException("We can't find a tontine where this subscription configuration can be added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(subscription, "subscription");
            validator.validate(subscription,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionConfigs subscriptionConfig = Mapstruct.mapToSubscriptionConfig(subscription);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            subscriptionConfig.setCycle(cycle);
            subscriptionConfig = subscriptionConfigService.saveSubscriptionConfig(subscriptionConfig);

            ResponseMessage<SubscriptionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigDTO(subscriptionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/subscriptions")
    public ResponseMessage<?> updateSubscription(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id, @RequestBody SubscriptionConfigDTO subscription) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This subscription configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(subscription, "subscription");
            validator.validate(subscription,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionConfigs subscriptionConfig = Mapstruct.mapToSubscriptionConfig(subscription);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,cycleId);
            subscriptionConfig.setCycle(cycle);
            subscriptionConfig = subscriptionConfigService.updateSubscriptionConfig(id,subscriptionConfig);

            ResponseMessage<SubscriptionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigDTO(subscriptionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/subscriptions")
    public ResponseMessage<?> deleteSubscription(HttpServletRequest request, @RequestParam Long cycleId, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId ==  null || tontineId.isEmpty()){
                throw new AppException("This subscription configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SubscriptionConfigs data = subscriptionConfigService.deleteSubscriptionConfig(cycle,id);

            ResponseMessage<SubscriptionConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // SubscriptionCriteria configurations
    @GetMapping("/subscription-criterias")
    public ResponseMessage<SubscriptionCriteriaConfigDTO> getSubscriptionCriteria(HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId ==  null || tontineId.isEmpty()){
                throw new AppException("We can't find a subscription configuration where this subscription criteria belongs.", HttpStatus.BAD_REQUEST.value());
            }
            List<SubscriptionCriteriaConfigs> data = subscriptionConfigService.getSubscriptionCriteriaEnabled();

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active subscription criterias found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionCriteriaConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().addAll(Mapstruct.mapToSubscriptionCriteriaDTOList(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/subscription-criterias")
    public ResponseMessage<?> saveSubscriptionCriteria(HttpServletRequest request, @RequestParam Long subscriptionId, @RequestBody SubscriptionCriteriaConfigDTO subscriptionCriteria) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this subscription criteria can ba added.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(subscriptionCriteria, "subscriptionCriteria");
            validator.validate(subscriptionCriteria,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionCriteriaConfigs subscription = Mapstruct.mapToSubscriptionCriteria(subscriptionCriteria);
            SubscriptionConfigs subscriptionConfig = subscriptionConfigService.getSubscriptionConfigById(subscriptionId);
            subscription.setSubscriptionConfig(subscriptionConfig);
            subscription = subscriptionConfigService.saveSubscriptionCriteria(subscription);

            ResponseMessage<SubscriptionCriteriaConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaDTO(subscription));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/subscription-criterias")
    public ResponseMessage<?> updateSubscriptionCriteria(HttpServletRequest request, @RequestParam Long subscriptionId, @RequestParam Long id, @RequestBody SubscriptionCriteriaConfigDTO subscriptionCriteria) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This subscription criteria can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(subscriptionCriteria, "subscriptionCriteria");
            validator.validate(subscriptionCriteria,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionCriteriaConfigs subscription = Mapstruct.mapToSubscriptionCriteria(subscriptionCriteria);

            SubscriptionConfigs  subscriptionConfig = subscriptionConfigService.getSubscriptionConfigById(subscriptionId);
            subscription.setSubscriptionConfig(subscriptionConfig);
            subscription = subscriptionConfigService.updateSubscriptionCriteria(id,subscription);

            ResponseMessage<SubscriptionCriteriaConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaDTO(subscription));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/subscription-criterias")
    public ResponseMessage<?> deleteSubscriptionCriteria(HttpServletRequest request, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This subscription criteria can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());
            }

            SubscriptionCriteriaConfigs data = subscriptionConfigService.deleteSubscriptionCriteria(id);

            ResponseMessage<SubscriptionCriteriaConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Form configurations
    @GetMapping("/subscription-form-configs")
    public ResponseMessage<SubscriptionFormConfigDTO> getSubscriptionForm(HttpServletRequest request) throws  AppException{
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this subscription form belongs.",HttpStatus.BAD_REQUEST.value());
            }
            List<SubscriptionFormConfigs> data = subscriptionConfigService.getSubscriptionFormCriteriaEnabled();

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Active subscription forms found";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionFormConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().addAll(Mapstruct.mapToSubscriptionFormCriteriaDTOList(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @PostMapping("/subscription-form-configs")
    public ResponseMessage<?> saveSubscriptionForm(HttpServletRequest request, @RequestParam Long subscriptionId, @RequestBody SubscriptionFormConfigDTO form) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this subscription form can be added.", HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(form, "form");
            validator.validate(form,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionFormConfigs subscriptionFormConfigs = Mapstruct.mapToSubscriptionFormCriteria(form);
            SubscriptionCriteriaConfigs subscriptionCriteria = subscriptionConfigService.getSubscriptionCriteriaById(subscriptionId);
            subscriptionFormConfigs.setSubscriptionCriteria(subscriptionCriteria);
            subscriptionFormConfigs = subscriptionConfigService.saveSubscriptionFormCriteria(subscriptionFormConfigs);

            ResponseMessage<SubscriptionFormConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaDTO(subscriptionFormConfigs));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @PutMapping("/subscription-form-configs")
    public ResponseMessage<?> updateSubscriptionForm(HttpServletRequest request, @RequestParam Long subscriptionId, @RequestParam Long id, @RequestBody SubscriptionFormConfigDTO form) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This subscription form can't be updated because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(form, "form");
            validator.validate(form,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            SubscriptionFormConfigs subscriptionFormConfigs = Mapstruct.mapToSubscriptionFormCriteria(form);
            SubscriptionCriteriaConfigs subscriptionCriteria = subscriptionConfigService.getSubscriptionCriteriaById(subscriptionId);
            subscriptionFormConfigs.setSubscriptionCriteria(subscriptionCriteria);
            subscriptionFormConfigs = subscriptionConfigService.updateSubscriptionFormCriteria(id, subscriptionFormConfigs);

            ResponseMessage<SubscriptionFormConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The update is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaDTO(subscriptionFormConfigs));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/subscription-form-configs")
    public ResponseMessage<?> deleteSubscriptionForm(HttpServletRequest request, @RequestParam Long id) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This subscription form can't be deleted because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());
            }
            SubscriptionFormConfigs data = subscriptionConfigService.deleteSubscriptionFormCriteria(id);

            ResponseMessage<SubscriptionFormConfigDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("The deletion is successful.");
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // FinancialAccount configurations
    @GetMapping("/financial-accounts")
    public ResponseMessage<?> getAllFinancialAccounts(HttpServletRequest request, @RequestParam FinancialAccountType financialAccountType) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this financial account configuration belongs.", HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            String message;
            int status;
            if (financialAccountType == FinancialAccountType.BANK) {
                List<FinancialAccountConfigBankAccounts> datas = financialAccountConfigService.getAllFinancialBankAccountEnabled(tontine);

                if (datas.isEmpty()) {
                    message = "No element found";
                    status = HttpStatus.NOT_FOUND.value();
                }else{
                    message = "List of financial bank accounts";
                    status = HttpStatus.OK.value();
                }

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(status);
                responseMessage.setMessage(message);
                responseMessage.getData().addAll(Mapstruct.mapToFinancialBankAccountConfigDTOList(datas));

                return responseMessage;
            }else{
                List<FinancialAccountConfigMobileAccounts> datas = financialAccountConfigService.getAllFinancialMobileAccountEnabled(tontine);

                if (datas.isEmpty()) {
                    message = "No element found";
                    status = HttpStatus.NOT_FOUND.value();
                }else{
                    message = "List of financial mobile accounts";
                    status = HttpStatus.OK.value();
                }

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(status);
                responseMessage.setMessage(message);
                responseMessage.getData().addAll(Mapstruct.mapToFinancialMobileAccountConfigDTOList(datas));

                return responseMessage;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @GetMapping("/financial-account")
    public ResponseMessage<?> getFinancialAccountByNumberAccount(HttpServletRequest request, @RequestParam FinancialAccountType financialAccountType, @RequestParam String numberAccount) throws  AppException{
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this financial account configuration belongs.", HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            String message;
            int status;

            if (financialAccountType == FinancialAccountType.BANK) {
                FinancialAccountConfigBankAccounts data = financialAccountConfigService.getFinancialBankAccountByNumberAccount(tontine,numberAccount);

                if (data == null) {
                    message = "No element found";
                    status = HttpStatus.NOT_FOUND.value();
                }else{
                    message = "Active financial bank account found";
                    status = HttpStatus.OK.value();
                }

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(status);
                responseMessage.setMessage(message);
                responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigDTO(data));

                return responseMessage;
            }else{
                FinancialAccountConfigMobileAccounts data = financialAccountConfigService.getFinancialMobileAccountByNumberAccount(tontine,numberAccount);

                if (data == null) {
                    message = "No element found";
                    status = HttpStatus.NOT_FOUND.value();
                }else{
                    message = "Active mobile account found";
                    status = HttpStatus.OK.value();
                }

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(status);
                responseMessage.setMessage(message);
                responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigDTO(data));

                return responseMessage;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/financial-accounts")
    public ResponseMessage<?> saveFinancialAccount(@RequestBody FinancialAccountConfigDTO financialAccount, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("We can't find a tontine where this financial account configuration can be added.", HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(financialAccount, "financialBankAccount");
            validator.validate(financialAccount,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            if (financialAccount.getFinancialAccountType() == FinancialAccountType.BANK) {
                FinancialAccountConfigBankAccounts financialAccountConfig = Mapstruct.mapToFinancialBankAccountConfig(financialAccount);
                Tontines tontine = tontineService.getById(tontineId, identification, belong);
                financialAccountConfig.setTontine(tontine);
                financialAccountConfig = financialAccountConfigService.saveFinancialBankAccount(financialAccountConfig);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("Registration successfully completed.");
                responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigDTO(financialAccountConfig));

                return responseMessage;
            }else{
                FinancialAccountConfigMobileAccounts financialAccountConfig = Mapstruct.mapToFinancialMobileAccountConfig(financialAccount);
                Tontines tontine = tontineService.getById(tontineId, identification, belong);
                financialAccountConfig.setTontine(tontine);
                financialAccountConfig = financialAccountConfigService.saveFinancialMobileAccount(financialAccountConfig);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("Registration successfully completed.");
                responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigDTO(financialAccountConfig));

                return responseMessage;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/financial-accounts")
    public ResponseMessage<?> updateFinancialAccount(@RequestParam String id, @RequestBody FinancialAccountConfigDTO financialAccount, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong= (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This financial account configuration can't be updated because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());
            }

            Errors errors = new BeanPropertyBindingResult(financialAccount, "financialBankAccount");
            validator.validate(financialAccount,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            if (financialAccount.getFinancialAccountType() == FinancialAccountType.BANK) {
                FinancialAccountConfigBankAccounts financialAccountConfig = Mapstruct.mapToFinancialBankAccountConfig(financialAccount);
                Tontines tontine = tontineService.getById(tontineId, identification, belong);
                financialAccountConfig.setTontine(tontine);
                financialAccountConfig = financialAccountConfigService.updateFinancialBankAccount(id,financialAccountConfig);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("The update is successful.");
                responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigDTO(financialAccountConfig));

                return responseMessage;
            }else{
                FinancialAccountConfigMobileAccounts financialAccountConfig = Mapstruct.mapToFinancialMobileAccountConfig(financialAccount);
                Tontines tontine = tontineService.getById(tontineId, identification, belong);
                financialAccountConfig.setTontine(tontine);
                financialAccountConfig = financialAccountConfigService.updateFinancialMobileAccount(id,financialAccountConfig);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("The update is successful.");
                responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigDTO(financialAccountConfig));

                return responseMessage;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @DeleteMapping("/financial-accounts")
    public ResponseMessage<?> deleteFinancialAccount(@RequestParam String id, @RequestParam FinancialAccountType financialAccountType, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo  belong= (BelongsTo) request.getAttribute("belong");

            if(tontineId == null || tontineId.isEmpty()){
                throw new AppException("This financial account configuration can't be deleted because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());
            }

            Tontines tontine = tontineService.getById(tontineId, identification, belong);

            if (financialAccountType == FinancialAccountType.BANK) {
                FinancialAccountConfigBankAccounts data = financialAccountConfigService.deleteFinancialBankAccount(tontine,id);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("The deletion is successful.");
                responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigDTO(data));

                return responseMessage;
            }else{
                FinancialAccountConfigMobileAccounts data = financialAccountConfigService.deleteFinancialMobileAccount(tontine,id);

                ResponseMessage<FinancialAccountConfigDTO> responseMessage = new ResponseMessage<>();
                responseMessage.setStatus(HttpStatus.OK.value());
                responseMessage.setCode(HttpStatus.OK.value());
                responseMessage.setMessage("The deletion is successful.");
                responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigDTO(data));

                return responseMessage;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    //Operators configuration
    @GetMapping("/operaors")
    public ResponseMessage<OperatorDTO> getAllOperators() throws AppException {
        try {
            List<Operators> data = financialAccountConfigService.getAllOperators();

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "List of operators";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<OperatorDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().addAll(Mapstruct.mapToOperatorsDTOList(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @GetMapping("/operators")
    public ResponseMessage<OperatorDTO> getOperatorById(@RequestParam Long operatorId) throws AppException {
        try {
            Operators data = financialAccountConfigService.getOperatorById(operatorId);

            String message;
            int status;
            if (data == null) {
                message = "No element found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Operator data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<OperatorDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToOperatorDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/operators")
    public ResponseMessage<?> saveOperator(@RequestBody OperatorDTO operator) throws AppException {
        try {
            Errors errors = new BeanPropertyBindingResult(operator, "operator");
            validator.validate(operator,errors);

            if (errors.hasErrors()){
                return Mapstruct.errorsHandle(errors);
            }

            Operators operators = Mapstruct.mapToOperator(operator);
            operators = financialAccountConfigService.saveOperator(operators);

            ResponseMessage<OperatorDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(HttpStatus.OK.value());
            responseMessage.setCode(HttpStatus.OK.value());
            responseMessage.setMessage("Registration successfully completed.");
            responseMessage.getData().add(Mapstruct.mapToOperatorDTO(operators));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
}