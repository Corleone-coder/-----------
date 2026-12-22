package com.library.librarysystem.repository;

import com.library.librarysystem.entity.Reservation;
import com.library.librarysystem.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByReaderIdOrderByReservedAtDesc(Long readerId, Pageable pageable);

    @Query("select r from Reservation r where r.book.id = :bookId and r.status in :statuses order by r.reservedAt asc")
    List<Reservation> findQueue(@Param("bookId") Long bookId,
                                @Param("statuses") List<ReservationStatus> statuses);

    long countByReaderIdAndBookIdAndStatus(Long readerId, Long bookId, ReservationStatus status);

    @Query("select r from Reservation r where r.status = com.library.librarysystem.enums.ReservationStatus.READY and r.expiresAt < :now")
    List<Reservation> findExpiredReady(@Param("now") LocalDateTime now);

    @Query("select r from Reservation r order by r.reservedAt desc")
    Page<Reservation> findAllPaged(Pageable pageable);
}
