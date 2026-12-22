package com.library.librarysystem.controller;

import com.library.librarysystem.enums.CopyStatus;
import com.library.librarysystem.service.CatalogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/books")
    public String manageBooks(Model model) {
        model.addAttribute("books", catalogService.search(null, null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 100)));
        model.addAttribute("categories", catalogService.allCategories());
        return "catalog-books";
    }

    @GetMapping("/books/new")
    public String newBookForm(Model model) {
        model.addAttribute("categories", catalogService.allCategories());
        model.addAttribute("book", null);
        return "book-form";
    }

    @GetMapping("/books/{id}/edit")
    public String editBookForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", catalogService.getBook(id));
        model.addAttribute("categories", catalogService.allCategories());
        return "book-form";
    }

    @PostMapping("/books/save")
    public String saveBook(@RequestParam(required = false) Long id,
                           @RequestParam String title,
                           @RequestParam(required = false) String isbn,
                           @RequestParam(required = false) String author,
                           @RequestParam(required = false) String publisher,
                           @RequestParam(required = false) String publishDate,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) String description) {
        LocalDate date = (publishDate == null || publishDate.isBlank()) ? null : LocalDate.parse(publishDate);
        if (id == null) {
            catalogService.createBook(isbn, title, author, publisher, date, categoryId, description);
        } else {
            catalogService.updateBook(id, isbn, title, author, publisher, date, categoryId, description);
        }
        return "redirect:/catalog/books?saved";
    }

    @PostMapping("/books/{id}/active")
    public String toggleActive(@PathVariable Long id, @RequestParam boolean active) {
        catalogService.setBookActive(id, active);
        return "redirect:/catalog/books";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam String categoryName, @RequestParam(required = false) String description) {
        catalogService.createCategory(categoryName, description);
        return "redirect:/catalog/books";
    }

    @PostMapping("/copies/save")
    public String addCopy(@RequestParam String copyNo, @RequestParam Long bookId,
                          @RequestParam(required = false) String location) {
        catalogService.addCopy(copyNo, bookId, location);
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/copies/{id}/status")
    public String setCopyStatus(@PathVariable Long id, @RequestParam CopyStatus status,
                                @RequestParam Long bookId) {
        catalogService.setCopyStatus(id, status);
        return "redirect:/books/" + bookId;
    }
}
