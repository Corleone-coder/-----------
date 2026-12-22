package com.library.librarysystem.service;

import com.library.librarysystem.entity.Book;
import com.library.librarysystem.entity.BookCategory;
import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.BookCategoryRepository;
import com.library.librarysystem.repository.BookCopyRepository;
import com.library.librarysystem.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CatalogService {

    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final BookCategoryRepository categoryRepository;

    public CatalogService(BookRepository bookRepository,
                          BookCopyRepository copyRepository,
                          BookCategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<Book> search(String title, String author, String isbn, Long categoryId, Pageable pageable) {
        if ((title == null || title.isBlank()) && (author == null || author.isBlank())
                && (isbn == null || isbn.isBlank()) && categoryId == null) {
            return bookRepository.findAllPaged(pageable);
        }
        return bookRepository.search(blankToNull(title), blankToNull(author), blankToNull(isbn), categoryId, pageable);
    }

    public Book getBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BusinessException("图书不存在"));
    }

    public List<BookCopy> copiesOf(Long bookId) {
        return copyRepository.findByBookIdOrderById(bookId);
    }

    public long availableCount(Long bookId) {
        return copyRepository.countByBookIdAndStatus(bookId, CopyStatus.AVAILABLE);
    }

    public List<BookCategory> allCategories() {
        return categoryRepository.findAllByOrderByIdAsc();
    }

    @Transactional
    public BookCategory createCategory(String name, String description) {
        String n = name.trim();
        if (categoryRepository.existsByCategoryName(n)) {
            throw new BusinessException("分类名称已存在：" + n);
        }
        BookCategory c = new BookCategory();
        c.setCategoryName(n);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    @Transactional
    public Book createBook(String isbn, String title, String author, String publisher,
                           LocalDate publishDate, Long categoryId, String description) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title.trim());
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishDate(publishDate);
        book.setDescription(description);
        book.setActive(true);
        if (categoryId != null) {
            book.setCategory(categoryRepository.findById(categoryId).orElse(null));
        }
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(Long id, String isbn, String title, String author, String publisher,
                           LocalDate publishDate, Long categoryId, String description) {
        Book book = getBook(id);
        book.setIsbn(isbn);
        book.setTitle(title.trim());
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishDate(publishDate);
        book.setDescription(description);
        if (categoryId != null) {
            book.setCategory(categoryRepository.findById(categoryId).orElse(null));
        } else {
            book.setCategory(null);
        }
        return bookRepository.save(book);
    }

    /** BR-07：存在副本或历史借阅时只做停用（逻辑删除）。 */
    @Transactional
    public void setBookActive(Long id, boolean active) {
        Book book = getBook(id);
        book.setActive(active);
        bookRepository.save(book);
        if (!active) {
            for (BookCopy copy : copyRepository.findByBookIdOrderById(id)) {
                if (copy.getStatus() == CopyStatus.AVAILABLE) {
                    copy.setStatus(CopyStatus.DISABLED);
                    copyRepository.save(copy);
                }
            }
        }
    }

    @Transactional
    public void addCopy(String copyNo, Long bookId, String location) {
        String no = copyNo.trim();
        if (copyRepository.existsByCopyNo(no)) {
            throw new BusinessException("馆藏编号已存在：" + no);
        }
        BookCopy copy = new BookCopy();
        copy.setCopyNo(no);
        copy.setBook(getBook(bookId));
        copy.setLocation(location);
        copy.setStatus(CopyStatus.AVAILABLE);
        copyRepository.save(copy);
    }

    @Transactional
    public void setCopyStatus(Long copyId, CopyStatus status) {
        BookCopy copy = copyRepository.findById(copyId)
                .orElseThrow(() -> new BusinessException("馆藏副本不存在"));
        copy.setStatus(status);
        copyRepository.save(copy);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
