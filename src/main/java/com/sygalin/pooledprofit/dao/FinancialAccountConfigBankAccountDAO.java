package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.FinancialAccountConfigBankAccounts;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinancialAccountConfigBankAccountDAO extends JpaRepository<FinancialAccountConfigBankAccounts,Long> {
    FinancialAccountConfigBankAccounts findByTontineAndBankNumberAndActiveTrue(Tontines tontine, String bankNumber);
    FinancialAccountConfigBankAccounts findByTontineAndFinancialAccountConfigBankAccountId(Tontines tontine, String id);
    List<FinancialAccountConfigBankAccounts> findByTontineAndActiveTrue(Tontines tontine);
    List<FinancialAccountConfigBankAccounts> findByTontineAndActiveFalse(Tontines tontine);
    boolean existsByBankNumber(String bankNumber);}
