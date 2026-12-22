package com.library.librarysystem.repository;

import com.library.librarysystem.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
            select b from Book b
            where (:title is null or :title = '' or lower(b.title) like lower(concat('%', :title, '%')))
              and (:author is null or :author = '' or lower(b.author) like lower(concat('%', :author, '%')))
              and (:isbn is null or :isbn = '' or b.isbn like concat('%', :isbn, '%'))
              and (:categoryId is null or b.category.id = :categoryId)
            """)
    Page<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("isbn") String isbn,
                      @Param("categoryId") Long categoryId,
                      Pageable pageable);

    @Query("select b from Book b order by b.id desc")
    Page<Book> findAllPaged(Pageable pageable);
}
