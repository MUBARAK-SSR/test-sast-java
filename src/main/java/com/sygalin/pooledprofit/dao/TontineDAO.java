package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.BelongsTo;
import com.sygalin.pooledprofit.configurations.TontineState;
import com.sygalin.pooledprofit.dto.TontineDAOResponseDTO;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TontineDAO extends JpaRepository<Tontines,String> {
    Optional<Tontines> findByBelongsToAndIdentificationBelongAndTontineId(BelongsTo belongsTo,String identification,String tontineId);
    Optional<Tontines> findByIdentificationBelongAndTontineId(String identification,String tontineId);
    Tontines findByBelongsToAndIdentificationBelongAndTontineIdAndState(BelongsTo belongsTo, String identification, String tontineId, TontineState state);
    /*@Query("SELECT new com.sygalin.pooledprofit.dto.TontineDAOResponseDTO(t.tontineId,t.title,t.description,t.amount,t.minNumberOfUnits,t.maxNumberOfUnits,t.cycles ) FROM Tontines t LEFT JOIN t.cycles WHERE t.belongsTo=:x AND t.identificationBelong=:y")
    List<TontineDAOResponseDTO> selectAllTontine(@Param("x") BelongsTo belongsTo,@Param("y") String identification);*/
    @EntityGraph(attributePaths = {"cycles"})
    @Query("SELECT t FROM Tontines t WHERE t.belongsTo=:x AND t.identificationBelong=:y")
    List<Tontines> selectAllTontine(@Param("x") BelongsTo belongsTo,@Param("y") String identification);
    @Query("SELECT t, c FROM Tontines t LEFT JOIN Cycles c ON c.tontine.tontineId = t.tontineId WHERE t.belongsTo = :belongsTo AND t.identificationBelong = :identificationBelong")
    List<Object[]> selectAllTontineWithCycles(@Param("belongsTo") BelongsTo belongsTo,
                                              @Param("identificationBelong") String identificationBelong);
    @Query("SELECT t, c FROM Tontines t INNER JOIN Subscribers s ON s.tontine=t AND s.memberNiu= :memberNIU LEFT JOIN Cycles c ON c.tontine.tontineId = t.tontineId WHERE t.belongsTo = :belongsTo AND t.identificationBelong = :identificationBelong")
    List<Object[]> selectAllMyTontineWithCycles(@Param("belongsTo") BelongsTo belongsTo,
                                              @Param("identificationBelong") String identificationBelong,@Param("memberNIU") String memberNIU);
}
