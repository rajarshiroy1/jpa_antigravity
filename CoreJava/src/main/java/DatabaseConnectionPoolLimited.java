import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

class DBConnections{

    private static AtomicInteger connCount =new AtomicInteger(0);
    public void connect() throws InterruptedException {
        connCount.incrementAndGet();
        Thread.sleep(2000);
        System.out.println("Database Connection count "+ connCount);
    }

    public void release(){
        connCount.decrementAndGet();
        System.out.println("Database connection released "+ connCount);
    }
}


public class DatabaseConnectionPoolLimited {

    public static void main(String[] args) throws InterruptedException {
        Semaphore counting= new Semaphore(5);
        DBConnections conn = new DBConnections();

        ExecutorService pool = Executors.newFixedThreadPool(10);

        for(int i = 0;i<100;i++) {

                Runnable task = () -> {
                    boolean check= false;
                    try {
                        check= counting.tryAcquire(1, TimeUnit.SECONDS);
                        if(check) {
                            conn.connect();
                        }

                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }finally{
                        if(check){
                            conn.release();
                            counting.release();
                        }
                    }
                };
                pool.submit(task);

        }
        pool.shutdown();
    }
}
