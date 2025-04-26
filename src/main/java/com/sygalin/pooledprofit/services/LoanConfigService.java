package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.LoanConfigs;

import java.util.List;

public interface LoanConfigService {
    List<LoanConfigs> getAllDisabled(Cycles cycle);
    List<LoanConfigs> getEnabled(Cycles cycle);
    LoanConfigs save(LoanConfigs loanConfigs) throws AppException;
    LoanConfigs update(Long id, LoanConfigs loanConfigs) throws AppException;
    LoanConfigs delete(Cycles cycle, Long id) throws AppException;
}
