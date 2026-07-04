package com.demo.javafeatures.syntax;

import com.demo.javafeatures.Flashcard;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BinaryOperator;

/**
 * Demonstrates Java Language Syntax Enhancements introduced from Java 9 to Java 21.
 */
public class SyntaxFeaturesDemo {

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "SYNTAX-1",
            "Local-Variable Type Inference (var)",
            "Java 10 & 11",
            "What is 'var', how does it work, and what are its limitations?",
            "Introduced in Java 10, 'var' allows the compiler to infer the type of a local variable based on its initializer.\n" +
            "In Java 11, it was extended to lambda parameters to allow annotations (e.g., (@Nonnull var s) -> ...).\n\n" +
            "Interview Tips & Limitations:\n" +
            "  - ONLY for local variables with initializers (not fields, method parameters, or return types).\n" +
            "  - Cannot be initialized to null without a explicit cast.\n" +
            "  - It does NOT make Java dynamically typed; it is purely compile-time syntactic sugar, maintaining type safety.",
            """
            // Java 10 Local variable type inference
            var message = "Hello, Java!"; // inferred as String
            var list = List.of(1, 2, 3);  // inferred as List<Integer>
            
            // Java 11 Lambda parameters type inference
            BinaryOperator<String> concat = (var s1, var s2) -> s1 + s2;
            """,
            () -> {
                var message = "Hello, Java!";
                var list = List.of(1, 2, 3);
                BinaryOperator<String> concat = (var s1, var s2) -> s1 + s2;
                
                System.out.println("Inferred String value: " + message);
                System.out.println("Inferred List type: " + list.getClass().getSimpleName());
                System.out.println("Lambda concat result: " + concat.apply("Modern ", "Java"));
            }
        ));

        cards.add(new Flashcard(
            "SYNTAX-2",
            "Switch Expressions",
            "Java 14",
            "How do Switch Expressions differ from classic Switch Statements?",
            "Switch Expressions can return a value and be used in assignments.\n\n" +
            "Key Features:\n" +
            "  - Use '->' arrow syntax to prevent fall-through (no 'break' needed!).\n" +
            "  - Multiple case labels can be comma-separated.\n" +
            "  - Use the 'yield' keyword to return a value from a multi-line code block.\n" +
            "  - Must be exhaustive: all possible inputs must be covered (requires 'default' unless using sealed classes/enums).",
            """
            DayOfWeek day = DayOfWeek.SATURDAY;
            String typeOfDay = switch (day) {
                case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY -> "Weekday";
                case SATURDAY, SUNDAY -> {
                    System.out.println("Weekend mode activated!");
                    yield "Weekend"; // returns value from block
                }
            };
            """,
            () -> {
                java.time.DayOfWeek day = java.time.DayOfWeek.SATURDAY;
                String typeOfDay = switch (day) {
                    case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY -> "Weekday";
                    case SATURDAY, SUNDAY -> {
                        System.out.println("   [Exec] Logging inside switch block...");
                        yield "Weekend";
                    }
                };
                System.out.println("Switch expression returned: " + typeOfDay);
            }
        ));

        cards.add(new Flashcard(
            "SYNTAX-3",
            "Text Blocks",
            "Java 15",
            "What are Text Blocks and how do they handle indentation and escapes?",
            "Text Blocks are multi-line string literals enclosed in triple double quotes (\"\"\").\n\n" +
            "Key Features:\n" +
            "  - No need to escape double quotes or write explicit '\\n' characters.\n" +
            "  - The compiler automatically strips common leading whitespace (incidental indentation).\n" +
            "  - A backslash '\\' at the end of a line acts as a line joiner (prevents newline).",
            """
            String html = \"\"\"
                          <html>
                              <body>
                                  <h1>Hello, "Java"!</h1>
                              </body>
                          </html>
                          \"\"\";
            """,
            () -> {
                String html = """
                              <html>
                                  <body>
                                      <h1>Hello, "Java"!</h1>
                                  </body>
                              </html>
                              """;
                System.out.println("Rendered Text Block:\n" + html);
            }
        ));

        cards.add(new Flashcard(
            "SYNTAX-4",
            "Helpful NullPointerExceptions",
            "Java 14",
            "What are Helpful NullPointerExceptions and how do they improve debugging?",
            "The JVM analyzes bytecode instructions to pinpoint the exact reference that returned null.\n\n" +
            "Key Benefits:\n" +
            "  - No need to guess which variable was null in a chained call like 'person.address.city'.\n" +
            "  - Improves debugging speed without requiring a debugger or split lines.",
            """
            class Person { Address address; }
            class Address { String city; }
            
            Person person = new Person(); // address is null
            person.address.city.toLowerCase(); // Will print exact null location!
            """,
            () -> {
                class Address {
                    String city = null;
                }
                class Person {
                    Address address = null;
                }
                
                try {
                    Person p = new Person();
                    // This will throw a Helpful NPE pointing to p.address being null
                    p.address.city.toLowerCase();
                } catch (NullPointerException e) {
                    System.out.println("Caught NPE! Diagnostic message:");
                    System.out.println("   " + e.getMessage());
                }
            }
        ));

        return cards;
    }
}
