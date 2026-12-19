import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadLocalLeakDemo {

    public static final ThreadLocal<String>currentUser = new ThreadLocal<>();

    public static void main(String [] args) {
        ExecutorService pool = Executors.newFixedThreadPool(1);

        try {
            pool.submit(() -> {
                currentUser.set("Rajarshi - User 1");
                System.out.println("Current user " + currentUser.get());
                currentUser.remove();
            });
        } finally {

        }

        pool.submit(() -> {
            System.out.println("Current user " + currentUser.get());
        });


    }
}
