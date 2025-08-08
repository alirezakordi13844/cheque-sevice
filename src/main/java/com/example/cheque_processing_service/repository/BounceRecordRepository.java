package com.example.cheque_processing_service.repository;

import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.BounceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;

public interface BounceRecordRepository extends JpaRepository<BounceRecord, Long> {

    @Query("SELECT COUNT(b) FROM BounceRecord b WHERE b.cheque.drawer = :account AND b.bounceDate >= :fromDate")
    long countBouncesInLastYear(Account account, LocalDate fromDate);
}
