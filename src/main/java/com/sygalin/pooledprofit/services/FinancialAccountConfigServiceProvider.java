package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigBankAccountDAO;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigMobileAccountDAO;
import com.sygalin.pooledprofit.dao.OperatorDAO;
import com.sygalin.pooledprofit.entities.*;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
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
    public FinancialAccountConfigBankAccounts saveFinancialBankAccount(FinancialAccountConfigBankAccounts financialAccountConfigBankAccounts) {
        financialAccountConfigBankAccounts.setFinancialAccountConfigBankAccountId(UUID.randomUUID().toString());
        financialAccountConfigBankAccounts.setCreateAt(LocalDateTime.now());
        return financialAccountConfigBankAccountDao.save(financialAccountConfigBankAccounts);
    }

    @Override
    public FinancialAccountConfigBankAccounts updateFinancialBankAccount(String id, FinancialAccountConfigBankAccounts financialAccountConfigBankAccounts) throws AppException {
        try {
            FinancialAccountConfigBankAccounts existingConfig = existingBankAccountConfig(financialAccountConfigBankAccounts.getTontine(),id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                financialAccountConfigBankAccountDao.save(existingConfig);
                return financialAccountConfigBankAccountDao.save(financialAccountConfigBankAccounts);
            } else {
                throw  new IllegalAccessException("The update is impossible");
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
                throw new IllegalAccessException("Configuration not found ");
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
    public FinancialAccountConfigMobileAccounts saveFinancialMobileAccount(FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccounts) {
        financialAccountConfigMobileAccounts.setFinancialAccountConfigMobileAccountId(UUID.randomUUID().toString());
        financialAccountConfigMobileAccounts.setCreateAt(LocalDateTime.now());
        return financialAccountConfigMobileAccountDao.save(financialAccountConfigMobileAccounts);
    }

    @Override
    public FinancialAccountConfigMobileAccounts updateFinancialMobileAccount(String id, FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccounts) throws AppException{
        try {
            FinancialAccountConfigMobileAccounts existingConfig = existingMobileAccountConfig(financialAccountConfigMobileAccounts.getTontine(),id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                financialAccountConfigMobileAccountDao.save(existingConfig);
                return financialAccountConfigMobileAccountDao.save(financialAccountConfigMobileAccounts);

            } else {
                throw new IllegalAccessException("The update is impossible");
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
                throw new IllegalAccessException("Configuration not found");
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
        return operatorDAO.save(operator);
    }

    protected FinancialAccountConfigMobileAccounts existingMobileAccountConfig(Tontines tontine, String id){
        return financialAccountConfigMobileAccountDao.findByTontineAndFinancialAccountConfigMobileAccountId(tontine,id);
    }
    protected FinancialAccountConfigBankAccounts existingBankAccountConfig(Tontines tontine, String id){
        return financialAccountConfigBankAccountDao.findByTontineAndFinancialAccountConfigBankAccountId(tontine,id);
    }
}
