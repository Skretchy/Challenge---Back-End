package com.zaemilio.literalura.repository;

import com.zaemilio.literalura.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByGutendexId(Long gutendexId);

    @Query("SELECT b FROM Book b JOIN b.languages l WHERE l = :lang ORDER BY b.title")
    List<Book> findByLanguage(@Param("lang") String lang);

    List<Book> findAllByOrderByTitleAsc();
}