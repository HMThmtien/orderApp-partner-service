package com.orderapp.partnerservice.repository.partnerdb;

import com.orderapp.partnerservice.entity.partnerdb.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    @Query("SELECT t FROM Transaction t WHERE t.walletId = :walletId " +
            "AND (t.type = COALESCE(:type, t.type)) " +
            "AND (t.status = COALESCE(:status, t.status)) " +
            "AND (t.transactionDate >= COALESCE(:startDate, t.transactionDate)) " +
            "AND (t.transactionDate <= COALESCE(:endDate, t.transactionDate)) " +
            "AND t.deletedAt IS NULL " +
            "ORDER BY t.transactionDate DESC")
    Page<Transaction> findTransactions(
            @Param("walletId") String walletId,
            @Param("type") Transaction.TransactionType type,
            @Param("status") Transaction.TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}