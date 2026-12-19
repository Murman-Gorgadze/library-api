package com.example.library.repository;

import com.example.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Method-name query (paged)
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Method-name query
    List<Book> findByAuthorIdAndPublishedYearGreaterThanEqual(Long authorId, Integer year);

    boolean existsByIsbn(String isbn);

    // Custom JPQL query: books in a given category (paged)
    @Query(value = "SELECT b FROM Book b JOIN b.categories c WHERE LOWER(c.name) = LOWER(:category)",
           countQuery = "SELECT COUNT(b) FROM Book b JOIN b.categories c WHERE LOWER(c.name) = LOWER(:category)")
    Page<Book> findByCategoryName(@Param("category") String category, Pageable pageable);

    // Custom JPQL query: books within a price range published after a year
    @Query("SELECT b FROM Book b WHERE b.price BETWEEN :min AND :max AND b.publishedYear >= :year ORDER BY b.price ASC")
    List<Book> findInPriceRangeAfterYear(@Param("min") BigDecimal min,
                                         @Param("max") BigDecimal max,
                                         @Param("year") Integer year);
}
