package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sygalin.pooledprofit.configurations.SubscriberStateType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "subscribers",schema = "PUBLIC")
public class Subscribers {
    @Id
    @Column(name = "subscriber_niu")
    private String subscriberNiu;
    @Column(name = "date_became")
    private LocalDateTime date;
    @Column(name = "state")
    @Enumerated(EnumType.ORDINAL)
    private SubscriberStateType state;
    @Column(name = "object_id")
    private String objectId;
    @Column(name = "member_niu")
    private String memberNiu;
    @ManyToOne
    @JoinColumn(name = "user_participant")
    private Participants user;
    @OneToOne
    @JoinColumn(name = "request_to_join_id")
    @JsonIgnore
    private RequestToJoins request;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    @JsonIgnore
    private Tontines tontine;
}
