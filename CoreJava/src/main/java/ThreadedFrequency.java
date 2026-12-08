
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ThreadedFrequency {

    public static void main(String [] args) throws InterruptedException {

        ExecutorService ex = Executors.newFixedThreadPool(10);
        ConcurrentHashMap<String,Integer> freq= new ConcurrentHashMap<>();

        String text = "Java is fast Java is reliable and java is everywhere! Code in Java test in JAVA and deploy code fast ";
        text = text.toUpperCase();

        List<String> words = Arrays.stream(text.split(" ")).collect(Collectors.toList());
        System.out.println(words);
        for(int i = 0 ;i<words.size();i++){
            int finalI = i;
            ex.submit(()-> {
                String word = words.get(finalI);
                //freq.put(word,(freq.get(word)==null ? 1 : freq.get(word)+1)); // not safe for multi threaded
                freq.merge(word,1,Integer::sum);
            });
            //freq.merge
        }
        ex.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(freq);

        ex.shutdown();
    }
}
