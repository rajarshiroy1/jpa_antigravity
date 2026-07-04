package com.hibernate.jpa;

import com.hibernate.jpa.entity.InventoryItem;
import com.hibernate.jpa.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

// @Component
public class LockingDemoRunner implements CommandLineRunner {

    @Autowired
    private InventoryService inventoryService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n============================================================");
        System.out.println("     STARTING OPTIMISTIC & PESSIMISTIC LOCKING DEMO");
        System.out.println("============================================================\n");

        runOptimisticLockingDemo();
        
        System.out.println("\n------------------------------------------------------------\n");
        
        runPessimisticLockingDemo();

        System.out.println("\n============================================================");
        System.out.println("     FINISHED OPTIMISTIC & PESSIMISTIC LOCKING DEMO");
        System.out.println("============================================================\n");
    }

    private void runOptimisticLockingDemo() {
        System.out.println(">>> 1. DEMONSTRATING OPTIMISTIC LOCKING <<<");
        System.out.println("------------------------------------------");
        
        // Seed initial data
        Long itemId = 1L;
        inventoryService.resetItem(itemId, "Premium Laptop", 10);
        System.out.println("[DB Seed] Created inventory item 'Premium Laptop' with quantity: 10, initial Version: 0");

        // Simulate Client 1 and Client 2 loading the same item concurrently
        System.out.println("[Client 1] Fetching item (Tx 1)...");
        InventoryItem client1Item = inventoryService.getItem(itemId);
        System.out.println("[Client 1] Loaded quantity: " + client1Item.getQuantity() + ", Version: " + client1Item.getVersion());

        System.out.println("[Client 2] Fetching item (Tx 2)...");
        InventoryItem client2Item = inventoryService.getItem(itemId);
        System.out.println("[Client 2] Loaded quantity: " + client2Item.getQuantity() + ", Version: " + client2Item.getVersion());

        // Client 1 updates quantity first
        System.out.println("[Client 1] Modifying quantity to 9 (selling 1 laptop)...");
        client1Item.setQuantity(9);
        System.out.println("[Client 1] Saving item (Tx 1)...");
        inventoryService.saveItem(client1Item);
        System.out.println("[Client 1] Save successful! DB version is updated to 1.");

        // Client 2 attempts to update the item with the stale in-memory version (0)
        System.out.println("[Client 2] Modifying quantity to 8 (selling 2 laptops with version 0)...");
        client2Item.setQuantity(8);
        
        try {
            System.out.println("[Client 2] Saving item (Tx 2)...");
            inventoryService.saveItem(client2Item);
            System.out.println("[Client 2] Save successful! (This should not happen)");
        } catch (ObjectOptimisticLockingFailureException e) {
            System.out.println("\n[FAIL] ObjectOptimisticLockingFailureException caught successfully!");
            System.out.println("       Reason: Client 2 tried to update the row with version " + client2Item.getVersion() 
                    + ", but the database version was already incremented to " 
                    + inventoryService.getItem(itemId).getVersion() + " by Client 1.");
            System.out.println("       Explanation: JPA's @Version protection prevented the lost update anomaly!");
        }
    }

    private void runPessimisticLockingDemo() throws InterruptedException {
        System.out.println(">>> 2. DEMONSTRATING PESSIMISTIC LOCKING <<<");
        System.out.println("-------------------------------------------");

        // Seed/Reset data
        Long itemId = 1L;
        inventoryService.resetItem(itemId, "Premium Laptop", 10);
        System.out.println("[DB Seed] Reset inventory item 'Premium Laptop' with quantity: 10");

        // We will spawn two concurrent threads to simulate two users updating the same database row.
        
        // Thread A will lock the row, sleep for 3 seconds simulating work, then update it.
        Thread threadA = new Thread(() -> {
            try {
                inventoryService.updateWithPessimisticLockAndDelay(itemId, 9, 3000, "Thread-A");
            } catch (Exception e) {
                System.out.println("[Thread-A] Error: " + e.getMessage());
            }
        });

        // Thread B starts slightly later and tries to lock/update the same row immediately.
        Thread threadB = new Thread(() -> {
            try {
                // Let Thread A start and acquire the lock first
                Thread.sleep(500); 
                inventoryService.updateWithPessimisticLockAndDelay(itemId, 5, 0, "Thread-B");
            } catch (Exception e) {
                System.out.println("[Thread-B] Error: " + e.getMessage());
            }
        });

        System.out.println("[Main] Starting Thread-A (holds lock for 3s)...");
        threadA.start();
        
        System.out.println("[Main] Starting Thread-B (attempts to read/write concurrently)...");
        threadB.start();

        // Wait for both threads to finish
        threadA.join();
        threadB.join();

        // Check the final state
        InventoryItem finalItem = inventoryService.getItem(itemId);
        System.out.println("\n[DB Final State] Inventory Quantity: " + finalItem.getQuantity() + " (Version: " + finalItem.getVersion() + ")");
        
        System.out.println("\n============================================================");
        System.out.println("        INTERVIEW CONCEPT SUMMARY: CONCURRENCY LOCKING");
        System.out.println("============================================================");
        System.out.println("1. OPTIMISTIC LOCKING:");
        System.out.println("   - Concept: Uses an @Version column. No database-level locks are held.");
        System.out.println("   - Behavior: When updating, Hibernate generates a query like:");
        System.out.println("       UPDATE inventory_item SET quantity = ?, version = version + 1 ");
        System.out.println("       WHERE id = ? AND version = <expected_version>");
        System.out.println("   - If the database row version was already updated by another thread,");
        System.out.println("     zero rows are modified. Hibernate detects this and throws");
        System.out.println("     ObjectOptimisticLockingFailureException.");
        System.out.println("   - Best For: Read-heavy systems where write conflicts are rare.");
        System.out.println("     Highly scalable since it doesn't tie up database resources.");
        System.out.println("");
        System.out.println("2. PESSIMISTIC LOCKING:");
        System.out.println("   - Concept: Locks the record at the database level when read.");
        System.out.println("   - In Enterprise DBs (PostgreSQL, MySQL, Oracle):");
        System.out.println("       - findByIdWithPessimisticLock issues 'SELECT ... FOR UPDATE'.");
        System.out.println("       - Thread-B's select query would block at the database level");
        System.out.println("         until Thread-A commits (releases the row-level lock).");
        System.out.println("       - Thread-B would then read the updated value (9) and safely write 5.");
        System.out.println("   - In Lightweight DBs (SQLite):");
        System.out.println("       - SQLite does NOT support row-level locking ('SELECT ... FOR UPDATE' is ignored).");
        System.out.println("       - Thus, Thread-B reads the row without blocking.");
        System.out.println("       - However, SQLite uses a database-level lock during write transactions.");
        System.out.println("         When Thread-A woke up and tried to write, SQLite threw");
        System.out.println("         '[SQLITE_BUSY] database is locked', preventing dirty writes.");
        System.out.println("   - Best For: Write-heavy systems with high conflict rates, where");
        System.out.println("     failing transactions is too expensive and blocking is preferred.");
        System.out.println("============================================================\n");
    }
}
