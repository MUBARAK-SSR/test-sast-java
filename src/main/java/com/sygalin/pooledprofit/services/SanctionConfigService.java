package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SanctionConfigs;

import java.util.List;

public interface SanctionConfigService {
    List<SanctionConfigs> getAllDisabled(Cycles cycle);
    List<SanctionConfigs> getEnabled(Cycles cycle);
    SanctionConfigs save(SanctionConfigs sanctionConfigs) throws AppException;
    SanctionConfigs update(Long id, SanctionConfigs sanctionConfigs) throws AppException;
    SanctionConfigs delete(Cycles cycle, Long id) throws AppException;
}
