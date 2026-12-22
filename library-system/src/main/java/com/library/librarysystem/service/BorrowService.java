package com.library.librarysystem.service;

import com.library.librarysystem.config.LibraryProperties;
import com.library.librarysystem.entity.BorrowRecord;
import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.entity.Reader;
import com.library.librarysystem.entity.SysUser;
import com.library.librarysystem.enums.BorrowStatus;
import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.enums.ReaderStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.BorrowRecordRepository;
import com.library.librarysystem.repository.BookCopyRepository;
import com.library.librarysystem.repository.ReaderRepository;
import com.library.librarysystem.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BorrowService {

    private final BorrowRecordRepository borrowRepository;
    private final BookCopyRepository copyRepository;
    private final ReaderRepository readerRepository;
    private final SysUserRepository userRepository;
    private final LibraryProperties props;

    public BorrowService(BorrowRecordRepository borrowRepository,
                         BookCopyRepository copyRepository,
                         ReaderRepository readerRepository,
                         SysUserRepository userRepository,
                         LibraryProperties props) {
        this.borrowRepository = borrowRepository;
        this.copyRepository = copyRepository;
        this.readerRepository = readerRepository;
        this.userRepository = userRepository;
        this.props = props;
    }

    /**
     * BR-02/03/08：仅可借副本可借；创建借阅记录并更新副本状态，同一事务完成。
     * 使用悲观锁防止同一副本并发重复借出。
     */
    @Transactional
    public BorrowRecord borrow(String readerNo, String copyNo, Long operatorId) {
        BookCopy copy = copyRepository.findByCopyNoForUpdate(copyNo)
                .orElseThrow(() -> new BusinessException("馆藏副本不存在：" + copyNo));
        if (copy.getStatus() != CopyStatus.AVAILABLE || !Boolean.TRUE.equals(copy.getBook().getActive())) {
            throw new BusinessException("该副本当前不可借（状态：" + copy.getStatus() + "）");
        }

        Reader reader = readerRepository.findByReaderNo(readerNo)
                .orElseThrow(() -> new BusinessException("读者编号不存在：" + readerNo));
        if (reader.getStatus() != ReaderStatus.ACTIVE) {
            throw new BusinessException("读者已停用，不能发起借阅");
        }

        long activeCount = borrowRepository.countByReaderIdAndReturnedAtIsNull(reader.getId());
        if (activeCount >= props.getBorrow().getMaxCount()) {
            throw new BusinessException("已达到最大可借数量（" + props.getBorrow().getMaxCount() + " 本）");
        }

        LocalDateTime now = LocalDateTime.now();
        BorrowRecord record = new BorrowRecord();
        record.setReader(reader);
        record.setCopy(copy);
        record.setBorrowedAt(now);
        record.setDueAt(now.plusDays(props.getBorrow().getDays()));
        record.setStatus(BorrowStatus.BORROWING);
        if (operatorId != null) {
            userRepository.findById(operatorId).ifPresent(record::setOperator);
        }
        BorrowRecord saved = borrowRepository.save(record);

        copy.setStatus(CopyStatus.BORROWED);
        copyRepository.save(copy);
        return saved;
    }

    public Page<BorrowRecord> myRecords(Long readerId, Pageable pageable) {
        return borrowRepository.findByReaderIdOrderByBorrowedAtDesc(readerId, pageable);
    }

    public Page<BorrowRecord> allRecords(Pageable pageable) {
        return borrowRepository.findAllByOrderByBorrowedAtDesc(pageable);
    }

    public BorrowRecord getById(Long id) {
        return borrowRepository.findById(id).orElseThrow(() -> new BusinessException("借阅记录不存在"));
    }
}
