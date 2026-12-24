import java.util.ArrayDeque;
import java.util.Deque;

public class DequeDemo {
    public static void main(String[] args) {

        // 1.Acting as a Queue (FIFO)
        Deque<String> queue = new ArrayDeque<>();
        queue.offerLast("First");
        queue.offerLast("Second");
        System.out.println("Queue poll: " + queue.pollFirst()); // Output: First

        // 2. Acting as a Stack (LIFO)
        Deque<String> stack = new ArrayDeque<>();
        stack.push("Bottom");
        stack.push("Top");
        System.out.println("Stack pop: " + stack.pop()); // Output: Top

        // 3.Dual-ended features (Work stealing / Palette processing)
        Deque<String> deck = new ArrayDeque<>();
        deck.offerLast("Task A");
        deck.offerFirst("Urgent Task B");
        System.out.println("Take from back: " + deck.pollLast());   // Output: Task A
        System.out.println("Take from front: " + deck.pollFirst()); // Output: Urgent Task B
    }
}
