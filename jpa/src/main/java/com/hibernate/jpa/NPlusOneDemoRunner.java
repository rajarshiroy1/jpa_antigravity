package com.hibernate.jpa;

import com.hibernate.jpa.entity.Author;
import com.hibernate.jpa.repository.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.List;

// @Component
class NPlusOneDemoRunner implements CommandLineRunner {

    @Autowired
    private AuthorRepository authorRepository;

    private final EntityManager entityManager;


        // Spring automatically injects the EntityManager
        public NPlusOneDemoRunner(EntityManager entityManager) {
            this.entityManager = entityManager;
        }

        @Override
        @Transactional// Crucial for keeping the session open during the loop
        public void run(String... args) throws Exception {
            System.out.println("========== STARTING N+1 DEMO ==========");

            // Query 1: Fetches all authors
           // List<Author> authors = entityManager.createQuery("SELECT a FROM Author a JOIN FETCH a.books", Author.class).getResultList();

            List<Author> authors=authorRepository.findAll();

            for (Author author : authors) {
                // The "N" Queries: Fetches books for each author
                int bookCount = author.getBooks().size();
                System.out.println(author.getName() + " wrote " + bookCount + " books.");
            }

            System.out.println("========== FINISHED N+1 DEMO ==========");
        }
    }



