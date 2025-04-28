package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigBankAccountDAO;
import com.sygalin.pooledprofit.dao.FinancialAccountConfigMobileAccountDAO;
import com.sygalin.pooledprofit.dao.OperatorDAO;
import com.sygalin.pooledprofit.entities.*;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional(readOnly = true)
    public List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountsDisabled(Tontines tontine) {
        return financialAccountConfigBankAccountDao.findByTontineAndActiveFalse(tontine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountEnabled(Tontines tontine) {
        return financialAccountConfigBankAccountDao.findByTontineAndActiveTrue(tontine);
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialAccountConfigBankAccounts getFinancialBankAccountById(Tontines tontine, String id) {
        return financialAccountConfigBankAccountDao.findByTontineAndFinancialAccountConfigBankAccountId(tontine, id);
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialAccountConfigBankAccounts getFinancialBankAccountByNumberAccount(Tontines tontine, String nuberAccount) {
        return financialAccountConfigBankAccountDao.findByTontineAndBankNumberAndActiveTrue(tontine, nuberAccount);
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional(readOnly = true)
    public List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountsDisabled(Tontines tontine) {
        return financialAccountConfigMobileAccountDao.findByTontineAndActiveFalse(tontine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountEnabled(Tontines tontine) {
        return financialAccountConfigMobileAccountDao.findByTontineAndActiveTrue(tontine);
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialAccountConfigMobileAccounts getFinancialMobileAccountById(Tontines tontine, String id) {
        return financialAccountConfigMobileAccountDao.findByTontineAndFinancialAccountConfigMobileAccountId(tontine, id);
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialAccountConfigMobileAccounts getFinancialMobileAccountByNumberAccount(Tontines tontine, String numberAccount) {
        return financialAccountConfigMobileAccountDao.findByTontineAndMobileNumberAndActiveTrue(tontine, numberAccount);
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional(readOnly = true)
    public List<Operators> getAllOperators() {
        return operatorDAO.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Operators getOperatorById(Long id) {
        return operatorDAO.findById(id).orElseThrow();
    }

    @Override
    @Transactional
    public Operators saveOperator(Operators operator) throws AppException {
        operator.setCreateAt(LocalDateTime.now());
        return operatorDAO.save(operator);
    }
    @Transactional(readOnly = true)
    protected FinancialAccountConfigMobileAccounts existingMobileAccountConfig(Tontines tontine, String id){
        return financialAccountConfigMobileAccountDao.findByTontineAndFinancialAccountConfigMobileAccountId(tontine,id);
    }
    @Transactional(readOnly = true)
    protected FinancialAccountConfigBankAccounts existingBankAccountConfig(Tontines tontine, String id){
        return financialAccountConfigBankAccountDao.findByTontineAndFinancialAccountConfigBankAccountId(tontine,id);
    }
}
