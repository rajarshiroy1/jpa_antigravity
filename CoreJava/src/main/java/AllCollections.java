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

    }
}
