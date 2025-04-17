package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.ActionRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "transaction_request_to_joins")
public class TransactionRequestToJoin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;
    @Column(name = "identification")
    private String identification;
    @Column(name = "action_request")
    @Enumerated(EnumType.STRING)
    private ActionRequest action;
    @ManyToOne
    @JoinColumn(name = "request_id")
    private RequestToJoins request;
}
