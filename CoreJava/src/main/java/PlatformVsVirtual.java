import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlatformVsVirtual {
    public static void main(String[] args) {
        int taskCount = 10_000;

        // 1. Platform Threads: Limited pool size (e.g., 200 threads)
        try (ExecutorService platformExecutor = Executors.newFixedThreadPool(200)) {
            long start = System.currentTimeMillis();
            for (int i = 0; i < taskCount; i++) {
                platformExecutor.submit(() -> {
                    try { Thread.sleep(1000); } catch (InterruptedException e) {}
                });
            }
            platformExecutor.shutdown();
            while (!platformExecutor.isTerminated()) {} // Wait manually
            System.out.println("Platform Threads took: " + (System.currentTimeMillis() - start) + "ms");
        }

        // 2. Virtual Threads: One per task
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            long start = System.currentTimeMillis();
            for (int i = 0; i < taskCount; i++) {
                virtualExecutor.submit(() -> {
                    try { Thread.sleep(1000); } catch (InterruptedException e) {}
                });
            }
            // try-with-resources automatically shuts down and waits
            System.out.println("Virtual Threads took: " + (System.currentTimeMillis() - start) + "ms");
        }
    }
}