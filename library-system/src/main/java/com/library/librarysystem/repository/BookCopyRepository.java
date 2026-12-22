package com.library.librarysystem.repository;

import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.enums.CopyStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    Optional<BookCopy> findByCopyNo(String copyNo);

    boolean existsByCopyNo(String copyNo);

    List<BookCopy> findByBookIdOrderById(Long bookId);

    long countByBookIdAndStatus(Long bookId, CopyStatus status);

    long countByStatus(CopyStatus status);

    @Query("select c from BookCopy c where c.status = com.library.librarysystem.enums.CopyStatus.AVAILABLE and c.book.active = true")
    Page<BookCopy> findAvailable(Pageable pageable);

    @Query("select c from BookCopy c where c.book.id = :bookId and c.status = com.library.librarysystem.enums.CopyStatus.AVAILABLE")
    List<BookCopy> findAvailableByBookId(@Param("bookId") Long bookId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from BookCopy c where c.copyNo = :copyNo")
    Optional<BookCopy> findByCopyNoForUpdate(@Param("copyNo") String copyNo);
}
