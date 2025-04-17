package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.entities.FinancialAccountConfigBankAccounts;
import com.sygalin.pooledprofit.entities.FinancialAccountConfigMobileAccounts;
import com.sygalin.pooledprofit.entities.Operators;
import com.sygalin.pooledprofit.entities.Tontines;

import java.util.List;

public interface FinancialAccountConfigService {
    //FinancialBankAccount
    List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountsDisabled(Tontines tontine);
    List<FinancialAccountConfigBankAccounts> getAllFinancialBankAccountEnabled(Tontines tontine);
    FinancialAccountConfigBankAccounts getFinancialBankAccountById(Tontines tontine, String id);
    FinancialAccountConfigBankAccounts getFinancialBankAccountByNumberAccount(Tontines tontine, String numberAccount);
    FinancialAccountConfigBankAccounts saveFinancialBankAccount(FinancialAccountConfigBankAccounts financialAccountConfigBankAccounts) throws AppException;
    FinancialAccountConfigBankAccounts updateFinancialBankAccount(String id, FinancialAccountConfigBankAccounts financialAccountConfigBankAccounts) throws AppException;
    FinancialAccountConfigBankAccounts deleteFinancialBankAccount(Tontines tontine, String id) throws AppException;

    //FinancialMobileAccount
    List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountsDisabled(Tontines tontine);
    List<FinancialAccountConfigMobileAccounts> getAllFinancialMobileAccountEnabled(Tontines tontine);
    FinancialAccountConfigMobileAccounts getFinancialMobileAccountById(Tontines tontine, String id);
    FinancialAccountConfigMobileAccounts getFinancialMobileAccountByNumberAccount(Tontines tontine, String numberAccount);
    FinancialAccountConfigMobileAccounts saveFinancialMobileAccount(FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccounts) throws AppException;
    FinancialAccountConfigMobileAccounts updateFinancialMobileAccount(String id, FinancialAccountConfigMobileAccounts financialAccountConfigMobileAccounts) throws AppException;
    FinancialAccountConfigMobileAccounts deleteFinancialMobileAccount(Tontines tontine, String id) throws AppException;

    //Operation
    List<Operators> getAllOperators();
    Operators getOperatorById(Long id);
    Operators saveOperator(Operators operator) throws AppException;
}
