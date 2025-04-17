package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import com.sygalin.pooledprofit.dto.SubscriberResponseDTO;
import com.sygalin.pooledprofit.entities.Participants;
import com.sygalin.pooledprofit.entities.Subscribers;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriberDAO extends JpaRepository<Subscribers,String> {
    @Query("SELECT new com.sygalin.pooledprofit.dto.SubscriberResponseDTO(s.subscriberNiu,s.objectId,s.memberNiu,s.user.completName,s.user.email,s.user.latitude,s.user.longitude,s.state,0) FROM Subscribers s WHERE s.tontine=:x")
    List<SubscriberResponseDTO> selectAll(@Param("x") Tontines tontine);
    @Query("SELECT new com.sygalin.pooledprofit.dto.SubscriberResponseDTO(s.subscriberNiu,s.objectId,s.memberNiu,s.user.completName,s.user.email,s.user.latitude,s.user.longitude,s.state,0) FROM Subscribers s WHERE s.tontine=:x AND s.subscriberNiu=:y")
    SubscriberResponseDTO selectById(@Param("x") Tontines tontine,@Param("y") String subscriberNiu);
    Subscribers findByUserAndTontine(Participants participant,Tontines tontine);
    Subscribers findBySubscriberNiuAndTontine(String subscriberNiu,Tontines tontine);
    List<Subscribers> findByTontineAndSubscriberNiuIn(Tontines tontine,List<String> idList);
   // int countByTontineAndStateNot(Tontines tontine, SubscriberStateType state); 
    @Query("SELECT COUNT(s) FROM Subscribers s WHERE s.tontine = :tontine AND s.state!=:state")
    int selectSizeByTontine(@Param("tontine") Tontines tontine,@Param("state") SubscriberStateType state);
}
