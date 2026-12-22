package com.library.librarysystem.service;

import com.library.librarysystem.config.LibraryProperties;
import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.entity.BorrowRecord;
import com.library.librarysystem.entity.Reservation;
import com.library.librarysystem.enums.BorrowStatus;
import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.enums.ReservationStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.BookCopyRepository;
import com.library.librarysystem.repository.BorrowRecordRepository;
import com.library.librarysystem.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReturnService {

    private final BorrowRecordRepository borrowRepository;
    private final BookCopyRepository copyRepository;
    private final ReservationRepository reservationRepository;
    private final LibraryProperties props;

    public ReturnService(BorrowRecordRepository borrowRepository,
                         BookCopyRepository copyRepository,
                         ReservationRepository reservationRepository,
                         LibraryProperties props) {
        this.borrowRepository = borrowRepository;
        this.copyRepository = copyRepository;
        this.reservationRepository = reservationRepository;
        this.props = props;
    }

    /**
     * BR-04/08：写入归还时间、更新副本状态，同一事务完成。
     * 若启用预约且有等待队列，副本转入待取书状态，队首预约变为可取书。
     */
    @Transactional
    public BorrowRecord returnByRecordId(Long recordId) {
        BorrowRecord record = borrowRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("借阅记录不存在"));
        if (record.getReturnedAt() != null) {
            throw new BusinessException("该借阅记录已归还，不能重复归还");
        }

        BookCopy copy = copyRepository.findByCopyNoForUpdate(record.getCopy().getCopyNo())
                .orElseThrow(() -> new BusinessException("馆藏副本不存在"));

        LocalDateTime now = LocalDateTime.now();
        record.setReturnedAt(now);
        record.setStatus(BorrowStatus.RETURNED);
        borrowRepository.save(record);

        boolean hasQueue = false;
        if (props.getReservation().isEnabled()) {
            List<Reservation> queue = reservationRepository.findQueue(
                    copy.getBook().getId(),
                    List.of(ReservationStatus.PENDING, ReservationStatus.READY));
            if (!queue.isEmpty()) {
                hasQueue = true;
                Reservation first = queue.get(0);
                if (first.getStatus() == ReservationStatus.PENDING) {
                    first.setStatus(ReservationStatus.READY);
                    first.setExpiresAt(now.plusDays(props.getReservation().getKeepDays()));
                    reservationRepository.save(first);
                }
            }
        }
        copy.setStatus(hasQueue ? CopyStatus.READY_PICKUP : CopyStatus.AVAILABLE);
        copyRepository.save(copy);
        return record;
    }

    @Transactional
    public BorrowRecord returnByCopyNo(String copyNo) {
        BookCopy copy = copyRepository.findByCopyNo(copyNo)
                .orElseThrow(() -> new BusinessException("馆藏副本不存在：" + copyNo));
        BorrowRecord record = borrowRepository.findByCopyIdAndReturnedAtIsNull(copy.getId())
                .orElseThrow(() -> new BusinessException("该副本没有未归还的借阅记录"));
        return returnByRecordId(record.getId());
    }
}
