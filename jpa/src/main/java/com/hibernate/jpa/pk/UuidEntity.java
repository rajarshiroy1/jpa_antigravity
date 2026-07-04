package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * 4. UUID GENERATION STRATEGY (Hibernate-specific)
 * 
 * INTERVIEW FOCUS:
 * - How it works: Generates a 128-bit globally unique identifier (UUID) in the application layer 
 *   using Java's UUID generator prior to SQL INSERT.
 * - Application-side generation benefits: Since the ID is generated inside the JVM before insert,
 *   Hibernate does not need to query the database (no SELECT or SEQUENCE call) and doesn't need to bypass
 *   write-behind. This is fully compatible with JDBC batching.
 * - The Clustered Index Fragmentation Pitfall: MUST KNOW FOR SENIOR ROLES!
 *   Most relational databases store tables organized by their primary key (Clustered Index, e.g., InnoDB in MySQL).
 *   Because standard UUID v4 is completely random, new inserts will target random pages in the B+Tree index.
 *   This causes constant page-splitting, index fragmentation, and high disk I/O overhead.
 * - Modern Alternatives:
 *   1. UUID v7 (standardized in RFC 9562): A time-ordered UUID that solves the fragmentation problem by storing
 *      a millisecond timestamp in the most significant bits.
 *   2. TSID (Time-Sorted Unique Identifiers) / Snowflake ID: 64-bit long integer generators that are also time-sorted
 *      but take half the storage size of a 128-bit UUID.
 */
@Entity
@Table(name = "uuid_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UuidEntity {

    @Id
    @GeneratedValue // Indicates Hibernate should auto-generate
    @UuidGenerator  // Hibernate 6 annotation to generate UUIDs
    private UUID id;

    private String name;

    public UuidEntity(String name) {
        this.name = name;
    }
}
