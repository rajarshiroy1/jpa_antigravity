package com.hibernate.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;

@Entity
@Table(name = "inventory_item")
@Data
public class InventoryItem {
    
    @Id
    private Long id;
    
    private String name;
    
    private Integer quantity;

    @Version
    private Long version;

    // Default constructor required by JPA
    public InventoryItem() {
    }

    public InventoryItem(Long id, String name, Integer quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }
}
