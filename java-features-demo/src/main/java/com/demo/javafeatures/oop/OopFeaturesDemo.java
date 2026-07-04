package com.demo.javafeatures.oop;

import com.demo.javafeatures.Flashcard;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates Modern Java Object-Oriented Programming (OOP) additions.
 */
public class OopFeaturesDemo {

    // Helper records for demo
    public record Point(int x, int y) {}
    public record ColoredPoint(Point point, String color) {}

    // Sealed interface demo
    public sealed interface Shape permits Circle, Rectangle {}
    
    public static final class Circle implements Shape {
        private final double radius;
        public Circle(double radius) { this.radius = radius; }
        public double radius() { return radius; }
    }
    
    public static final class Rectangle implements Shape {
        private final double width, height;
        public Rectangle(double width, double height) {
            this.width = width;
            this.height = height;
        }
        public double width() { return width; }
        public double height() { return height; }
    }

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "OOP-1",
            "Pattern Matching for instanceof",
            "Java 16",
            "How does Pattern Matching for instanceof simplify code and prevent casting errors?",
            "It combines the type test and type casting into a single atomic operation.\n\n" +
            "Key Features:\n" +
            "  - If the type check succeeds, a pattern variable (e.g., 's') is declared and automatically cast.\n" +
            "  - The scope of the pattern variable is restricted to where the type is guaranteed to be true.\n" +
            "  - Eliminates boilerplate code and prevents class cast runtime exceptions.",
            """
            Object obj = "Hello, Pattern Matching!";
            if (obj instanceof String s) {
                // 's' is automatically cast to String and in scope here
                System.out.println("String length: " + s.length());
            }
            """,
            () -> {
                Object obj = "Hello, Pattern Matching!";
                if (obj instanceof String s) {
                    System.out.println("Object is a String: \"" + s + "\"");
                    System.out.println("Length (accessed without explicit cast): " + s.length());
                }
            }
        ));

        cards.add(new Flashcard(
            "OOP-2",
            "Records",
            "Java 16",
            "What is a Record, and what does the compiler generate for it?",
            "Records are immutable data carriers that dramatically reduce boilerplate code.\n\n" +
            "The compiler automatically generates:\n" +
            "  - Private final fields for all record components.\n" +
            "  - A public constructor (canonical constructor).\n" +
            "  - Component accessor methods (e.g., 'user.name()' instead of 'user.getName()').\n" +
            "  - Implementations of 'equals()', 'hashCode()', and 'toString()'.\n" +
            "  - Compact constructors (e.g., 'public User { ... }') can be used for input validation.",
            """
            public record User(String name, int age) {
                // Compact constructor for validation
                public User {
                    if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
                }
            }
            User user = new User("Alice", 30);
            System.out.println(user.name()); // Accessor
            System.out.println(user); // toString() is auto-generated
            """,
            () -> {
                record User(String name, int age) {
                    public User {
                        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
                    }
                }
                User user = new User("Alice", 30);
                System.out.println("User accessor name(): " + user.name());
                System.out.println("User toString(): " + user);
                try {
                    new User("Bob", -5);
                } catch (IllegalArgumentException e) {
                    System.out.println("Successfully caught validation exception: " + e.getMessage());
                }
            }
        ));

        cards.add(new Flashcard(
            "OOP-3",
            "Sealed Classes and Interfaces",
            "Java 17",
            "What are Sealed Classes/Interfaces, and what subclasses can extend them?",
            "Sealed classes/interfaces let you restrict which other classes can extend or implement them.\n\n" +
            "Rules for Subclasses:\n" +
            "  - Must be in the same package (or module) as the sealed superclass.\n" +
            "  - Must explicitly declare as 'final' (cannot be subclassed further),\n" +
            "    'sealed' (permits specific subclasses), or 'non-sealed' (re-opens hierarchy to any subclass).\n" +
            "  - Allows compiler exhaustiveness checks in switch expressions (no 'default' branch needed!).",
            """
            public sealed interface Shape permits Circle, Rectangle {}
            public final class Circle implements Shape { ... }
            public final class Rectangle implements Shape { ... }
            """,
            () -> {
                Shape shape = new Circle(5.0);
                System.out.println("Created a Circle implementing Shape. Shape is sealed to Circle and Rectangle.");
                System.out.println("Circle class modifiers: " + Circle.class.toGenericString());
            }
        ));

        cards.add(new Flashcard(
            "OOP-4",
            "Pattern Matching for switch",
            "Java 21",
            "What are the benefits of switching on types and how do Guard Clauses work?",
            "You can switch on the type of an object rather than just constant values.\n\n" +
            "Key Features:\n" +
            "  - Binds a pattern variable to the type if the match succeeds.\n" +
            "  - Uses the 'when' keyword to apply guard clauses (boolean conditions).\n" +
            "  - Supports null handling explicitly ('case null -> ...').\n" +
            "  - Compile-time checking ensures all possible cases are handled.",
            """
            Object obj = "Long String";
            String result = switch (obj) {
                case Integer i -> "An Integer: " + i;
                case String s when s.length() > 5 -> "A long String: " + s;
                case String s -> "A short String: " + s;
                case null -> "It's null!";
                default -> "Unknown type";
            };
            """,
            () -> {
                Object longStr = "This is a long string";
                Object shortStr = "short";
                Object number = 100;
                
                for (Object o : List.of(longStr, shortStr, number)) {
                    String result = switch (o) {
                        case Integer i -> "  - Integer value: " + i;
                        case String s when s.length() > 5 -> "  - Long String: \"" + s + "\"";
                        case String s -> "  - Short String: \"" + s + "\"";
                        default -> "  - Unknown type";
                    };
                    System.out.println(result);
                }
            }
        ));

        cards.add(new Flashcard(
            "OOP-5",
            "Record Patterns (Destructuring)",
            "Java 21",
            "What is a Record Pattern and how does it destructure data?",
            "Record Patterns allow you to deconstruct record instances directly in pattern match contexts.\n\n" +
            "Key Benefits:\n" +
            "  - Eliminates calls to component accessors (like point.x()).\n" +
            "  - Supports nested record destructuring for cleaner hierarchical object querying.",
            """
            // Inner Point and ColoredPoint records
            if (obj instanceof ColoredPoint(Point(int x, int y), String color)) {
                System.out.printf("X: %d, Y: %d, Color: %s%n", x, y, color);
            }
            """,
            () -> {
                Point p = new Point(10, 20);
                ColoredPoint cp = new ColoredPoint(p, "Crimson");
                Object obj = cp;
                
                if (obj instanceof ColoredPoint(Point(int x, int y), String color)) {
                    System.out.printf("Directly destructured: X = %d, Y = %d, Color = %s%n", x, y, color);
                }
            }
        ));

        return cards;
    }
}
