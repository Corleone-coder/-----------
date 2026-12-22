package com.library.librarysystem.service;

import com.library.librarysystem.entity.Reader;
import com.library.librarysystem.enums.ReaderStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.ReaderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReaderService {

    private final ReaderRepository readerRepository;

    public ReaderService(ReaderRepository readerRepository) {
        this.readerRepository = readerRepository;
    }

    public Page<Reader> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return readerRepository.findAll(pageable);
        }
        return readerRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
    }

    public List<Reader> findAllActive() {
        return readerRepository.findAll().stream()
                .filter(r -> r.getStatus() == ReaderStatus.ACTIVE)
                .toList();
    }

    public Reader getById(Long id) {
        return readerRepository.findById(id).orElseThrow(() -> new BusinessException("读者档案不存在"));
    }

    public Reader getByReaderNo(String readerNo) {
        return readerRepository.findByReaderNo(readerNo)
                .orElseThrow(() -> new BusinessException("未找到读者编号：" + readerNo));
    }

    @Transactional
    public Reader create(String readerNo, String name, String phone, String email) {
        String no = readerNo.trim();
        if (readerRepository.existsByReaderNo(no)) {
            throw new BusinessException("读者编号已存在：" + no);
        }
        Reader reader = new Reader();
        reader.setReaderNo(no);
        reader.setName(name.trim());
        reader.setPhone(phone);
        reader.setEmail(email);
        reader.setStatus(ReaderStatus.ACTIVE);
        return readerRepository.save(reader);
    }

    @Transactional
    public Reader update(Long id, String name, String phone, String email, ReaderStatus status) {
        Reader reader = getById(id);
        reader.setName(name);
        reader.setPhone(phone);
        reader.setEmail(email);
        if (status != null) {
            reader.setStatus(status);
        }
        return readerRepository.save(reader);
    }

    @Transactional
    public void setStatus(Long id, ReaderStatus status) {
        Reader reader = getById(id);
        reader.setStatus(status);
        readerRepository.save(reader);
    }
}
