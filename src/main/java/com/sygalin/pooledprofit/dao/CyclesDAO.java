package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.TontineState;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CyclesDAO extends JpaRepository<Cycles,Long> {
    Cycles findByTontineAndCycleId(Tontines tontine,Long id);
    Cycles findByTontineAndState(Tontines tontine, TontineState state);
}
