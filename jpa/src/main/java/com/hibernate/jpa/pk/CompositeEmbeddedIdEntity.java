package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 6. COMPOSITE KEY VIA @EmbeddedId
 * 
 * INTERVIEW FOCUS:
 * - How it works: Uses a single field annotated with `@EmbeddedId` that holds an object of a class
 *   annotated with `@Embeddable` (which contains the composite key attributes).
 * - Pros: Encourages good Object-Oriented design by grouping composite key attributes into a single component class.
 *   The primary key object is reusable, and it's clear what constitutes the identifier of the entity.
 * - Cons: JPQL queries require traversing the embedded object to reach specific key properties
 *   (e.g., `SELECT o FROM CompositeEmbeddedIdEntity o WHERE o.id.departmentId = :deptId`).
 */
@Entity
@Table(name = "composite_embedded_id_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompositeEmbeddedIdEntity {

    @EmbeddedId
    private OrderEmbeddedId id;

    private String customerName;
    private Double amount;
}
