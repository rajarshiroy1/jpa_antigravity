package com.hibernate.jpa.pk;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 5. COMPOSITE KEY VIA @IdClass
 * 
 * INTERVIEW FOCUS:
 * - How it works: Map multiple fields in the entity as primary keys by annotating each with `@Id`.
 *   You reference a helper primary key class using `@IdClass(OrderIdClass.class)`.
 * - Pros: Flat structure on the entity. Queries look natural (e.g., `SELECT o FROM CompositeIdClassEntity o WHERE o.departmentId = :deptId`).
 * - Cons: Violates object-oriented design patterns since the composite key attributes are scattered across the entity.
 *   Also, finding an entity using `EntityManager.find(...)` requires instantiating the ID class helper:
 *   `entityManager.find(CompositeIdClassEntity.class, new OrderIdClass(deptId, orderNo))`.
 */
@Entity
@Table(name = "composite_id_class_entity")
@IdClass(OrderIdClass.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompositeIdClassEntity {

    @Id
    private Long departmentId;

    @Id
    private Long orderNumber;

    private String customerName;
    private Double amount;
}
