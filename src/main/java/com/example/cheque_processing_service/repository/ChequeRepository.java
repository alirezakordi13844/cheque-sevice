package com.example.cheque_processing_service.repository;

import com.example.cheque_processing_service.model.entity.Cheque;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChequeRepository extends JpaRepository<Cheque, Long> {
}
