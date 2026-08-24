package com.bank.account.data.repository;

import com.bank.account.data.entity.TransactionEntity;
import com.bank.account.data.projection.TransactionProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query(value =
            "SELECT t.id AS id, t.account_id AS accountId, " +
            "       t.counterparty_account_id AS counterpartyAccountId, " +
            "       t.type AS type, t.direction AS direction, " +
            "       t.amount AS amount, t.fee AS fee, t.balance_after AS balanceAfter, " +
            "       t.location AS location, t.transaction_time AS transactionTime, " +
            "       t.description AS description " +
            "FROM transaction t " +
            "JOIN account a ON a.id = t.account_id " +
            "WHERE t.active IS TRUE " +
            "AND (CAST(:accountId AS BIGINT) IS NULL OR t.account_id = CAST(:accountId AS BIGINT)) " +
            "AND (CAST(:type AS TEXT) IS NULL OR t.type = CAST(:type AS TEXT)) " +
            "AND (CAST(:fromDate AS TIMESTAMP) IS NULL OR t.transaction_time >= CAST(:fromDate AS TIMESTAMP)) " +
            "AND (CAST(:toDate AS TIMESTAMP) IS NULL OR t.transaction_time <= CAST(:toDate AS TIMESTAMP)) " +
            "AND (CAST(:minAmount AS NUMERIC) IS NULL OR t.amount >= CAST(:minAmount AS NUMERIC)) " +
            "AND (CAST(:maxAmount AS NUMERIC) IS NULL OR t.amount <= CAST(:maxAmount AS NUMERIC)) " +
            "AND (CAST(:unrestricted AS BOOLEAN) IS TRUE " +
            "     OR (a.active IS TRUE AND a.owner_user_id = CAST(:currentUserId AS BIGINT))) ",
            countQuery =
            "SELECT COUNT(*) " +
            "FROM transaction t " +
            "JOIN account a ON a.id = t.account_id " +
            "WHERE t.active IS TRUE " +
            "AND (CAST(:accountId AS BIGINT) IS NULL OR t.account_id = CAST(:accountId AS BIGINT)) " +
            "AND (CAST(:type AS TEXT) IS NULL OR t.type = CAST(:type AS TEXT)) " +
            "AND (CAST(:fromDate AS TIMESTAMP) IS NULL OR t.transaction_time >= CAST(:fromDate AS TIMESTAMP)) " +
            "AND (CAST(:toDate AS TIMESTAMP) IS NULL OR t.transaction_time <= CAST(:toDate AS TIMESTAMP)) " +
            "AND (CAST(:minAmount AS NUMERIC) IS NULL OR t.amount >= CAST(:minAmount AS NUMERIC)) " +
            "AND (CAST(:maxAmount AS NUMERIC) IS NULL OR t.amount <= CAST(:maxAmount AS NUMERIC)) " +
            "AND (CAST(:unrestricted AS BOOLEAN) IS TRUE " +
            "     OR (a.active IS TRUE AND a.owner_user_id = CAST(:currentUserId AS BIGINT))) ",
            nativeQuery = true)
    Page<TransactionProjection> getPaging(Pageable pageable,
                                          @Param("accountId") Long accountId,
                                          @Param("type") String type,
                                          @Param("fromDate") Instant fromDate,
                                          @Param("toDate") Instant toDate,
                                          @Param("minAmount") BigDecimal minAmount,
                                          @Param("maxAmount") BigDecimal maxAmount,
                                          @Param("unrestricted") Boolean unrestricted,
                                          @Param("currentUserId") Long currentUserId);
}
