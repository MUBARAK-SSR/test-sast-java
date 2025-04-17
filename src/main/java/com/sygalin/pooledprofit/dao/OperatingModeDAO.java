package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.OperatingModes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperatingModeDAO extends JpaRepository<OperatingModes,Long> {
}
