package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigBankAccountDAO;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigMobileAccountDAO;
import com.sygalin.pooledprofit.dao.OperatorDAO;
import com.sygalin.pooledprofit.entities.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional
public class FinancialAccountConfigServiceProvider implements FinancialAccountConfigService{
    private FinancialAccountConfigBankAccountDAO financialAccountConfigBankAccountDao;
    private FinancialAccountConfigMobileAccountDAO financialAccountConfigMobileAccountDao;
    private OperatorDAO operatorDAO;

    @Override
    public List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountsDisabled(Tontines tontine) {
        return financialAccountConfigBankAccountDao.findByTontineAndActiveFalse(tontine);
    }

    @Override
    public List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountEnabled(Tontines tontine) {
        return financialAccountConfigBankAccountDao.findByTontineAndActiveTrue(tontine);
    }

    @Override
    public FinancialAccountConfigBankAccounts getFinancialBankAccountById(Tontines tontine, String id) {
        return financialAccountConfigBankAccountDao.findByTontineAndFinancialAccountConfigBankAccountId(tontine, id);
    }

    @Override
    public FinancialAccountConfigBankAccounts getFinancialBankAccountByNumberAccount(Tontines tontine, String nuberAccount) {
        return financialAccountConfigBankAccountDao.findByTontineAndBankNumberAndActiveTrue(tontine, nuberAccount);
    }

    @Override
    public FinancialAccountConfigBankAccounts saveFinancialBankAccount(FinancialAccountConfigBankAccounts financialAccountConfigBankAccount) throws AppException {
        try {
            if (financialAccountConfigBankAccountDao.existsByBankNumber(financialAccountConfigBankAccount.getBankNumber())) {
                throw  new IllegalAccessException("Financial account bank exist.");
            }else{
                financialAccountConfigBankAccount.setFinancialAccountConfigBankAccountId(UUID.randomUUID().toString());
                financialAccountConfigBankAccount.setCreateAt(LocalDateTime.now());
                financialAccountConfigBankAccount.setActive(true);
                return financialAccountConfigBankAccountDao.save(financialAccountConfigBankAccount);
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public FinancialAccountConfigBankAccounts updateFinancialBankAccount(String id, FinancialAccountConfigBankAccounts financialAccountConfigBankAccount) throws AppException {
        try {
            FinancialAccountConfigBankAccounts existingConfig = existingBankAccountConfig(financialAccountConfigBankAccount.getTontine(),id);
            if (existingConfig!=null) {
                existingConfig.setOperator(financialAccountConfigBankAccount.getOperator());
                existingConfig.setBankNumber(financialAccountConfigBankAccount.getBankNumber());
                existingConfig.setUpdateAt(LocalDateTime.now());

                return financialAccountConfigBankAccountDao.save(existingConfig);
            } else {
                throw  new IllegalAccessException("Financial bank account configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public FinancialAccountConfigBankAccounts deleteFinancialBankAccount(Tontines tontine, String id) throws AppException {
        try {
            FinancialAccountConfigBankAccounts config = existingBankAccountConfig(tontine, id);
            if (config!= null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return financialAccountConfigBankAccountDao.save(config);
            } else {
                throw new IllegalAccessException("Financial bank account configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountsDisabled(Tontines tontine) {
        return financialAccountConfigMobileAccountDao.findByTontineAndActiveFalse(tontine);
    }

    @Override
    public List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountEnabled(Tontines tontine) {
        return financialAccountConfigMobileAccountDao.findByTontineAndActiveTrue(tontine);
    }

    @Override
    public FinancialAccountConfigMobileAccounts getFinancialMobileAccountById(Tontines tontine, String id) {
        return financialAccountConfigMobileAccountDao.findByTontineAndFinancialAccountConfigMobileAccountId(tontine, id);
    }

    @Override
    public FinancialAccountConfigMobileAccounts getFinancialMobileAccountByNumberAccount(Tontines tontine, String numberAccount) {
        return financialAccountConfigMobileAccountDao.findByTontineAndMobileNumberAndActiveTrue(tontine, numberAccount);
    }

    @Override
    public FinancialAccountConfigMobileAccounts saveFinancialMobileAccount(FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount) throws AppException {
        try {
            if (financialAccountConfigMobileAccountDao.existsByMobileNumber(financialAccountConfigMobileAccount.getMobileNumber())) {
                throw  new IllegalAccessException("Financial account mobile exist.");
            }else{
                financialAccountConfigMobileAccount.setFinancialAccountConfigMobileAccountId(UUID.randomUUID().toString());
                financialAccountConfigMobileAccount.setCreateAt(LocalDateTime.now());
                financialAccountConfigMobileAccount.setActive(true);
                return financialAccountConfigMobileAccountDao.save(financialAccountConfigMobileAccount);
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public FinancialAccountConfigMobileAccounts updateFinancialMobileAccount(String id, FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccount) throws AppException{
        try {
            FinancialAccountConfigMobileAccounts existingConfig = existingMobileAccountConfig(financialAccountConfigMobileAccount.getTontine(),id);
            if (existingConfig!=null) {
                existingConfig.setOperator(financialAccountConfigMobileAccount.getOperator());
                existingConfig.setMobileNumber(financialAccountConfigMobileAccount.getMobileNumber());
                existingConfig.setUpdateAt(LocalDateTime.now());

                return financialAccountConfigMobileAccountDao.save(existingConfig);
            } else {
                throw new IllegalAccessException("Financial mobile account configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public FinancialAccountConfigMobileAccounts deleteFinancialMobileAccount(Tontines tontine, String id) throws AppException{
        try{
            FinancialAccountConfigMobileAccounts config = existingMobileAccountConfig(tontine,id);

            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return financialAccountConfigMobileAccountDao.save(config);
            } else {
                throw new IllegalAccessException("Financial mobile account configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public List<Operators> getAllOperators() {
        return operatorDAO.findAll();
    }

    @Override
    public Operators getOperatorById(Long id) {
        return operatorDAO.findById(id).orElseThrow();
    }

    @Override
    public Operators saveOperator(Operators operator) throws AppException {
        operator.setCreateAt(LocalDateTime.now());
        return operatorDAO.save(operator);
    }

    protected FinancialAccountConfigMobileAccounts existingMobileAccountConfig(Tontines tontine, String id){
        return financialAccountConfigMobileAccountDao.findByTontineAndFinancialAccountConfigMobileAccountId(tontine,id);
    }
    protected FinancialAccountConfigBankAccounts existingBankAccountConfig(Tontines tontine, String id){
        return financialAccountConfigBankAccountDao.findByTontineAndFinancialAccountConfigBankAccountId(tontine,id);
    }
}
