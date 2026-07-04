package com.demo.javafeatures.collections;

import com.demo.javafeatures.Flashcard;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Demonstrates Modern Java Collections and Stream API additions.
 */
public class CollectionsFeaturesDemo {

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "COLL-1",
            "Collection Factory Methods",
            "Java 9",
            "What do List.of(), Set.of(), and Map.of() return, and how do they differ from normal lists?",
            "Introduced in Java 9, they provide a simple syntax to instantiate small, unmodifiable collections.\n\n" +
            "Key Characteristics:\n" +
            "  - They are completely unmodifiable (mutating operations throw UnsupportedOperationException).\n" +
            "  - They are null-hostile (throwing NullPointerException if you try to add a null element/key/value).\n" +
            "  - The iteration order for Set.of() and Map.of() is randomized/unspecified (encourages best practice).\n" +
            "  - Highly space-efficient internally compared to traditional collections.",
            """
            List<String> list = List.of("A", "B", "C");
            Set<Integer> set = Set.of(1, 2, 3);
            Map<String, Integer> map = Map.of("One", 1, "Two", 2);
            """,
            () -> {
                List<String> list = List.of("A", "B", "C");
                System.out.println("List.of: " + list);
                try {
                    list.add("D");
                } catch (UnsupportedOperationException e) {
                    System.out.println("   [Exception] Modifying List.of list failed: " + e.getClass().getSimpleName());
                }
                
                try {
                    List.of("A", null);
                } catch (NullPointerException e) {
                    System.out.println("   [Exception] Null element in List.of failed: " + e.getClass().getSimpleName());
                }
            }
        ));

        cards.add(new Flashcard(
            "COLL-2",
            "Unmodifiable Collection Copying & Collecting",
            "Java 10",
            "What is the difference between List.copyOf() and Collections.unmodifiableList()?",
            "Introduced in Java 10, these tools enable safe creation of immutable views or copies.\n\n" +
            "Key Differences:\n" +
            "  - Collections.unmodifiableList(list) returns a read-only WRAPPER view. If the source list changes, the view updates too.\n" +
            "  - List.copyOf(list) returns a true, separate UNMODIFIABLE COPY. Changing the source list does not affect the copy.\n" +
            "  - Collectors.toUnmodifiableList() aggregates streams directly into unmodifiable collections.",
            """
            List<String> original = new ArrayList<>(List.of("A", "B"));
            List<String> copy = List.copyOf(original);
            List<String> view = Collections.unmodifiableList(original);
            
            original.add("C");
            System.out.println(copy); // [A, B] (unaffected copy)
            System.out.println(view); // [A, B, C] (affected view!)
            """,
            () -> {
                List<String> original = new ArrayList<>(List.of("A", "B"));
                List<String> copy = List.copyOf(original);
                List<String> view = Collections.unmodifiableList(original);
                
                original.add("C");
                System.out.println("Original list: " + original);
                System.out.println("List.copyOf(original) (copy): " + copy);
                System.out.println("Collections.unmodifiableList(original) (view): " + view);
            }
        ));

        cards.add(new Flashcard(
            "COLL-3",
            "Stream & Optional API Additions",
            "Java 9 to 16",
            "How do takeWhile, dropWhile, Collectors.teeing, and Stream.toList() simplify streams?",
            "Streams have been enriched across multiple Java releases:\n" +
            "  - stream.takeWhile(predicate): Emits elements until the predicate first evaluates to false, then stops.\n" +
            "  - stream.dropWhile(predicate): Drops elements while the predicate is true, then emits the rest.\n" +
            "  - Stream.toList() (Java 16): Shorthand replacement for '.collect(Collectors.toList())'. Note: returns an unmodifiable list.\n" +
            "  - Collectors.teeing() (Java 12): Combines outputs of two collectors using a combining function.",
            """
            // takeWhile & dropWhile
            List<Integer> numbers = List.of(1, 2, 6, 3, 4);
            List<Integer> taken = numbers.stream().takeWhile(n -> n < 5).toList(); // [1, 2]
            
            // Collectors.teeing (Java 12)
            double average = Stream.of(10, 20, 30).collect(
                Collectors.teeing(
                    Collectors.summingDouble(Integer::doubleValue),
                    Collectors.counting(),
                    (sum, count) -> sum / count
                )
            );
            """,
            () -> {
                List<Integer> numbers = List.of(1, 2, 6, 3, 4);
                List<Integer> taken = numbers.stream().takeWhile(n -> n < 5).toList();
                List<Integer> dropped = numbers.stream().dropWhile(n -> n < 5).toList();
                
                System.out.println("takeWhile (n < 5) on [1, 2, 6, 3, 4]: " + taken);
                System.out.println("dropWhile (n < 5) on [1, 2, 6, 3, 4]: " + dropped);
                
                double average = Stream.of(10, 20, 30).collect(
                    Collectors.teeing(
                        Collectors.summingDouble(Integer::doubleValue),
                        Collectors.counting(),
                        (sum, count) -> sum / count
                    )
                );
                System.out.println("Collectors.teeing average of [10, 20, 30]: " + average);
            }
        ));

        cards.add(new Flashcard(
            "COLL-4",
            "Sequenced Collections",
            "Java 21",
            "What are Sequenced Collections and what problems do they solve?",
            "Before Java 21, interacting with ordered collections had fragmented APIs (e.g., list.get(0) vs. sortedSet.first() vs. deque.getFirst()).\n\n" +
            "Java 21 introduces three unified interfaces representing collections with a defined encounter order:\n" +
            "  - SequencedCollection\n" +
            "  - SequencedSet\n" +
            "  - SequencedMap\n" +
            "These provide common methods: getFirst(), getLast(), addFirst(e), addLast(e), removeFirst(), removeLast(), and reversed() (which returns a live reversed view).",
            """
            SequencedCollection<String> list = new ArrayList<>(List.of("A", "B", "C"));
            String first = list.getFirst(); // "A"
            String last = list.getLast();   // "C"
            SequencedCollection<String> reversed = list.reversed(); // [C, B, A] (live view)
            """,
            () -> {
                SequencedCollection<String> list = new ArrayList<>(List.of("A", "B", "C"));
                System.out.println("SequencedCollection: " + list);
                System.out.println("getFirst(): " + list.getFirst());
                System.out.println("getLast(): " + list.getLast());
                
                list.addFirst("Start");
                list.addLast("End");
                System.out.println("After addFirst() and addLast(): " + list);
                System.out.println("reversed(): " + list.reversed());
            }
        ));

        return cards;
    }
}
