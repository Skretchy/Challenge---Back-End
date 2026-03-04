package com.zaemilio.literalura.ui;

import com.zaemilio.literalura.domain.Author;
import com.zaemilio.literalura.domain.Book;
import com.zaemilio.literalura.service.CatalogService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

@Component
public class ConsoleMenu implements CommandLineRunner {

    private final CatalogService catalogService;

    public ConsoleMenu(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);

        int option = -1;
        while (option != 0) {
            printMenu();
            option = readInt(sc);

            switch (option) {
                case 1 -> searchAndRegister(sc);
                case 2 -> listBooks();
                case 3 -> listAuthors();
                case 4 -> listAuthorsAlive(sc);
                case 5 -> listBooksByLanguage(sc);
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private void printMenu() {
        System.out.println("""
                
                Bienvenidos a literAlura
                Elija una opción:
                1 - Buscar libro por título
                2 - Listar libros registrados
                3 - Listar autores registrados
                4 - Listar autores vivos en un determinado año
                5 - Listar libros por idioma
                0 - Salir
                """);
        System.out.print("Opción: ");
    }

    private int readInt(Scanner sc) {
        String s = sc.nextLine();
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private void searchAndRegister(Scanner sc) {
        System.out.print("Ingresa el título a buscar: ");
        String title = sc.nextLine().trim();

        if (title.isBlank()) {
            System.out.println("Título vacío.");
            return;
        }

        Optional<Book> result = catalogService.searchAndRegisterBookByTitle(title);
        if (result.isEmpty()) {
            System.out.println("El libro no fue encontrado.");
            return;
        }

        System.out.println("\n--- Resultado ---");
        System.out.println(catalogService.formatBook(result.get()));
    }

    private void listBooks() {
        List<Book> books = catalogService.listAllBooks();
        if (books.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }

        System.out.println("\n--- Libros registrados ---");
        for (Book b : books) {
            System.out.println(catalogService.formatBook(b));
        }
    }

    private void listAuthors() {
        List<Author> authors = catalogService.listAllAuthors();
        if (authors.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        System.out.println("\n--- Autores registrados ---");
        for (Author a : authors) {
            System.out.println(catalogService.formatAuthor(a));
        }
    }

    private void listAuthorsAlive(Scanner sc) {
        System.out.print("Ingresa el año (ej. 1600): ");
        int year = readInt(sc);
        if (year <= 0) {
            System.out.println("Año inválido.");
            return;
        }

        List<Author> authors = catalogService.listAuthorsAliveInYear(year);
        if (authors.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese año (con datos disponibles).");
            return;
        }

        System.out.println("\n--- Autores vivos en " + year + " ---");
        for (Author a : authors) {
            System.out.println(catalogService.formatAuthor(a));
        }
    }

    private void listBooksByLanguage(Scanner sc) {
        System.out.print("Ingresa idioma (ES, EN, FR, PT, etc.): ");
        String lang = sc.nextLine().trim();
        if (lang.isBlank()) {
            System.out.println("Idioma vacío.");
            return;
        }

        lang = lang.toLowerCase(Locale.ROOT);

        List<Book> books = catalogService.listBooksByLanguage(lang);
        if (books.isEmpty()) {
            System.out.println("No hay libros registrados con idioma: " + lang);
            return;
        }

        System.out.println("\n--- Libros en idioma " + lang + " ---");
        for (Book b : books) {
            System.out.println(catalogService.formatBook(b));
        }
    }
}