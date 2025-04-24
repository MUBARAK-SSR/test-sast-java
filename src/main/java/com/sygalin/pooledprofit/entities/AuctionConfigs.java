package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sygalin.pooledprofit.configurations.AuctionConfigType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "auction_configs", schema = "PUBLIC")
public class AuctionConfigs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auction_config_id")
    private Long auctionConfigId;
    @Column(name = "initial_price")
    private BigDecimal initialPrice;
    @Column(name = "endoser_required")
    private boolean endoserRequired;
    @Column(name = "can_president_endose")
    private boolean canPresidentEndose;
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private AuctionConfigType auctionConfigType;
    @Column(name = "active")
    private boolean active = true;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    @JsonIgnore
    private Cycles cycle;
}
