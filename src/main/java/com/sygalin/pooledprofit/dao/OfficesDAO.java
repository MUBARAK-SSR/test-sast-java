package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Offices;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfficesDAO extends JpaRepository<Offices,Long> {
    List<Offices> findByTontineAndComeFromSystemAndOfficeIdIn(Tontines tontine,boolean isFromSystem,List<Long> idList);
    List<Offices> findByTontineAndActiveAndComeFromSystem(Tontines tontine,boolean isActive,boolean fromSystem);
    Optional<Offices> findByOfficeIdAndTontineAndActiveAndComeFromSystem(Long id, Tontines tontine, boolean isActive,boolean fromSystem);
}
