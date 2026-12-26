package com.example.library.config;

import com.example.library.entity.AppUser;
import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.Category;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.CategoryRepository;
import com.example.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Inserts example data on startup. Every record is only added if it is missing
 * (category by name, author by email, book by ISBN, user by username), so restarting the app never creates duplicates.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        user("admin", "admin123", "ADMIN");
        user("user", "user123", "USER");

        Category fantasy = category("Fantasy");
        Category classic = category("Classic");
        Category dystopia = category("Dystopia");
        Category sciFi = category("Science Fiction");
        Category crime = category("Crime");
        Category romance = category("Romance");
        Category children = category("Children");

        Author tolkien = author("J. R. R. Tolkien", "jrr@example.com", "UK");
        Author orwell = author("George Orwell", "orwell@example.com", "UK");
        Author austen = author("Jane Austen", "austen@example.com", "UK");
        Author christie = author("Agatha Christie", "christie@example.com", "UK");
        Author asimov = author("Isaac Asimov", "asimov@example.com", "USA");
        Author herbert = author("Frank Herbert", "herbert@example.com", "USA");
        Author dostoevsky = author("Fyodor Dostoevsky", "dostoevsky@example.com", "Russia");
        Author rowling = author("J. K. Rowling", "rowling@example.com", "UK");

        book("The Hobbit", "9780261102217", 1937, "12.50", tolkien, fantasy, children);
        book("The Fellowship of the Ring", "9780261102354", 1954, "14.99", tolkien, fantasy, classic);
        book("The Two Towers", "9780261102361", 1954, "14.99", tolkien, fantasy, classic);
        book("The Return of the King", "9780261102378", 1955, "15.99", tolkien, fantasy, classic);
        book("1984", "9780451524935", 1949, "9.99", orwell, dystopia, classic, sciFi);
        book("Animal Farm", "9780451526342", 1945, "7.50", orwell, dystopia, classic);
        book("Pride and Prejudice", "9780141439518", 1813, "8.99", austen, romance, classic);
        book("Emma", "9780141439587", 1815, "9.50", austen, romance, classic);
        book("Murder on the Orient Express", "9780062693662", 1934, "11.00", christie, crime, classic);
        book("And Then There Were None", "9780062073488", 1939, "10.50", christie, crime);
        book("Foundation", "9780553293357", 1951, "13.25", asimov, sciFi);
        book("I, Robot", "9780553382563", 1950, "12.00", asimov, sciFi);
        book("Dune", "9780441172719", 1965, "18.90", herbert, sciFi, classic);
        book("Crime and Punishment", "9780140449136", 1866, "16.40", dostoevsky, crime, classic);
        book("Harry Potter and the Philosopher's Stone", "9780747532699", 1997, "22.00", rowling, fantasy, children);
        book("Harry Potter and the Chamber of Secrets", "9780747538493", 1998, "24.50", rowling, fantasy, children);

        log.info("Example data ready: {} authors, {} categories, {} books",
                authorRepository.count(), categoryRepository.count(), bookRepository.count());
    }

    private void user(String username, String rawPassword, String role) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword)); // stored as BCrypt hash
        user.setRole(role);
        userRepository.save(user);
    }

    private Category category(String name) {
        return categoryRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Category category = new Category();
            category.setName(name);
            return categoryRepository.save(category);
        });
    }

    private Author author(String name, String email, String country) {
        return authorRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Author author = new Author();
            author.setName(name);
            author.setEmail(email);
            author.setCountry(country);
            return authorRepository.save(author);
        });
    }

    private void book(String title, String isbn, int year, String price, Author author, Category... categories) {
        if (bookRepository.existsByIsbn(isbn)) {
            return;
        }
        Book book = new Book();
        book.setTitle(title);
        book.setIsbn(isbn);
        book.setPublishedYear(year);
        book.setPrice(new BigDecimal(price));
        book.setAuthor(author);
        book.setCategories(new HashSet<>(Set.of(categories)));
        bookRepository.save(book);
    }
}
