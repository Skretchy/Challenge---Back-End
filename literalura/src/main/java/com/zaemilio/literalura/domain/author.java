package com.zaemilio.literalura.domain;


import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Único para evitar duplicados por nombre tal cual viene de Gutendex
    @Column(unique = true, nullable = false, length = 300)
    private String name;

    private Integer birthYear;
    private Integer deathYear;

    @ManyToMany(mappedBy = "authors", fetch = FetchType.LAZY)
    private Set<Book> books = new HashSet<>();

    protected Author() {}

    public Author(String name, Integer birthYear, Integer deathYear) {
        this.name = name;
        this.birthYear = birthYear;
        this.deathYear = deathYear;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getBirthYear() { return birthYear; }
    public Integer getDeathYear() { return deathYear; }
    public Set<Book> getBooks() { return books; }

    @Override
    public String toString() {
        String years = (birthYear == null && deathYear == null) ? "(N/D)"
                : String.format("%s - %s",
                birthYear == null ? "?" : birthYear,
                deathYear == null ? "?" : deathYear);

        return "Autor: " + name + " | Años: " + years;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Author author)) return false;
        return Objects.equals(name, author.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}