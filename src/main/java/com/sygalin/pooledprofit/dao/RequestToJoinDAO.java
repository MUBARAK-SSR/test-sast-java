package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.dto.RequestToJoinResponseDTO;
import com.sygalin.pooledprofit.entities.Participants;
import com.sygalin.pooledprofit.entities.RequestToJoins;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RequestToJoinDAO extends JpaRepository<RequestToJoins,Long> {
    int countByTontineAndParticipantAndValidatedAndClosed(Tontines tontine, Participants participant,Boolean isValidated,boolean isClosed);
    RequestToJoins findByTontineAndParticipant(Tontines tontine,Participants participant);
    Optional<RequestToJoins> findByRequestJoinIdAndParticipant(Long id, Participants participant);
    @Query(value = "SELECT r.request_join_id,t.tontine_id,t.title,s.subscriber_niu,s.object_id,p.complet_name FROM request_to_joins  r JOIN tontines t ON t.tontine_id=r.tontine_id LEFT JOIN subscribers s ON s.subscriber_niu=r.subscriber_niu LEFT JOIN user_participants p ON p.object_id=s.user_participant  WHERE :x = ANY(r.next_users) AND r.is_closed=false",nativeQuery = true)
    List<Object[]> selectRequestAdressedToMeById(@Param("x") String nextUser);
}
