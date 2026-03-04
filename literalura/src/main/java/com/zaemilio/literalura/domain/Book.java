package com.zaemilio.literalura.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Para no permitir registrar el mismo libro 2 veces
    @Column(unique = true, nullable = false)
    private Long gutendexId;

    @Column(nullable = false, length = 500)
    private String title;

    private Integer downloadCount;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "book_languages", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "language")
    private Set<String> languages = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<Author> authors = new HashSet<>();

    protected Book() {}

    public Book(Long gutendexId, String title, Integer downloadCount, Set<String> languages) {
        this.gutendexId = gutendexId;
        this.title = title;
        this.downloadCount = downloadCount;
        this.languages = languages == null ? new HashSet<>() : languages;
    }

    public Long getId() { return id; }
    public Long getGutendexId() { return gutendexId; }
    public String getTitle() { return title; }
    public Integer getDownloadCount() { return downloadCount; }
    public Set<String> getLanguages() { return languages; }
    public Set<Author> getAuthors() { return authors; }

    public void addAuthor(Author author) {
        authors.add(author);
        author.getBooks().add(this);
    }

    @Override
    public String toString() {
        return "Título: " + title +
                " | Idiomas: " + languages +
                " | Descargas: " + (downloadCount == null ? "N/D" : downloadCount) +
                " | GutendexId: " + gutendexId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return Objects.equals(gutendexId, book.gutendexId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gutendexId);
    }
}