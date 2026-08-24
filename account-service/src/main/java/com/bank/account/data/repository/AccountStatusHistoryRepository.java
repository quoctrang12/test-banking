package com.bank.account.data.repository;

import com.bank.account.data.entity.AccountStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountStatusHistoryRepository extends JpaRepository<AccountStatusHistoryEntity, Long> {

    List<AccountStatusHistoryEntity> findByAccountIdAndActiveTrueOrderByChangedAtDesc(Long accountId);
}
