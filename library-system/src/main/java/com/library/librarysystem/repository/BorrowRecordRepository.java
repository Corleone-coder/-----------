package com.library.librarysystem.repository;

import com.library.librarysystem.entity.BorrowRecord;
import com.library.librarysystem.enums.BorrowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    long countByReaderIdAndReturnedAtIsNull(Long readerId);

    Optional<BorrowRecord> findByCopyIdAndReturnedAtIsNull(Long copyId);

    Page<BorrowRecord> findByReaderIdOrderByBorrowedAtDesc(Long readerId, Pageable pageable);

    Page<BorrowRecord> findAllByOrderByBorrowedAtDesc(Pageable pageable);

    @Query("select br from BorrowRecord br where br.returnedAt is null and br.dueAt < :now order by br.dueAt asc")
    List<BorrowRecord> findOverdue(@Param("now") LocalDateTime now);

    @Query("select count(br) from BorrowRecord br where br.borrowedAt between :from and :to")
    long countBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("""
            select b.title, count(br.id)
            from BorrowRecord br join br.copy c join c.book b
            group by b.id, b.title
            order by count(br.id) desc
            """)
    List<Object[]> topBorrowedBooks();

    @Query("select count(br) from BorrowRecord br where br.status = com.library.librarysystem.enums.BorrowStatus.BORROWING")
    long countActive();
}
