package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.RequestJoinType;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.util.List;
@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "request_to_joins",schema = "PUBLIC")
public class RequestToJoins {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_join_id")
    private Long requestJoinId;
    @Column(name = "desired_number_units")
    private float desiredNumberUnits;
    @Type(ListArrayType.class)
    @Column(name = "next_users",columnDefinition = "text[]")
    private List<String> nextUsers;
    @Column(name = "is_validated")
    private boolean validated;
    @Column(name = "is_closed")
    private boolean closed;
    @Column(name = "request_join_type")
    @Enumerated(EnumType.STRING)
    private RequestJoinType type;
    @ManyToOne
    @JoinColumn(name = "object_id")
    private Participants participant;
    @Column(name = "member_niu")
    private String memberNiu;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    private Tontines tontine;
    @ManyToOne
    @JoinColumn(name = "subscriber_niu")
    private Subscribers fromSubscriber;
    @Column(name = "from_office_association_member")
    private String fromOfficeMember;
}
