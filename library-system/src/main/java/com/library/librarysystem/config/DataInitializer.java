package com.library.librarysystem.config;

import com.library.librarysystem.entity.*;
import com.library.librarysystem.enums.Role;
import com.library.librarysystem.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SysUserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final BookCategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserRepository userRepository,
                           ReaderRepository readerRepository,
                           BookCategoryRepository categoryRepository,
                           BookRepository bookRepository,
                           BookCopyRepository copyRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.readerRepository = readerRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        SysUser admin = createUser("admin", "admin123", Role.ADMIN);
        SysUser librarian = createUser("lib", "lib123", Role.LIBRARIAN);
        SysUser readerUser = createUser("reader1", "reader123", Role.READER);

        Reader reader = new Reader();
        reader.setReaderNo("R001");
        reader.setName("张同学");
        reader.setPhone("13800000001");
        reader.setEmail("zhang@example.edu.cn");
        reader.setUser(readerUser);
        readerRepository.save(reader);

        BookCategory cs = createCategory("计算机科学", "计算机类专业书籍");
        BookCategory lit = createCategory("文学", "文学艺术类书籍");

        createBookWithCopies("978-7-111-00001-1", "Java 程序设计", "张三", "机械工业出版社",
                LocalDate.of(2022, 3, 1), cs, "Java 语言入门教材", "A-01", "A-02");
        createBookWithCopies("978-7-111-00002-2", "数据结构与算法", "李四", "高等教育出版社",
                LocalDate.of(2021, 8, 15), cs, "数据结构经典教材", "B-01");
        createBookWithCopies("978-7-111-00003-3", "现代文学选读", "王五", "人民文学出版社",
                LocalDate.of(2020, 5, 20), lit, "文学作品选集", "C-01", "C-02");
    }

    private SysUser createUser(String username, String rawPassword, Role role) {
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setEnabled(true);
        return userRepository.save(u);
    }

    private BookCategory createCategory(String name, String description) {
        BookCategory c = new BookCategory();
        c.setCategoryName(name);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    private void createBookWithCopies(String isbn, String title, String author, String publisher,
                                      LocalDate publishDate, BookCategory category, String description,
                                      String... copyNos) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishDate(publishDate);
        book.setCategory(category);
        book.setDescription(description);
        book.setActive(true);
        book = bookRepository.save(book);
        for (String no : copyNos) {
            BookCopy copy = new BookCopy();
            copy.setCopyNo(no);
            copy.setBook(book);
            copy.setLocation("馆藏室");
            bookRepository.flush();
            copyRepository.save(copy);
        }
    }
}
