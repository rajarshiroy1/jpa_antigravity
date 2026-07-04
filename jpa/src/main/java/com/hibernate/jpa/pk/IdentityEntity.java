package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 1. IDENTITY GENERATION STRATEGY
 * 
 * INTERVIEW FOCUS:
 * - How it works: The primary key generation is delegated to the database's auto-increment column 
 *   (e.g., AUTOINCREMENT in SQLite/H2, AUTO_INCREMENT in MySQL, IDENTITY in SQL Server/PostgreSQL).
 * - JDBC Batching Limitation: THIS IS A CRITICAL INTERVIEW QUESTION!
 *   Hibernate uses a "write-behind" execution model. It delays executing SQL INSERT statements 
 *   until transaction commit or query execution (to optimize batching).
 *   However, for IDENTITY, Hibernate MUST know the generated identifier immediately to assign it 
 *   to the entity in the Persistence Context (First-Level Cache). Since the ID is only generated 
 *   when the row is inserted, Hibernate has to bypass write-behind and execute the SQL INSERT 
 *   immediately when save() or persist() is called. As a result, JDBC batch insert optimizations 
 *   are automatically disabled for entities using IDENTITY generation.
 */
@Entity
@Table(name = "identity_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdentityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    public IdentityEntity(String name) {
        this.name = name;
    }
}
