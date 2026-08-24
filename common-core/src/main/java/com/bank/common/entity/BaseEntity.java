package com.bank.common.entity;

import com.bank.common.security.SecurityUtils;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
@ToString
@MappedSuperclass
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "CREATED_DATETIME", columnDefinition = "TIMESTAMP", updatable = false)
    public Instant createdDate;

    @Column(name = "UPDATED_DATETIME", columnDefinition = "TIMESTAMP")
    public Instant updatedDate;


    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        if (Objects.isNull(this.createdDate)) {
            this.createdDate = now;
        }
        if (Objects.isNull(this.updatedDate)) {
            this.updatedDate = now;
        }
        if (Objects.isNull(this.active)) {
            this.active = Boolean.TRUE;
        }
        String userName = currentUsername();
        this.createdBy = userName;
        this.updatedBy = userName;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedDate = Instant.now();
        this.updatedBy = currentUsername();
    }

    private String currentUsername() {
        return SecurityUtils.currentUsername().orElse(SecurityUtils.SYSTEM);
    }
}
