package com.example.library.repository;

import com.example.library.dto.AuthorBookCount;
import com.example.library.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Method-name query
    Optional<Author> findByEmailIgnoreCase(String email);

    // Method-name query
    List<Author> findByCountryAndNameContainingIgnoreCase(String country, String name);

    boolean existsByEmailIgnoreCase(String email);

    // Custom JPQL query: number of books per author
    @Query("SELECT new com.example.library.dto.AuthorBookCount(a.id, a.name, COUNT(b)) " +
           "FROM Author a LEFT JOIN a.books b GROUP BY a.id, a.name ORDER BY COUNT(b) DESC")
    List<AuthorBookCount> countBooksPerAuthor();
}
