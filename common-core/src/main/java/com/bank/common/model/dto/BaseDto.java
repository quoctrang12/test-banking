package com.bank.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import jakarta.persistence.MappedSuperclass;
import java.io.Serializable;
import java.time.Instant;


@Getter
@Setter
@ToString
@MappedSuperclass
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class BaseDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long version;

    private Boolean active;

    private String createdBy;
    private String updatedBy;

    private Instant createdDate;
    private Instant updatedDate;
}
