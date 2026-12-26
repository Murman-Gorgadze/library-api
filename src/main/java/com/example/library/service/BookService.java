package com.example.library.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.entity.Book;
import com.example.library.entity.Category;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import com.example.library.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorService authorService;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Page<BookResponse> findAll(String title, String category, Pageable pageable) {
        log.debug("Listing books: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Book> page;
        if (category != null && !category.isBlank()) {
            page = bookRepository.findByCategoryName(category, pageable);
        } else if (title != null && !title.isBlank()) {
            page = bookRepository.findByTitleContainingIgnoreCase(title, pageable);
        } else {
            page = bookRepository.findAll(pageable);
        }
        return page.map(BookResponse::from);
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        log.debug("Reading book id={}", id);
        return BookResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findByAuthorSince(Long authorId, Integer year) {
        return bookRepository.findByAuthorIdAndPublishedYearGreaterThanEqual(authorId, year)
                .stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findInPriceRange(BigDecimal min, BigDecimal max, Integer year) {
        return bookRepository.findInPriceRangeAfterYear(min, max, year)
                .stream().map(BookResponse::from).toList();
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new BadRequestException("error.book.isbn-exists", request.isbn());
        }
        Book book = new Book();
        apply(book, request);
        bookRepository.save(book);
        log.info("Book created: id={}, authorId={}", book.getId(), request.authorId());
        return BookResponse.from(book);
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getEntity(id);
        apply(book, request);
        bookRepository.flush(); // constraint violations must surface before success is logged
        log.info("Book updated: id={}", id);
        return BookResponse.from(book);
    }

    @Transactional
    public BookResponse uploadCover(Long id, MultipartFile file) {
        Book book = getEntity(id);
        String oldFile = book.getCoverFileName();
        book.setCoverFileName(fileStorageService.store(file));
        fileStorageService.delete(oldFile);
        log.info("Book cover uploaded: id={}, size={} bytes", id, file.getSize());
        return BookResponse.from(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = getEntity(id);
        book.getAuthor().getBooks().remove(book);
        bookRepository.delete(book);
        bookRepository.flush();
        fileStorageService.delete(book.getCoverFileName());
        log.info("Book deleted: id={}", id);
    }

    private Book getEntity(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.book.not-found", id));
    }

    private void apply(Book book, BookRequest request) {
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.publishedYear());
        book.setPrice(request.price());
        book.setAuthor(authorService.getEntity(request.authorId()));
        Set<Category> categories = new HashSet<>();
        if (request.categoryIds() != null) {
            for (Long categoryId : request.categoryIds()) {
                categories.add(categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("error.category.not-found", categoryId)));
            }
        }
        book.setCategories(categories);
    }
}
