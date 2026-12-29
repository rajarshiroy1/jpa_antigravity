import java.util.concurrent.*;

public class SubtaskCompletion {


    public static void main(String [] args) throws InterruptedException, ExecutionException {

        CountDownLatch latch = new CountDownLatch(3);

        ExecutorService service = Executors.newFixedThreadPool(10);

        Callable<String> call1 = ()-> {
            try {
                return "Task 1";
            }finally{
                latch.countDown();
            }
        };
        Callable<String> call2 = ()-> {
            try {
                return "Task 2";
            }finally{
                latch.countDown();
            }
        };
        Callable<String> call3 = ()-> {
            try {
                return "Task 3";
            }finally{
                latch.countDown();
            }
        };
        Future<String> result1= service.submit(call1);
        Future<String> result2= service.submit(call2);
        Future<String> result3= service.submit(call3);

        latch.await();

        System.out.println(result1.get());
        System.out.println(result2.get());
        System.out.println(result3.get());

        System.out.println("All subtasks completed ");
        service.shutdown();
    }
}
