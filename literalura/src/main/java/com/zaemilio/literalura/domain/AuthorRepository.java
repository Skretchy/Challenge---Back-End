package com.zaemilio.literalura.repository;

import com.zaemilio.literalura.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByName(String name);

    @Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.books ORDER BY a.name")
    List<Author> findAllWithBooks();

    @Query("""
        SELECT DISTINCT a
        FROM Author a
        LEFT JOIN FETCH a.books
        WHERE a.birthYear IS NOT NULL
          AND a.birthYear <= :year
          AND (a.deathYear IS NULL OR a.deathYear >= :year)
        ORDER BY a.name
    """)
    List<Author> findAliveInYear(@Param("year") int year);
}