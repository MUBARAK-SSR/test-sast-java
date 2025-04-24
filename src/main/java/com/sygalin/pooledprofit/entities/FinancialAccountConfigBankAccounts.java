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
@Table(name = "financial_account_config_bank_accounts", schema = "PUBLIC")
public class FinancialAccountConfigBankAccounts {
    @Id
    @Column(name = "financial_account_config_bank_account_id")
    private String financialAccountConfigBankAccountId;
    @Column(name = "bank_number")
    private String bankNumber;
    @ManyToOne
    @JoinColumn(name = "operator_id")
    private Operators operator;
    @Column(name = "active")
    private boolean active;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    @JsonIgnore
    private Tontines tontine;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
}
