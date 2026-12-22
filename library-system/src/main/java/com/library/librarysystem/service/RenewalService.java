package com.library.librarysystem.service;

import com.library.librarysystem.config.LibraryProperties;
import com.library.librarysystem.entity.BorrowRecord;
import com.library.librarysystem.entity.RenewalRecord;
import com.library.librarysystem.enums.BorrowStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.BorrowRecordRepository;
import com.library.librarysystem.repository.RenewalRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RenewalService {

    private final BorrowRecordRepository borrowRepository;
    private final RenewalRecordRepository renewalRepository;
    private final LibraryProperties props;

    public RenewalService(BorrowRecordRepository borrowRepository,
                          RenewalRecordRepository renewalRepository,
                          LibraryProperties props) {
        this.borrowRepository = borrowRepository;
        this.renewalRepository = renewalRepository;
        this.props = props;
    }

    /** BR-05：仅未归还、未逾期且未超次数的记录可续借。 */
    @Transactional
    public RenewalRecord renew(Long recordId, Long readerId) {
        BorrowRecord record = borrowRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("借阅记录不存在"));
        if (!record.getReader().getId().equals(readerId)) {
            throw new BusinessException("只能续借本人的借阅记录");
        }
        if (record.getReturnedAt() != null) {
            throw new BusinessException("该记录已归还，不能续借");
        }
        LocalDateTime now = LocalDateTime.now();
        if (record.getDueAt().isBefore(now)) {
            throw new BusinessException("已逾期，不能续借");
        }
        long used = renewalRepository.countByBorrowRecordId(recordId);
        if (used >= props.getRenew().getTimes()) {
            throw new BusinessException("已达到续借次数上限（" + props.getRenew().getTimes() + " 次）");
        }

        LocalDateTime oldDue = record.getDueAt();
        LocalDateTime newDue = oldDue.plusDays(props.getRenew().getDays());
        record.setDueAt(newDue);
        record.setStatus(BorrowStatus.BORROWING);
        borrowRepository.save(record);

        RenewalRecord renewal = new RenewalRecord();
        renewal.setBorrowRecord(record);
        renewal.setRenewedAt(now);
        renewal.setOldDueAt(oldDue);
        renewal.setNewDueAt(newDue);
        return renewalRepository.save(renewal);
    }
}
