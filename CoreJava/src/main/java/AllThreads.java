import java.util.concurrent.*;

class NewThread extends Thread{

    @Override
    public void run(){
            System.out.println("new thread ran");
    }
}

class MakeThread implements Runnable{

    @Override
    public void run() {
        System.out.println("new thread with runnable");
    }
}

public class AllThreads {

    public static void main(String [] args) throws InterruptedException, ExecutionException {

        NewThread nthread = new NewThread();
        nthread.start();
        nthread.join();
        System.out.println("All threads ");

        MakeThread make = new MakeThread();
        Thread t = new Thread(make);
        t.start();
        t.join();

        ExecutorService pool = Executors.newFixedThreadPool(2);

        Future<String> future = pool.submit(()-> {
            return "Hello World from Callable ";
        });// callable
        pool.execute(()-> {System.out.println("Hello world from Runnable ");
        }); //runnable
        CompletableFuture.supplyAsync(()-> processTask(),pool).thenAccept(x-> System.out.println(" Result "+ x ));
        CompletableFuture.supplyAsync(()-> processTask(),pool).thenRun(()-> {
            System.out.println(" Result Run " );
        });
        CompletableFuture.supplyAsync(()-> processTask(),pool).thenApply(x-> { return x+ " processed here ";
        });

        //blocking call for result
        String result = future.get();
        System.out.println(result);

        pool.shutdown();
    }

    private static String processTask(){
        return "processed";
    }
}
