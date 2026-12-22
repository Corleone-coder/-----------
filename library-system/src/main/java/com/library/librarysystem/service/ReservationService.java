package com.library.librarysystem.service;

import com.library.librarysystem.config.LibraryProperties;
import com.library.librarysystem.entity.Book;
import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.entity.Reader;
import com.library.librarysystem.entity.Reservation;
import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.enums.ReaderStatus;
import com.library.librarysystem.enums.ReservationStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.BookCopyRepository;
import com.library.librarysystem.repository.BookRepository;
import com.library.librarysystem.repository.BorrowRecordRepository;
import com.library.librarysystem.repository.ReaderRepository;
import com.library.librarysystem.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final BorrowRecordRepository borrowRepository;
    private final LibraryProperties props;

    public ReservationService(ReservationRepository reservationRepository,
                              ReaderRepository readerRepository,
                              BookRepository bookRepository,
                              BookCopyRepository copyRepository,
                              BorrowRecordRepository borrowRepository,
                              LibraryProperties props) {
        this.reservationRepository = reservationRepository;
        this.readerRepository = readerRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.borrowRepository = borrowRepository;
        this.props = props;
    }

    /** BR-06：无可用副本时允许预约；同一读者对同一书的有效预约唯一。 */
    @Transactional
    public Reservation reserve(Long readerId, Long bookId) {
        if (!props.getReservation().isEnabled()) {
            throw new BusinessException("系统未启用预约功能");
        }
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new BusinessException("读者档案不存在"));
        if (reader.getStatus() != ReaderStatus.ACTIVE) {
            throw new BusinessException("读者已停用，不能预约");
        }
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BusinessException("图书不存在"));
        if (!Boolean.TRUE.equals(book.getActive())) {
            throw new BusinessException("该书目已停用，不能预约");
        }
        if (copyRepository.countByBookIdAndStatus(bookId, CopyStatus.AVAILABLE) > 0) {
            throw new BusinessException("当前有可借副本，请直接借阅，无需预约");
        }
        long dup = reservationRepository.countByReaderIdAndBookIdAndStatus(readerId, bookId, ReservationStatus.PENDING)
                + reservationRepository.countByReaderIdAndBookIdAndStatus(readerId, bookId, ReservationStatus.READY);
        if (dup > 0) {
            throw new BusinessException("您对该书已有有效预约");
        }

        Reservation reservation = new Reservation();
        reservation.setReader(reader);
        reservation.setBook(book);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void cancel(Long reservationId, Long readerId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (!r.getReader().getId().equals(readerId)) {
            throw new BusinessException("只能取消本人的预约");
        }
        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.READY) {
            throw new BusinessException("该预约已完成或已失效，不能取消");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(r);
    }

    public Page<Reservation> myReservations(Long readerId, Pageable pageable) {
        return reservationRepository.findByReaderIdOrderByReservedAtDesc(readerId, pageable);
    }

    public Page<Reservation> allReservations(Pageable pageable) {
        return reservationRepository.findAllPaged(pageable);
    }

    /** 管理员确认取书：READY 预约转为 COMPLETED，并生成借阅记录。 */
    @Transactional
    public void completePickup(Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (r.getStatus() != ReservationStatus.READY) {
            throw new BusinessException("只有可取书状态的预约才能确认取书");
        }
        BookCopy picked = copyRepository.findByBookIdOrderById(r.getBook().getId()).stream()
                .filter(c -> c.getStatus() == CopyStatus.READY_PICKUP)
                .findFirst()
                .orElseThrow(() -> new BusinessException("没有待取书的馆藏副本"));

        com.library.librarysystem.entity.BorrowRecord record = new com.library.librarysystem.entity.BorrowRecord();
        record.setReader(r.getReader());
        record.setCopy(picked);
        record.setBorrowedAt(java.time.LocalDateTime.now());
        record.setDueAt(java.time.LocalDateTime.now().plusDays(props.getBorrow().getDays()));
        record.setStatus(com.library.librarysystem.enums.BorrowStatus.BORROWING);
        borrowRepository.save(record);

        picked.setStatus(CopyStatus.BORROWED);
        copyRepository.save(picked);
        r.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(r);
    }

    @Transactional
    public void expireReady() {
        List<Reservation> expired = reservationRepository.findExpiredReady(LocalDateTime.now());
        for (Reservation r : expired) {
            r.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(r);
            for (BookCopy copy : copyRepository.findByBookIdOrderById(r.getBook().getId())) {
                if (copy.getStatus() == CopyStatus.READY_PICKUP) {
                    copy.setStatus(CopyStatus.AVAILABLE);
                    copyRepository.save(copy);
                }
            }
        }
    }
}
