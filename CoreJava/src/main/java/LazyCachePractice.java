import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class LazyCachePractice {

    ConcurrentHashMap<String,String> cmap = new ConcurrentHashMap<>();
    AtomicInteger counter = new AtomicInteger();

    public String getOrLoad(String key){
        return cmap.computeIfAbsent(key, k-> {
            int val = counter.incrementAndGet();
            System.out.println("Thread is "+ Thread.currentThread().getName()+ " counter value = "+ val);
            return String.valueOf(counter.get());
        } );
    }
    public static void main(String[] args){

        String key = "5";
        int threads = 5;
        LazyCachePractice cache = new LazyCachePractice();

        CountDownLatch latch = new CountDownLatch(1);

        ExecutorService service = Executors.newFixedThreadPool(threads);

        for(int i = 0 ; i< threads; i++) {
            service.submit(() -> {
                try {
                    latch.await();
                    System.out.println("Thread : " + Thread.currentThread().getName()+ " value "+ cache.getOrLoad("user:42 "));
                } catch (Exception e) {
                    System.out.println("Exception ");
                }
            });
        }
        latch.countDown();
        service.shutdown();
    }
}
