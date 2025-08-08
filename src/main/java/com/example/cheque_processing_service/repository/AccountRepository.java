package com.example.cheque_processing_service.repository;

import com.example.cheque_processing_service.model.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
