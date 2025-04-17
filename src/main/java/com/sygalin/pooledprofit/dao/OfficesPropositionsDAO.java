package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.OfficePropositions;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OfficesPropositionsDAO extends JpaRepository<OfficePropositions,Long> {
    OfficePropositions findByTontineAndActive(Tontines tontine,boolean isActive);
    Optional<OfficePropositions> findByTontineAndPropositionIdAndActive(Tontines tontine, Long id, boolean isActive);
}
