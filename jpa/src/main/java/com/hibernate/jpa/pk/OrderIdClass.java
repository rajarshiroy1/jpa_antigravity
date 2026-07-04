package com.hibernate.jpa.pk;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite Primary Key class for the IdClass mapping.
 * 
 * Rules for composite key classes in JPA:
 * 1. Must implement Serializable.
 * 2. Must override equals(Object) and hashCode().
 * 3. Must have a public no-arg constructor.
 * 4. Fields must match the types and names of the fields marked @Id in the entity.
 */
public class OrderIdClass implements Serializable {

    private Long departmentId;
    private Long orderNumber;

    public OrderIdClass() {
    }

    public OrderIdClass(Long departmentId, Long orderNumber) {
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
        OrderIdClass that = (OrderIdClass) o;
        return Objects.equals(departmentId, that.departmentId) &&
               Objects.equals(orderNumber, that.orderNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId, orderNumber);
    }
}
