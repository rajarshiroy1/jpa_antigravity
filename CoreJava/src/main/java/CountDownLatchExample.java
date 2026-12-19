import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class CountDownLatchExample {

    private static void processStep(String name, long waitTime, CountDownLatch latch) {
        System.out.println("Performing "+ name + ": Waited "+ waitTime);
        try {
            Thread.sleep(waitTime);
        }catch(InterruptedException ex){
            Thread.currentThread().interrupt();
        }finally{
            latch.countDown();
        }
    }

    public static void main(String[] args) throws InterruptedException{
        CountDownLatch latch = new CountDownLatch(3);
        ExecutorService ex = Executors.newCachedThreadPool();


        ex.submit(()-> {
                    processStep("Db Connection Pool ", 100, latch);
                });
        ex.submit(()-> {
            processStep("Loading files ", 300, latch);
        });
        ex.submit(()-> {
            processStep("Self checks ", 500, latch);
        });

        boolean allDone = latch.await(5,TimeUnit.SECONDS);

        if(allDone){
            System.out.println("All subtasks completed " + latch.getCount());
        }else{
            System.out.println("Timed out waiting for subtasks");
        }

        ex.shutdown();
    }
}
