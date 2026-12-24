import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitedAPICaller {

    static Semaphore counting= new Semaphore(3);
    static AtomicInteger lockAcquired = new AtomicInteger(0);
    static AtomicInteger lockDenied = new AtomicInteger(0);

    public static void callAPI() throws InterruptedException {

        IO.println("Calling API ");
        if(counting.tryAcquire(500, TimeUnit.MILLISECONDS)) {
            try {
                int count = lockAcquired.incrementAndGet();
                IO.println("Called API , lock acquired " + count);
                Thread.sleep(700);


                IO.println("Queue length " + counting.getQueueLength());
            } finally {
                counting.release();
                IO.println("Lock released ");
            }
                }else{
                int count = lockDenied.incrementAndGet();   
                System.out.println("Lock denied " + count);
            }
    }
    public static void main(String [] args) throws InterruptedException{
        
        ExecutorService pool = Executors.newCachedThreadPool();

        for(int i = 0 ;i<100; i++ ) {
            pool.submit(() -> {
                try {
                    callAPI();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        pool.shutdown();
    }

}
