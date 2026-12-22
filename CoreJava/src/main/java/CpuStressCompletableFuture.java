import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class CpuStressCompletableFuture {

    public static void main(String[] args) {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Logical processors detected: " + cores);
        System.out.println("Open Task Manager -> Performance -> CPU (Right-click graph -> Change graph to -> Logical processors)");

        // 1. Create a pool with 1 thread per logical processor
        ExecutorService executor = Executors.newFixedThreadPool(cores);

        try {
            // 2. Launch 16 parallel CPU-bound CompletableFutures
            List<CompletableFuture<Double>> futures = IntStream.range(0, cores)
                    .mapToObj(workerId -> CompletableFuture.supplyAsync(() -> burnCpu(workerId, 10), executor))
                    .toList();

            // 3. Combine all 16 futures into one and wait for all to complete
            CompletableFuture<Void> allDone = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );

            allDone.join();
            System.out.println("All " + cores + " workers finished!");
        } finally {
            executor.shutdown();
        }
    }

    private static double burnCpu(int workerId, int seconds) {
        System.out.println("Worker-" + workerId + " started on " + Thread.currentThread().getName());
        long endTime = System.nanoTime() + seconds * 1_000_000_000L;
        double dummy = 0;

        // Tight math loop so the CPU stays busy (not sleeping)
        while (System.nanoTime() < endTime) {
            dummy += Math.sqrt(Math.sin(dummy) + 2.0);
        }
        return dummy;
    }
}