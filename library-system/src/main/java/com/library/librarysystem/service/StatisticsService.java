package com.library.librarysystem.service;

import com.library.librarysystem.enums.BorrowStatus;
import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.repository.BookCopyRepository;
import com.library.librarysystem.repository.BookRepository;
import com.library.librarysystem.repository.BorrowRecordRepository;
import com.library.librarysystem.repository.ReaderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository borrowRepository;

    public StatisticsService(BookRepository bookRepository,
                             BookCopyRepository copyRepository,
                             ReaderRepository readerRepository,
                             BorrowRecordRepository borrowRepository) {
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.readerRepository = readerRepository;
        this.borrowRepository = borrowRepository;
    }

    public Map<String, Object> overview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bookCount", bookRepository.count());
        m.put("copyCount", copyRepository.count());
        m.put("availableCount", copyRepository.countByStatus(CopyStatus.AVAILABLE));
        m.put("borrowedCount", borrowRepository.countActive());
        m.put("readerCount", readerRepository.count());
        return m;
    }

    public long borrowCountSince(LocalDateTime from) {
        return borrowRepository.countBetween(from, LocalDateTime.now());
    }

    public List<Object[]> topBooks(int limit) {
        return borrowRepository.topBorrowedBooks().stream().limit(limit).toList();
    }

    public List<com.library.librarysystem.entity.BorrowRecord> overdue() {
        return borrowRepository.findOverdue(LocalDateTime.now());
    }
}
