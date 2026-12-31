import java.util.*;

public class AllCollections {

    public static void main(String [] args){

        List<String> tasks = new ArrayList<String>();

        IO.println("ArrayList *****");


        tasks.add("Code");
        tasks.add("Test");
        tasks.add("Code"); //duplicates are allowed

        tasks.set(1,"Debug");

        IO.println("All: "+ tasks);
        IO.println("At index 2 :"+ tasks.get(2));

        tasks.set(2,"Review");
        IO.println(tasks);

        IO.println("First : "+ tasks.getFirst()+ " , Last : "+ tasks.getLast());

        LinkedList<String> linked = new LinkedList<>();

        linked.addFirst("A");
        linked.add("C");
        linked.addLast("B");

        IO.println(linked);

        linked.removeFirst();
        linked.removeLast();


        IO.println(linked);

        IO.println("Queue ****** ");

        Deque<String> queue = new ArrayDeque<>();
        queue.offer("One");
        queue.offer("Two");

        IO.println(queue);

        queue.poll();
        queue.poll();

        IO.println(queue);

        IO.println("Stack *****");

        Deque<String> stack = new ArrayDeque<>();
        stack.push("One");
        stack.push("Two");

        IO.println(stack);

        IO.println("Top -->  " + stack.peek());
        stack.pop();
        stack.pop();

        IO.println(stack);

        IO.println("Priority Queue ******");

        Queue<String> minHeap = new PriorityQueue<>();

        minHeap.offer("1");
        minHeap.offer("2");
        minHeap.offer("3");

        while(!minHeap.isEmpty()) {
            IO.println(minHeap.poll());

        }

        Queue<String>maxHeap = new PriorityQueue<>(Comparator.reverseOrder());

        maxHeap.offer("1");
        maxHeap.offer("2");
        maxHeap.offer("3");

        IO.println("Peek " + maxHeap.peek());

        while(!maxHeap.isEmpty()) {
            IO.println(maxHeap.poll());

        }
        Set<String> tags  = new HashSet<>();

        boolean result1= tags.add("Java");
        boolean result2 = tags.add("Python");
        boolean result3= tags.add("Java");

        tags.add(null);
        IO.println("Result 1 "+ result1 + "Result 2 "+ result2 + "Result 3 "+ result3) ;

        IO.println(tags.size());
        IO.println(tags.contains("Python"));

        enum Day {SUN, MON , TUE, WED, THU , FRI , SAT};

        EnumSet<Day> workDays = EnumSet.of(Day.MON,Day.TUE,Day.WED);
        IO.println("Initial declaration "+ workDays);

        workDays.add(Day.THU);
        workDays.add(Day.FRI);

        IO.println("Work week "+ workDays);
        EnumSet<Day> weekends = EnumSet.complementOf(workDays);
        IO.println("Weekends " + weekends);

        IO.println("LinkedHashSet ******");

        SequencedSet<String> linkedSet= new LinkedHashSet<>();
        linkedSet.add("A");
        linkedSet.add("B");
        linkedSet.add("Z");
        linkedSet.add("C");

        IO.println("LinkedHashSet " + linkedSet);
        IO.println("First and Last element " + linkedSet.getFirst()+ ", "+ linkedSet.getLast());
        IO.println("Reversed "+ linkedSet.reversed());
        Iterator it = linkedSet.iterator();
        while(it.hasNext()){
            IO.println(it.next());
        }
        IO.println("TreeSet **** ");

        NavigableSet<Integer> treeSet = new TreeSet();
        treeSet.add(30);
        treeSet.add(50);
        treeSet.add(70);
        treeSet.add(80);
        treeSet.add(90);
        treeSet.add(130);
        treeSet.add(10);

        IO.println("Higher than  30: " + treeSet.higher(30));
        IO.println("Lower than  30: " + treeSet.lower(30));
        IO.println("Floor than  30: " + treeSet.floor(30));
        IO.println("Ceiling than  30: " + treeSet.ceiling(30));
    }
}
