package com.library.librarysystem.repository;

import com.library.librarysystem.entity.RenewalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RenewalRecordRepository extends JpaRepository<RenewalRecord, Long> {

    long countByBorrowRecordId(Long borrowRecordId);

    List<RenewalRecord> findByBorrowRecordIdOrderByRenewedAtAsc(Long borrowRecordId);
}
