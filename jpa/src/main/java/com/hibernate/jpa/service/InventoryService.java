package com.hibernate.jpa.service;

import com.hibernate.jpa.entity.InventoryItem;
import com.hibernate.jpa.repository.InventoryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    @Autowired
    private InventoryItemRepository repository;

    /**
     * Resets the inventory item in the database.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void resetItem(Long id, String name, int quantity) {
        // Deletes if already exists to ensure a clean slate
        repository.findById(id).ifPresent(item -> repository.delete(item));
        repository.save(new InventoryItem(id, name, quantity));
    }

    /**
     * Reads the item in a fresh transaction (typically reads the version field).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public InventoryItem getItem(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
    }

    /**
     * Saves the item in a fresh transaction to simulate a detached entity update.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveItem(InventoryItem item) {
        repository.save(item);
    }

    /**
     * Simulates a transaction that acquires a pessimistic write lock and delays completion
     * to show how a concurrent transaction blocks.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateWithPessimisticLockAndDelay(Long id, int newQuantity, long delayMs, String threadName) {
        System.out.println("[" + threadName + "] Attempting to acquire pessimistic lock...");
        
        InventoryItem item = repository.findByIdWithPessimisticLock(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        
        System.out.println("[" + threadName + "] ACQUIRED pessimistic lock. Current quantity: " 
                + item.getQuantity() + " (Version: " + item.getVersion() + ")");
        
        if (delayMs > 0) {
            try {
                System.out.println("[" + threadName + "] Simulating work by sleeping for " + delayMs + "ms...");
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        item.setQuantity(newQuantity);
        repository.save(item);
        
        System.out.println("[" + threadName + "] Updated quantity to " + newQuantity + " and committing transaction...");
    }
}
