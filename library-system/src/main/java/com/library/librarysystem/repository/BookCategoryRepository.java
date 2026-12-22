package com.library.librarysystem.repository;

import com.library.librarysystem.entity.BookCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookCategoryRepository extends JpaRepository<BookCategory, Long> {

    boolean existsByCategoryName(String categoryName);

    List<BookCategory> findAllByOrderByIdAsc();
}
