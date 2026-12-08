import java.util.concurrent.CyclicBarrier;

public class SimpleCyclicBarrier {
    public static void main(String[] args) {
        // 3 threads must reach the barrier; optional action runs when all arrive
        CyclicBarrier barrier = new CyclicBarrier(3, () ->
                System.out.println("--- All workers reached checkpoint! Moving on ---\n")
        );

        for (int i = 1; i <= 3; i++) {
            final String worker = "Worker-" + i;
            new Thread(() -> {
                try {
                    System.out.println(worker + " finished Phase 1");
                    barrier.await(); // Waits until all 3 arrive

                    System.out.println(worker + " finished Phase 2");
                    barrier.await(); // Reuses the SAME barrier automatically!
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
}