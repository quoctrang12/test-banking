package com.bank.customer.data.entity;

import com.bank.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "customer_type")
public class CustomerTypeEntity extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "max_transaction_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal maxTransactionLimit;
}
