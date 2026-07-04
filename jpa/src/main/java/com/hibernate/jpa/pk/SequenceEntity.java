package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 2. SEQUENCE GENERATION STRATEGY
 * 
 * INTERVIEW FOCUS:
 * - How it works: Uses a database sequence object (supported by Oracle, PostgreSQL, SQL Server 2012+, DB2).
 *   A sequence is an independent database object that generates unique numeric values.
 * - JDBC Batching Friendly: YES! This is sequence generation's biggest advantage.
 *   Hibernate can fetch a block of IDs in advance using the sequence and immediately set them in Java code.
 *   This allows Hibernate to preserve its write-behind capability and batch multiple SQL INSERT statements
 *   efficiently in a single network roundtrip.
 * - allocationSize & Optimizers: 
 *   The `allocationSize` attribute (default is 50 in JPA) defines how many values are pre-allocated.
 *   If allocationSize is 50, Hibernate calls the database sequence once, obtains the start value,
 *   and calculates the next 49 values in memory (JVM) without querying the database again.
 *   Common Hibernate optimizer algorithms include "pooled" and "pooled-lo".
 *   Note: SQLite does not support native sequence objects, so Hibernate's SQLite dialect
 *   will emulate sequence behavior (often using a helper table sequence_generator).
 */
@Entity
@Table(name = "sequence_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SequenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_generator")
    @SequenceGenerator(
        name = "seq_generator",
        sequenceName = "demo_sequence",
        initialValue = 100,
        allocationSize = 50
    )
    private Long id;

    private String name;

    public SequenceEntity(String name) {
        this.name = name;
    }
}
