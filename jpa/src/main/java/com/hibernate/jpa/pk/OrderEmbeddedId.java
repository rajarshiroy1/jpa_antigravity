package com.hibernate.jpa.pk;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Composite Primary Key class for @EmbeddedId mapping.
 * 
 * Rules for Embeddable key classes in JPA:
 * 1. Must be annotated with @Embeddable.
 * 2. Must implement Serializable.
 * 3. Must override equals(Object) and hashCode().
 * 4. Must have a public no-arg constructor.
 */
@Embeddable
public class OrderEmbeddedId implements Serializable {

    private Long departmentId;
    private Long orderNumber;

    public OrderEmbeddedId() {
    }

    public OrderEmbeddedId(Long departmentId, Long orderNumber) {
        this.departmentId = departmentId;
        this.orderNumber = orderNumber;
    }

    // Getters and Setters
    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Long orderNumber) {
        this.orderNumber = orderNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderEmbeddedId that = (OrderEmbeddedId) o;
        return Objects.equals(departmentId, that.departmentId) &&
               Objects.equals(orderNumber, that.orderNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId, orderNumber);
    }
}
