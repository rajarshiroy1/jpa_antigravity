package com.hibernate.jpa.repository;

import com.hibernate.jpa.entity.Author;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Tells Spring: "When you run findAll(), also fetch the 'books' list in the same query."

    @EntityGraph(attributePaths= {"books"})
    List<Author> findAll();
}