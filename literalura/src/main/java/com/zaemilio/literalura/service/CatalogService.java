package com.zaemilio.literalura.service;

import com.zaemilio.literalura.domain.Author;
import com.zaemilio.literalura.domain.Book;
import com.zaemilio.literalura.dto.GutendexBook;
import com.zaemilio.literalura.dto.GutendexPerson;
import com.zaemilio.literalura.dto.GutendexResponse;
import com.zaemilio.literalura.repository.AuthorRepository;
import com.zaemilio.literalura.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final GutendexClient gutendexClient;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public CatalogService(GutendexClient gutendexClient,
                          BookRepository bookRepository,
                          AuthorRepository authorRepository) {
        this.gutendexClient = gutendexClient;
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // 1) Buscar libro por título (API -> DB)
    @Transactional
    public Optional<Book> searchAndRegisterBookByTitle(String title) {
        GutendexResponse response = gutendexClient.searchBooks(title);

        if (response == null || response.results() == null || response.results().isEmpty()) {
            return Optional.empty();
        }

        GutendexBook chosen = pickBestMatch(response.results(), title);

        // No duplicar (por gutendexId)
        Optional<Book> existing = bookRepository.findByGutendexId(chosen.id());
        if (existing.isPresent()) {
            return existing;
        }

        Book book = new Book(
                chosen.id(),
                chosen.title(),
                chosen.downloadCount(),
                new HashSet<>(safeList(chosen.languages()))
        );

        // Autores (no duplicar por nombre)
        for (GutendexPerson p : safeList(chosen.authors())) {
            if (p == null || p.name() == null || p.name().isBlank()) continue;

            Author author = authorRepository.findByName(p.name())
                    .orElseGet(() -> new Author(p.name(), p.birthYear(), p.deathYear()));

            book.addAuthor(author);
        }

        return Optional.of(bookRepository.save(book));
    }

    // 2) Listar libros
    @Transactional(readOnly = true)
    public List<Book> listAllBooks() {
        return bookRepository.findAllByOrderByTitleAsc();
    }

    // 3) Listar autores
    @Transactional(readOnly = true)
    public List<Author> listAllAuthors() {
        return authorRepository.findAllWithBooks();
    }

    // 4) Autores vivos en año X
    @Transactional(readOnly = true)
    public List<Author> listAuthorsAliveInYear(int year) {
        return authorRepository.findAliveInYear(year);
    }

    // 5) Libros por idioma
    @Transactional(readOnly = true)
    public List<Book> listBooksByLanguage(String lang) {
        return bookRepository.findByLanguage(lang.toLowerCase(Locale.ROOT));
    }

    // ---------- helpers ----------
    private GutendexBook pickBestMatch(List<GutendexBook> results, String title) {
        String t = title.trim().toLowerCase(Locale.ROOT);

        for (GutendexBook b : results) {
            if (b != null && b.title() != null && b.title().trim().toLowerCase(Locale.ROOT).equals(t)) {
                return b;
            }
        }
        return results.get(0);
    }

    private <T> List<T> safeList(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }

    // Para imprimir bonito (sin depender de toString)
    public String formatBook(Book b) {
        String authors = b.getAuthors().stream()
                .map(Author::getName)
                .sorted()
                .collect(Collectors.joining("; "));

        String langs = b.getLanguages().stream()
                .sorted()
                .collect(Collectors.joining(", "));

        return """
                Título: %s
                Autor(es): %s
                Idioma(s): %s
                Descargas: %s
                Gutendex ID: %s
                """.formatted(
                b.getTitle(),
                authors.isBlank() ? "(sin autor)" : authors,
                langs.isBlank() ? "(sin idioma)" : langs,
                b.getDownloadCount() == null ? "(N/D)" : b.getDownloadCount(),
                b.getGutendexId()
        );
    }

    public String formatAuthor(Author a) {
        String years = "(N/D)";
        if (a.getBirthYear() != null || a.getDeathYear() != null) {
            years = "%s - %s".formatted(
                    a.getBirthYear() == null ? "?" : a.getBirthYear(),
                    a.getDeathYear() == null ? "?" : a.getDeathYear()
            );
        }

        String books = a.getBooks().stream()
                .map(Book::getTitle)
                .sorted()
                .collect(Collectors.joining("; "));

        return """
                Autor: %s
                Años: %s
                Libros: %s
                """.formatted(
                a.getName(),
                years,
                books.isBlank() ? "(sin libros)" : books
        );
    }
}