package com.library.librarysystem.repository;

import com.library.librarysystem.entity.Reader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReaderRepository extends JpaRepository<Reader, Long> {

    Optional<Reader> findByReaderNo(String readerNo);

    Optional<Reader> findByUserId(Long userId);

    boolean existsByReaderNo(String readerNo);

    Page<Reader> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}
