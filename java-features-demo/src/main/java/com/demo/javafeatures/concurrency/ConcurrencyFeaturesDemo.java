package com.demo.javafeatures.concurrency;

import com.demo.javafeatures.Flashcard;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Demonstrates Modern Java Concurrency features (Virtual Threads).
 */
public class ConcurrencyFeaturesDemo {

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "CONC-1",
            "Virtual Threads",
            "Java 21",
            "What are Virtual Threads, and how do they differ from Platform (OS) Threads?",
            "Introduced in Java 21, Virtual Threads are JVM-managed, lightweight threads designed for high-throughput, blocking-heavy applications.\n\n" +
            "Key Interview Insights:\n" +
            "  - Platform Threads are 1:1 mapped to OS threads. They consume ~1MB of memory for the stack and are expensive to create.\n" +
            "  - Virtual Threads are M:N mapped. Millions can co-exist. They are extremely cheap (kilobytes of memory).\n" +
            "  - Carrier Threads: The JVM mounts virtual threads onto platform threads (carrier threads) to execute work.\n" +
            "  - Non-blocking I/O yield: When a virtual thread performs a blocking operation (network, database call, sleep), the JVM automatically unmounts it from the carrier thread, freeing the carrier thread for other virtual threads.",
            """
            // 1. Spawning a single virtual thread
            Thread.startVirtualThread(() -> System.out.println("Hello from virtual thread!"));
            
            // 2. Using the new virtual-thread-per-task executor
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                IntStream.range(0, 10_000).forEach(i -> {
                    executor.submit(() -> {
                        Thread.sleep(10); // yields carrier thread automatically
                        return i;
                    });
                });
            } // auto-close blocks until all tasks complete
            """,
            () -> {
                System.out.println("Starting virtual threads demonstration...");
                long startTime = System.currentTimeMillis();
                
                // Launch 5,000 tasks that block for 50ms each.
                // Using 5,000 traditional OS threads would be extremely heavy and could exhaust thread/memory limits.
                try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                    IntStream.range(0, 5000).forEach(i -> {
                        executor.submit(() -> {
                            try {
                                Thread.sleep(50); // Simulates blocking network/DB operations
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        });
                    });
                } // AutoCloseable executor ensures all tasks are done before proceeding
                
                long duration = System.currentTimeMillis() - startTime;
                System.out.println("Successfully executed 5,000 concurrent blocking tasks in " + duration + " ms!");
            }
        ));

        return cards;
    }
}
