package com.library.librarysystem.controller;

import com.library.librarysystem.entity.Book;
import com.library.librarysystem.entity.BookCopy;
import com.library.librarysystem.service.CatalogService;
import com.library.librarysystem.service.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
public class BookController {

    private final CatalogService catalogService;
    private final CurrentUserService currentUserService;

    public BookController(CatalogService catalogService, CurrentUserService currentUserService) {
        this.catalogService = catalogService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String title,
                       @RequestParam(required = false) String author,
                       @RequestParam(required = false) String isbn,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Book> result = catalogService.search(title, author, isbn, categoryId,
                PageRequest.of(page, 10, Sort.by("id").descending()));
        model.addAttribute("books", result);
        model.addAttribute("title", title);
        model.addAttribute("author", author);
        model.addAttribute("isbn", isbn);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", catalogService.allCategories());
        model.addAttribute("canManage", currentUserService.isLibrarian());
        return "books";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Book book = catalogService.getBook(id);
        model.addAttribute("book", book);
        model.addAttribute("copies", catalogService.copiesOf(id));
        model.addAttribute("availableCount", catalogService.availableCount(id));
        return "book-detail";
    }
}
