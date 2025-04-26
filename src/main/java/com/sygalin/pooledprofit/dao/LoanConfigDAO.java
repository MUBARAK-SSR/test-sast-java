package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.LoanConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanConfigDAO extends JpaRepository<LoanConfigs, Long> {
    List<LoanConfigs> findByCycleAndActiveFalse(Cycles cycle);
    List<LoanConfigs> findByCycleAndActiveTrue(Cycles cycle);
    LoanConfigs findByCycleAndLoanConfigId(Cycles cycle, Long id);
}
