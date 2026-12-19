import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class AtomicLongVsLongAdder {

    private static final int THREADS = 16;
    private static final int INCREMENTS_PER_THREAD = 1_000_000;

    public static void main(String[] args){

        try {
            testAtomicLong();
            testLongAdder();

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }



    }

    private static void testAtomicLong() throws InterruptedException {
        AtomicLong adder = new AtomicLong();
        ExecutorService service = Executors.newFixedThreadPool(THREADS);
        long start = System.currentTimeMillis();
        for(int i = 0;i < THREADS;i++) {
            service.submit(() -> {
                for(int j=0;j<INCREMENTS_PER_THREAD;j++) {
                    adder.incrementAndGet();
                }
            });
        }
        System.out.printf("AtomicLong -> Total: %d | Time: %d ms%n",
                adder.get(), System.currentTimeMillis() - start);
        service.shutdown();
        service.awaitTermination(5000, TimeUnit.SECONDS);


    }

    private static void testLongAdder() throws InterruptedException {
        LongAdder adder = new LongAdder();
        ExecutorService service = Executors.newFixedThreadPool(THREADS);
        long start = System.currentTimeMillis();
        for(int i = 0;i < THREADS;i++) {
            service.submit(() -> {
                for(int j=0;j<INCREMENTS_PER_THREAD;j++) {
                    adder.increment();
                }
            });
        }
        System.out.printf("LongAdder -> Total: %d | Time: %d ms%n",
                adder.sum(), System.currentTimeMillis() - start);

        service.shutdown();
        service.awaitTermination(5000, TimeUnit.SECONDS);


    }
}
