package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.FinancialAccountConfigMobileAccounts;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinancialAccountConfigMobileAccountDAO extends JpaRepository<FinancialAccountConfigMobileAccounts,Long> {
    FinancialAccountConfigMobileAccounts findByTontineAndMobileNumberAndActiveTrue(Tontines tontine, String mobileNumber);
    FinancialAccountConfigMobileAccounts findByTontineAndFinancialAccountConfigMobileAccountId(Tontines tontine, String id);
    List<FinancialAccountConfigMobileAccounts> findByTontineAndActiveTrue(Tontines tontine);
    List<FinancialAccountConfigMobileAccounts> findByTontineAndActiveFalse(Tontines tontine);
    boolean existsByMobileNumber(String mobileNumber);
}
