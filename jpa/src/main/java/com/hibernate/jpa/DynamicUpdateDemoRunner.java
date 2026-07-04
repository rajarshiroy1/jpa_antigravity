package com.hibernate.jpa;

import com.hibernate.jpa.entity.Author;
import com.hibernate.jpa.entity.Book;
import com.hibernate.jpa.repository.AuthorRepository;
import com.hibernate.jpa.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// @Component
public class DynamicUpdateDemoRunner implements CommandLineRunner {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("========== SEEDING DATA FOR DYNAMIC UPDATE DEMO ==========");
        // Cleanup existing test data if any to allow multiple clean runs
        bookRepository.deleteAll();
        authorRepository.deleteAll();

        // Create and save Author
        Author author = new Author();
        author.setId(999L);
        author.setName("Original Author");
        author.setNationality("American");
        author.setAge(40);
        authorRepository.save(author);

        // Create and save Book
        Book book = new Book();
        book.setId(888L);
        book.setTitle("Original Book");
        book.setGenre("Fiction");
        book.setPrice(19.99);
        book.setAuthor(author);
        bookRepository.save(book);

        // Flush and clear to ensure database synchronization and remove entities from persistence context
        entityManager.flush();
        entityManager.clear();
        System.out.println("========== DATA SEEDING COMPLETE ==========");

        // --- DEMO 1: Partial Update on Author ---
        System.out.println("\n========== DEMO 1: PARTIAL UPDATE ON AUTHOR (Only updating name) ==========");
        Author loadedAuthor = authorRepository.findById(999L).orElseThrow();
        
        System.out.println("Modifying author name to 'Updated Author Name'...");
        loadedAuthor.setName("Updated Author Name");
        
        // Flush to database to trigger the UPDATE query immediately
        entityManager.flush();
        entityManager.clear();
        System.out.println("==========================================================================");

        // --- DEMO 2: Partial Update on Book ---
        System.out.println("\n========== DEMO 2: PARTIAL UPDATE ON BOOK (Only updating price) ==========");
        Book loadedBook = bookRepository.findById(888L).orElseThrow();
        
        System.out.println("Modifying book price to 24.99...");
        loadedBook.setPrice(24.99);
        
        // Flush to database to trigger the UPDATE query immediately
        entityManager.flush();
        System.out.println("==========================================================================");
    }
}
