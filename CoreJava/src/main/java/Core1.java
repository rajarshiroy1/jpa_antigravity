import java.util.*;

public class Core1 {

    enum Phase {START , RUNNING , END };

    public static void main(String[] args){

        EnumSet<Phase> eSet = EnumSet.of(Phase.START,Phase.RUNNING);
        System.out.println(eSet);

        System.out.print("Hello World");

        EnumMap<Phase,String> phaseDescriptions= new EnumMap<>(Phase.class);
        phaseDescriptions.put(Phase.START,"Phase is Starting ");
        phaseDescriptions.put(Phase.RUNNING,"Phase is running ");

        System.out.println(phaseDescriptions);

        LinkedHashSet<String> sequencedSet = new LinkedHashSet<>();
        sequencedSet.add("Apple");
        sequencedSet.add("Banana");
        sequencedSet.add("Orange");

        System.out.println(sequencedSet.getFirst());
        System.out.println(sequencedSet.getLast());

        List<String> mutableList = new ArrayList<>(Arrays.asList("A","B"));
        List<String> shallowImmutableView =Collections.unmodifiableList(mutableList);
        mutableList.add("C");
        System.out.println("Shallow  immutable view " + shallowImmutableView);

        List<String> deepImmutable = List.of("A","B");
        deepImmutable.add("C");
        System.out.println("Deep immutable copy " + deepImmutable);
    }

}
