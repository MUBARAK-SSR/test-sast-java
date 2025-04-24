package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@Table(name = "financial_account_config_mobile_accounts")
public class FinancialAccountConfigMobileAccounts {
    @Id
    @Column(name = "financial_account_config_mobile_account_id")
    private String financialAccountConfigMobileAccountId;
    @Column(name = "mobile_number")
    private String mobileNumber;
    @ManyToOne
    @JoinColumn(name = "operator_id")
    private Operators operator;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    @JsonIgnore
    private Tontines tontine;
    @Column(name = "active")
    private boolean active;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
}
