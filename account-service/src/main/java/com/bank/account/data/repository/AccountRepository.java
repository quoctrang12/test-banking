package com.bank.account.data.repository;

import com.bank.account.data.entity.AccountEntity;
import com.bank.common.enumeration.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByIdAndActiveTrue(Long id);

    Optional<AccountEntity> findByAccountNumberAndActiveTrue(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    Page<AccountEntity> findByCustomerIdAndActiveTrue(Long customerId, Pageable pageable);

    List<AccountEntity> findByStatusAndActiveTrue(AccountStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id = :id AND a.active = TRUE")
    Optional<AccountEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT a.customerId FROM AccountEntity a WHERE a.id = :id AND a.active = TRUE")
    Optional<Long> findCustomerIdById(@Param("id") Long id);

    @Query("SELECT a.id FROM AccountEntity a WHERE a.accountNumber = :accountNumber AND a.active = TRUE")
    Optional<Long> findIdByAccountNumber(@Param("accountNumber") String accountNumber);
}
