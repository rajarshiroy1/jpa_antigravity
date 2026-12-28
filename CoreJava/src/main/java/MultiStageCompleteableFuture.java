import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MultiStageCompleteableFuture {

    public static void main(String[] args) throws ExecutionException, InterruptedException {

        ExecutorService ex = Executors.newCachedThreadPool();

        CompletableFuture<String> flight= CompletableFuture.supplyAsync(()-> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "Flight";
        }, ex);
        CompletableFuture<String> hotel = CompletableFuture.supplyAsync(()->{
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
                return "Hotel";
        },ex);

        CompletableFuture<String> weatherFuture = CompletableFuture.supplyAsync(()-> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            Random random = new Random();
            if(random.nextDouble()<0.5) {
                throw new RuntimeException();
            }
            return "Weather";
        }, ex );

        long startMs= System.currentTimeMillis();

        flight.thenCombine(hotel,(x,y)->x.concat(y)).
               thenCombine(weatherFuture.exceptionally(x->{
                   System.out.println("Weather failed ");
                   return "Weather error";
               }),(x,y)->x.concat(y)).thenAccept(x->{System.out.println(x);});
        long endMs= System.currentTimeMillis();


        //System.out.println("Result of completeable combinations:  " + result + " time taken "+ (endMs-startMs));
       ex.shutdown();

    }
}
