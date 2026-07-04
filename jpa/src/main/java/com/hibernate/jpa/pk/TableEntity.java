package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 3. TABLE GENERATION STRATEGY
 * 
 * INTERVIEW FOCUS:
 * - How it works: Emulates sequence generation by using a dedicated database table (usually called `hibernate_sequences`
 *   or custom named) to keep track of the next primary key value.
 * - DB Independence: Highly portable across all databases since it relies on standard SQL DML (SELECT, UPDATE) 
 *   rather than db-specific structures (like IDENTITY or SEQUENCE).
 * - Performance Nightmare: DO NOT USE THIS IN PRODUCTION!
 *   Generating an ID requires executing a SELECT ... FOR UPDATE (pessimistic lock) to read the current counter,
 *   followed by an UPDATE statement to increment it. This creates a severe synchronization bottleneck
 *   under concurrent load because all threads must wait to write/read to/from this single row.
 */
@Entity
@Table(name = "table_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "table_generator")
    @TableGenerator(
        name = "table_generator",
        table = "id_generator_table",
        pkColumnName = "gen_name",
        valueColumnName = "gen_val",
        pkColumnValue = "table_entity_seq",
        initialValue = 1000,
        allocationSize = 10
    )
    private Long id;

    private String name;

    public TableEntity(String name) {
        this.name = name;
    }
}
