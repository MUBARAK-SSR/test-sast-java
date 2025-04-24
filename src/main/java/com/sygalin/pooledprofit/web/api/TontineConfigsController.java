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
    public ResponseMessage<AuctionConfigResponseDTO> getAuction(@RequestParam Long cycleId, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new  AppException("We can't find a tontine where this auction configuration belongs.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            AuctionConfigs data = auctionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "Auction contribution not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Auction configuration data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<AuctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @PostMapping("/auctions")
    public ResponseMessage<?> saveAuction(@RequestBody AuctionConfigRequestDTO auction, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new  AppException("We can't find a tontine where this auction configuration can be added.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(auction, "auction");
            validator.validate(auction,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            AuctionConfigs auctionConfig = Mapstruct.mapToAuctionConfig(auction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,auction.getCycleId());
            auctionConfig.setCycle(cycle);
            auctionConfig = auctionConfigService.save(auctionConfig);

            if (auctionConfig == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<AuctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigResponseDTO(auctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/auctions")
    public ResponseMessage<?> updateAuction(@RequestParam Long id, @RequestBody AuctionConfigRequestDTO auction, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId==null || tontineId.isEmpty())
                throw new AppException("This auction configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(auction, "auction");
            validator.validate(auction,errors);

            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            AuctionConfigs auctionConfig = Mapstruct.mapToAuctionConfig(auction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,auction.getCycleId());
            auctionConfig.setCycle(cycle);
            auctionConfig = auctionConfigService.update(id,auctionConfig);

            if (auctionConfig == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<AuctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigResponseDTO(auctionConfig));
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
            if(request.getAttribute("belong")==null || tontineId==null || tontineId.isEmpty())
                throw new AppException("This auction configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            AuctionConfigs data = auctionConfigService.delete(cycle,id);

            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<AuctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToAuctionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Contribution Configurations
    @GetMapping("/contributions")
    public ResponseMessage<ContributionConfigResponseDTO> getContribution(@RequestParam Long cycleId, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new  AppException("We can't find a tontine where this contribution configuration belongs.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            ContributionConfigs data = contributionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "Contribution configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Contribution configuration data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<ContributionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToContributionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/contributions")
    public ResponseMessage<?> saveContribution(HttpServletRequest request, @RequestBody ContributionConfigRequestDTO contribution) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this contribution configuration can be added.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(contribution, "contribution");
            validator.validate(contribution,errors);

            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            ContributionConfigs contributionConfig = Mapstruct.mapToContributionConfig(contribution);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,contribution.getCycleId());
            contributionConfig.setCycle(cycle);
            contributionConfig = contributionConfigService.save(contributionConfig);

            if (contributionConfig == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<ContributionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToContributionConfigResponseDTO(contributionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/contributions")
    public ResponseMessage<?> updateContribution(HttpServletRequest request, @RequestParam Long id, @RequestBody ContributionConfigRequestDTO contribution) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This contribution configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(contribution, "auction");
            validator.validate(contribution,errors);

            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            ContributionConfigs contributionConfig = Mapstruct.mapToContributionConfig(contribution);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,contribution.getCycleId());
            contributionConfig.setCycle(cycle);
            contributionConfig = contributionConfigService.update(id,contributionConfig);

            if (contributionConfig == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<ContributionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToContributionConfigResponseDTO(contributionConfig));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This contribution configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            ContributionConfigs data = contributionConfigService.delete(cycle,id);

            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<ContributionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToContributionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Loan configurations
    @GetMapping("/loans")
    public ResponseMessage<LoanConfigResponseDTO> getLoan(HttpServletRequest request, @RequestParam Long cycleId) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this loan configuration belongs.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            LoanConfigs data = loanConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "Loan configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Loan configuration data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<LoanConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToLoanConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/loans")
    public ResponseMessage<?> saveLoan(HttpServletRequest request, @RequestBody LoanConfigRequestDTO loan) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this loan configuration can't be added.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(loan, "loan");
            validator.validate(loan,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            LoanConfigs loanConfig = Mapstruct.mapToLoanConfig(loan);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,loan.getCycleId());
            loanConfig.setCycle(cycle);
            loanConfig = loanConfigService.save(loanConfig);

            if (loanConfig == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<LoanConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToLoanConfigResponseDTO(loanConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/loans")
    public ResponseMessage<?> updateLoan(HttpServletRequest request, @RequestParam Long id, @RequestBody LoanConfigRequestDTO loan) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This loan configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(loan, "loan");
            validator.validate(loan,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            LoanConfigs loanConfig = Mapstruct.mapToLoanConfig(loan);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,loan.getCycleId());
            loanConfig.setCycle(cycle);
            loanConfig = loanConfigService.update(id,loanConfig);

            if (loanConfig == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<LoanConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToLoanConfigResponseDTO(loanConfig));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This loan configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            LoanConfigs data = loanConfigService.delete(cycle,id);

            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<LoanConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToLoanConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Sanction configuréations
    @GetMapping("/sanctions")
    public ResponseMessage<SanctionConfigResponseDTO> getSanction(HttpServletRequest request, @RequestParam Long cycleId) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this sanction configuration belongs.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SanctionConfigs data = sanctionConfigService.getEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "Sanction configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Sanction configuration data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SanctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/sanctions")
    public ResponseMessage<?> saveSanction(HttpServletRequest request, @RequestBody SanctionConfigRequestDTO sanction) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this sanction configuration can be added.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(sanction, "sanction");
            validator.validate(sanction,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SanctionConfigs sanctionConfig = Mapstruct.mapToSanctionConfig(sanction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,sanction.getCycleId());
            sanctionConfig.setCycle(cycle);
            sanctionConfig = sanctionConfigService.save(sanctionConfig);

            if (sanctionConfig == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<SanctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigResponseDTO(sanctionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/sanctions")
    public ResponseMessage<?> updateSanction(HttpServletRequest request, @RequestParam Long id, @RequestBody SanctionConfigRequestDTO sanction) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This sanction configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(sanction, "sanction");
            validator.validate(sanction,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SanctionConfigs sanctionConfig = Mapstruct.mapToSanctionConfig(sanction);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,sanction.getCycleId());
            sanctionConfig.setCycle(cycle);
            sanctionConfig = sanctionConfigService.update(id,sanctionConfig);

            if (sanctionConfig == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SanctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigResponseDTO(sanctionConfig));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This sanction configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SanctionConfigs data = sanctionConfigService.delete(cycle,id);

            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SanctionConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSanctionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Subscription configurations
    @GetMapping("/subscriptions")
    public ResponseMessage<SubscriptionConfigReposneDTO> getSubscription(HttpServletRequest request, @RequestParam Long cycleId) throws AppException{
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this subscription configuration belongs.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SubscriptionConfigs data = subscriptionConfigService.getSubscriptionConfigEnabled(cycle);

            String message;
            int status;
            if (data == null) {
                message = "Subscription configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "Subscription configuration data";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionConfigReposneDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/subscriptions")
    public ResponseMessage<?> saveSubscription(HttpServletRequest request, @RequestBody SubscriptionConfigRequestDTO subscription) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new  AppException("We can't find a tontine where this subscription configuration can be added.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong =BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(subscription, "subscription");
            validator.validate(subscription,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionConfigs subscriptionConfig = Mapstruct.mapToSubscriptionConfig(subscription);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,subscription.getCycleId());
            subscriptionConfig.setCycle(cycle);
            subscriptionConfig = subscriptionConfigService.saveSubscriptionConfig(subscriptionConfig);

            if (subscriptionConfig == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<SubscriptionConfigReposneDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigResponseDTO(subscriptionConfig));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/subscriptions")
    public ResponseMessage<?> updateSubscription(HttpServletRequest request, @RequestParam Long id, @RequestBody SubscriptionConfigRequestDTO subscription) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This subscription configuration can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(subscription, "subscription");
            validator.validate(subscription,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionConfigs subscriptionConfig = Mapstruct.mapToSubscriptionConfig(subscription);
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine,subscription.getCycleId());
            subscriptionConfig.setCycle(cycle);
            subscriptionConfig = subscriptionConfigService.updateSubscriptionConfig(id,subscriptionConfig);

            if (subscriptionConfig == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionConfigReposneDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigResponseDTO(subscriptionConfig));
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
            if(request.getAttribute("belong")==null || tontineId ==  null || tontineId.isEmpty())
                throw new AppException("This subscription configuration can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Cycles cycle = tontineService.getCycleById(tontine, cycleId);
            SubscriptionConfigs data = subscriptionConfigService.deleteSubscriptionConfig(cycle,id);

            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionConfigReposneDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionConfigResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // SubscriptionCriteria configurations
    @GetMapping("/subscription-criterias")
    public ResponseMessage<SubscriptionCriteriaConfigResponseDTO> getSubscriptionCriteria(HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            if(request.getAttribute("belong")==null || tontineId ==  null || tontineId.isEmpty())
                throw new AppException("We can't find a subscription configuration where this subscription criteria belongs.", HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            List<SubscriptionCriteriaConfigs> datas = subscriptionConfigService.getSubscriptionCriteriaEnabled();
            if (datas.isEmpty()) {
                message = "Subscription criteria configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "List of subscription criterias";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionCriteriaConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setMessage(message);
            responseMessage.getData().addAll(Mapstruct.mapToSubscriptionCriteriaResponseDTOList(datas));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/subscription-criterias")
    public ResponseMessage<?> saveSubscriptionCriteria(HttpServletRequest request, @RequestBody SubscriptionCriteriaConfigRequestDTO subscriptionCriteria) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this subscription criteria can ba added.",HttpStatus.BAD_REQUEST.value());

            Errors errors = new BeanPropertyBindingResult(subscriptionCriteria, "subscriptionCriteria");
            validator.validate(subscriptionCriteria,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionCriteriaConfigs subscription = Mapstruct.mapToSubscriptionCriteria(subscriptionCriteria);
            SubscriptionConfigs subscriptionConfig = subscriptionConfigService.getSubscriptionConfigById(subscriptionCriteria.getSubscriptionConfigId());
            subscription.setSubscriptionConfig(subscriptionConfig);
            subscription = subscriptionConfigService.saveSubscriptionCriteria(subscription);

            if (subscription == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<SubscriptionCriteriaConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaResponseDTO(subscription));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/subscription-criterias")
    public ResponseMessage<?> updateSubscriptionCriteria(HttpServletRequest request, @RequestParam Long id, @RequestBody SubscriptionCriteriaConfigRequestDTO subscriptionCriteria) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This subscription criteria can't be updated because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            Errors errors = new BeanPropertyBindingResult(subscriptionCriteria, "subscriptionCriteria");
            validator.validate(subscriptionCriteria,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionCriteriaConfigs subscription = Mapstruct.mapToSubscriptionCriteria(subscriptionCriteria);
            SubscriptionConfigs  subscriptionConfig = subscriptionConfigService.getSubscriptionConfigById(subscriptionCriteria.getSubscriptionConfigId());
            subscription.setSubscriptionConfig(subscriptionConfig);
            subscription = subscriptionConfigService.updateSubscriptionCriteria(id,subscription);

            if (subscription == null) {
                message = "The update failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The update is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionCriteriaConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaResponseDTO(subscription));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This subscription criteria can't be deleted because the specified tontine is not found.",HttpStatus.BAD_REQUEST.value());

            SubscriptionCriteriaConfigs data = subscriptionConfigService.deleteSubscriptionCriteria(id);

            String message;
            int status;
            if (data == null) {
                message = "The deletion failed.";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionCriteriaConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionCriteriaResponseDTO(data));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // Form configurations
    @GetMapping("/subscription-form-configs")
    public ResponseMessage<SubscriptionFormConfigResponseDTO> getSubscriptionForm(HttpServletRequest request) throws  AppException{
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this subscription form belongs.",HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            List<SubscriptionFormConfigs> data = subscriptionConfigService.getSubscriptionFormCriteriaEnabled();
            if (data.isEmpty()) {
                message = "Subscription form configuration not found";
                status = HttpStatus.NOT_FOUND.value();
            }else{
                message = "List of subscription forms configuration";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionFormConfigResponseDTO> responseMessage = new ResponseMessage<>();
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
    public ResponseMessage<?> saveSubscriptionForm(HttpServletRequest request, @RequestBody SubscriptionFormConfigRequestDTO form) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            if (tontineId == null || tontineId.isEmpty() || identification == null || identification.isEmpty() || belong == null ){
                throw new  AppException("We can't find a tontine where this subscription form can be added.",HttpStatus.BAD_REQUEST.value());
            }
            Errors errors = new BeanPropertyBindingResult(form, "form");
            validator.validate(form,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionFormConfigs subscriptionFormConfigs = Mapstruct.mapToSubscriptionFormCriteria(form);
            System.out.println("subscription form "+subscriptionFormConfigs.getField());
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            System.out.println("Tontine "+tontine.getTitle());
            Cycles activeCycle = tontineService.getActiveCycle(tontine);
            System.out.println("Cycle "+activeCycle.getCycleId());
            if (activeCycle==null)
                throw new AppException("",HttpStatus.INTERNAL_SERVER_ERROR.value());

            SubscriptionConfigs subscriptionConfigEnabled = subscriptionConfigService.getSubscriptionConfigEnabled(activeCycle);
            System.out.println("subscription config "+subscriptionConfigEnabled.getSubscriptionConfigId());
            SubscriptionCriteriaConfigs subscriptionCriteria = subscriptionConfigService.getSubscriptionCriteriaByIdAndSubscription(form.getSubscriptionCriteriaId(),subscriptionConfigEnabled);
            subscriptionFormConfigs.setSubscriptionCriteria(subscriptionCriteria);
            System.out.println("Form "+subscriptionFormConfigs.toString());
            subscriptionFormConfigs = subscriptionConfigService.saveSubscriptionFormCriteria(subscriptionFormConfigs);

            if (subscriptionFormConfigs == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<SubscriptionFormConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaResponseDTO(subscriptionFormConfigs));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/subscription-form-configs")
    public ResponseMessage<?> updateSubscriptionForm(HttpServletRequest request, @RequestParam Long id, @RequestBody SubscriptionFormConfigRequestDTO form) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This subscription form can't be updated because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());

            Errors errors = new BeanPropertyBindingResult(form, "form");
            validator.validate(form,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            SubscriptionFormConfigs subscriptionFormConfigs = Mapstruct.mapToSubscriptionFormCriteria(form);
            SubscriptionCriteriaConfigs subscriptionCriteria = subscriptionConfigService.getSubscriptionCriteriaById(form.getSubscriptionCriteriaId());
            subscriptionFormConfigs.setSubscriptionCriteria(subscriptionCriteria);
            subscriptionFormConfigs = subscriptionConfigService.updateSubscriptionFormCriteria(id, subscriptionFormConfigs);

            if (subscriptionFormConfigs == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionFormConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaResponseDTO(subscriptionFormConfigs));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This subscription form can't be deleted because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            SubscriptionFormConfigs subscriptionFormConfig = subscriptionConfigService.deleteSubscriptionFormCriteria(id);
            if (subscriptionFormConfig == null) {
                message = "The deletion failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "The deletion is successful.";
                status = HttpStatus.OK.value();
            }

            ResponseMessage<SubscriptionFormConfigResponseDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToSubscriptionFormCriteriaResponseDTO(subscriptionFormConfig));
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this financial account configuration belongs.", HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            String message;
            int status;
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<FinancialAccountConfigResponseDTO> responseMessage = new ResponseMessage<>();
            switch (financialAccountType) {
                case BANK :
                    List<FinancialAccountConfigBankAccounts> bankDatas = financialAccountConfigService.getAllFinancialBankAccountEnabled(tontine);
                    if (bankDatas.isEmpty()) {
                        message = "Financial bank account configuration not found";
                        status = HttpStatus.NOT_FOUND.value();
                    }else{
                        message = "List of financial bank accounts";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().addAll(Mapstruct.mapToFinancialBankAccountConfigResponseDTOList(bankDatas));
                    break;
                case MOBILE:
                    List<FinancialAccountConfigMobileAccounts> mobileDatas = financialAccountConfigService.getAllFinancialMobileAccountEnabled(tontine);
                    if (mobileDatas.isEmpty()) {
                        message = "Financial mobile account configuration not found";
                        status = HttpStatus.NOT_FOUND.value();
                    }else{
                        message = "List of financial mobile accounts";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().addAll(Mapstruct.mapToFinancialMobileAccountConfigResponseDTOList(mobileDatas));
                    break;
            }

            return responseMessage;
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this financial account configuration belongs.", HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<FinancialAccountConfigResponseDTO> responseMessage = new ResponseMessage<>();
            switch (financialAccountType) {
                case BANK :
                    FinancialAccountConfigBankAccounts bankData = financialAccountConfigService.getFinancialBankAccountByNumberAccount(tontine,numberAccount);
                    if (bankData == null) {
                        message = "Financial bank account configuration not found";
                        status = HttpStatus.NOT_FOUND.value();
                    }else{
                        message = "Financial bank account data";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigResponseDTO(bankData));
                    break;
                case MOBILE:
                    FinancialAccountConfigMobileAccounts mobileData = financialAccountConfigService.getFinancialMobileAccountByNumberAccount(tontine,numberAccount);
                    if (mobileData == null) {
                        message = "Financial mobile account configuration not found";
                        status = HttpStatus.NOT_FOUND.value();
                    }else{
                        message = "Mobile account data";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigResponseDTO(mobileData));
                    break;
            }

            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PostMapping("/financial-accounts")
    public ResponseMessage<?> saveFinancialAccount(@RequestBody FinancialAccountConfigRequestDTO financialAccount, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("We can't find a tontine where this financial account configuration can be added.", HttpStatus.BAD_REQUEST.value());

            BelongsTo belong = BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(financialAccount, "financialBankAccount");
            validator.validate(financialAccount,errors);

            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            String message;
            int status;
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            Operators operator = financialAccountConfigService.getOperatorById(financialAccount.getOperatorId());
            ResponseMessage<FinancialAccountConfigResponseDTO> responseMessage = new ResponseMessage<>();
            switch (financialAccount.getFinancialAccountType()) {
                case BANK :
                    FinancialAccountConfigBankAccounts financialBankAccountConfig = Mapstruct.mapToFinancialBankAccountConfig(financialAccount);
                    financialBankAccountConfig.setTontine(tontine);
                    financialBankAccountConfig.setOperator(operator);
                    financialBankAccountConfig = financialAccountConfigService.saveFinancialBankAccount(financialBankAccountConfig);

                    if (financialBankAccountConfig == null) {
                        message = "Registration failed.";
                        status = HttpStatus.BAD_REQUEST.value();
                    }else{
                        message = "Registration successfully completed.";
                        status = HttpStatus.CREATED.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setCode(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigResponseDTO(financialBankAccountConfig));
                    break;
                case MOBILE:
                    FinancialAccountConfigMobileAccounts financialMobileAccountConfig = Mapstruct.mapToFinancialMobileAccountConfig(financialAccount);
                    financialMobileAccountConfig.setTontine(tontine);
                    financialMobileAccountConfig.setOperator(operator);
                    financialMobileAccountConfig = financialAccountConfigService.saveFinancialMobileAccount(financialMobileAccountConfig);

                    if (financialMobileAccountConfig == null) {
                        message = "Registration failed.";
                        status = HttpStatus.BAD_REQUEST.value();
                    }else{
                        message = "Registration successfully completed.";
                        status = HttpStatus.CREATED.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setCode(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigResponseDTO(financialMobileAccountConfig));
                    break;
            }

            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @PutMapping("/financial-accounts")
    public ResponseMessage<?> updateFinancialAccount(@RequestParam String id, @RequestBody FinancialAccountConfigRequestDTO financialAccount, HttpServletRequest request) throws AppException {
        try {
            String tontineId = (String) request.getAttribute("tontineId");
            String identification = (String) request.getAttribute("identification");
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This financial account configuration can't be updated because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());

            BelongsTo belong= BelongsTo.valueOf((String) request.getAttribute("belong"));
            Errors errors = new BeanPropertyBindingResult(financialAccount, "financialBankAccount");
            validator.validate(financialAccount,errors);
            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<FinancialAccountConfigResponseDTO> responseMessage = new ResponseMessage<>();
            switch (financialAccount.getFinancialAccountType()) {
                case BANK :
                    FinancialAccountConfigBankAccounts financialBankAccountConfig = Mapstruct.mapToFinancialBankAccountConfig(financialAccount);
                    financialBankAccountConfig.setTontine(tontine);
                    financialBankAccountConfig = financialAccountConfigService.updateFinancialBankAccount(id,financialBankAccountConfig);

                    String message;
                    int status;
                    if (financialBankAccountConfig == null) {
                        message = "The update failed.";
                        status = HttpStatus.BAD_REQUEST.value();
                    }else{
                        message = "The update is successful.";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setCode(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigResponseDTO(financialBankAccountConfig));
                    break;
                case MOBILE:
                    FinancialAccountConfigMobileAccounts financialMobileAccountConfig = Mapstruct.mapToFinancialMobileAccountConfig(financialAccount);
                    financialMobileAccountConfig.setTontine(tontine);
                    financialMobileAccountConfig = financialAccountConfigService.updateFinancialMobileAccount(id,financialMobileAccountConfig);

                    responseMessage.setStatus(HttpStatus.OK.value());
                    responseMessage.setCode(HttpStatus.OK.value());
                    responseMessage.setMessage("The update is successful.");
                    responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigResponseDTO(financialMobileAccountConfig));
                    break;
            }

            return responseMessage;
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
            if(request.getAttribute("belong")==null || tontineId == null || tontineId.isEmpty())
                throw new AppException("This financial account configuration can't be deleted because the specified tontine is not found.", HttpStatus.BAD_REQUEST.value());

            String message;
            int status;
            BelongsTo  belong= BelongsTo.valueOf((String) request.getAttribute("belong"));
            Tontines tontine = tontineService.getById(tontineId, identification, belong);
            ResponseMessage<FinancialAccountConfigResponseDTO> responseMessage = new ResponseMessage<>();
            switch (financialAccountType) {
                case MOBILE :
                    FinancialAccountConfigMobileAccounts deleteMobile = financialAccountConfigService.deleteFinancialMobileAccount(tontine,id);
                    if (deleteMobile == null) {
                        message = "No element found";
                        status = HttpStatus.NOT_FOUND.value();
                    } else {
                        message = "The deletion is successful.";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setCode(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialMobileAccountConfigResponseDTO(deleteMobile));
                    break;
                case BANK:
                    FinancialAccountConfigBankAccounts deleteBank = financialAccountConfigService.deleteFinancialBankAccount(tontine,id);
                    if (deleteBank == null) {
                        message = "No element found";
                        status = HttpStatus.NOT_FOUND.value();
                    } else {
                        message = "The deletion is successful.";
                        status = HttpStatus.OK.value();
                    }

                    responseMessage.setStatus(status);
                    responseMessage.setCode(status);
                    responseMessage.setMessage(message);
                    responseMessage.getData().add(Mapstruct.mapToFinancialBankAccountConfigResponseDTO(deleteBank));
                    break;
            }

            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    //Operators configuration
    @GetMapping("/operators")
    public ResponseMessage<OperatorDTO> getAllOperators() throws AppException {
        try {
            String message;
            int status;
            List<Operators> data = financialAccountConfigService.getAllOperators();
            if (data == null) {
                message = "Operator not found";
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

    @GetMapping("/operator")
    public ResponseMessage<OperatorDTO> getOperatorById(@RequestParam Long operatorId) throws AppException {
        try {
            String message;
            int status;
            Operators data = financialAccountConfigService.getOperatorById(operatorId);
            if (data == null) {
                message = "Operator not found";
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

            if (errors.hasErrors())
                return Mapstruct.errorsHandle(errors);

            Operators operators = Mapstruct.mapToOperator(operator);
            operators = financialAccountConfigService.saveOperator(operators);

            String message;
            int status;
            if (operators == null) {
                message = "Registration failed.";
                status = HttpStatus.BAD_REQUEST.value();
            }else{
                message = "Registration successfully completed.";
                status = HttpStatus.CREATED.value();
            }

            ResponseMessage<OperatorDTO> responseMessage = new ResponseMessage<>();
            responseMessage.setStatus(status);
            responseMessage.setCode(status);
            responseMessage.setMessage(message);
            responseMessage.getData().add(Mapstruct.mapToOperatorDTO(operators));
            return responseMessage;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
}