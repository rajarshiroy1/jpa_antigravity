package com.demo.javafeatures.collections;

import com.demo.javafeatures.Flashcard;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Deep dive into advanced Java Streams and Collectors, focusing on grouping,
 * partitioning, downstream collectors, and mapping. Perfect for coding interviews.
 */
public class StreamsDeepDiveDemo {

    // Common data structures for the demonstration
    public record Employee(String name, String department, double salary, int age) {}

    public static final List<Employee> EMPLOYEES = List.of(
        new Employee("Alice", "Engineering", 120000, 28),
        new Employee("Bob", "Engineering", 95000, 32),
        new Employee("Charlie", "HR", 80000, 45),
        new Employee("Diana", "HR", 85000, 26),
        new Employee("Evan", "Marketing", 90000, 30),
        new Employee("Fiona", "Marketing", 110000, 35),
        new Employee("George", "Engineering", 130000, 42)
    );

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "STREAM-1",
            "Basic groupingBy & Classification",
            "Java 8+",
            "How do you perform basic grouping on custom properties or custom classification logic?",
            "The basic 'Collectors.groupingBy(classifier)' groups stream elements into a Map where keys are the classifier results and values are Lists of matching elements.\n\n" +
            "Key Interview Insights:\n" +
            "  - The output type is Map<K, List<T>>.\n" +
            "  - You can group by a simple getter (e.g. Employee::department) or write custom classification logic (e.g. classifying into age ranges like Junior/Senior).",
            """
            // 1. Grouping by department
            Map<String, List<Employee>> byDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::department));

            // 2. Custom grouping (e.g. by age category)
            Map<String, List<Employee>> byAgeGroup = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(emp -> emp.age() >= 35 ? "Senior" : "Junior"));
            """,
            () -> {
                System.out.println("1. Grouping Employees by Department:");
                Map<String, List<Employee>> byDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(Employee::department));
                
                byDept.forEach((dept, list) -> {
                    System.out.printf("   Department: %-12s | Count: %d | Names: %s%n", 
                        dept, list.size(), list.stream().map(Employee::name).toList());
                });

                System.out.println("\n2. Grouping by Age Classification (>=35 is Senior, <35 is Junior):");
                Map<String, List<Employee>> byAgeGroup = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(emp -> emp.age() >= 35 ? "Senior" : "Junior"));
                
                byAgeGroup.forEach((group, list) -> {
                    System.out.printf("   Group: %-6s | Names: %s%n", 
                        group, list.stream().map(e -> e.name() + "(" + e.age() + ")").toList());
                });
            }
        ));

        cards.add(new Flashcard(
            "STREAM-2",
            "Grouping with Downstream Aggregations",
            "Java 8+",
            "How do you calculate counts, sums, or averages within groups using groupingBy?",
            "You can supply a downstream collector as a second parameter to 'groupingBy'. Instead of collecting matching elements into a list, it reduces them using the specified downstream collector.\n\n" +
            "Common Downstream Collectors:\n" +
            "  - 'Collectors.counting()': Counts elements in each group.\n" +
            "  - 'Collectors.summingDouble(mapper)': Sums numerical properties.\n" +
            "  - 'Collectors.averagingDouble(mapper)': Calculates averages.",
            """
            // 1. Count employees in each department
            Map<String, Long> countByDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));

            // 2. Total salary expense per department
            Map<String, Double> totalSalaryByDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.summingDouble(Employee::salary)));
            """,
            () -> {
                System.out.println("1. Employee Count by Department:");
                Map<String, Long> countByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));
                System.out.println("   " + countByDept);

                System.out.println("\n2. Total Salary & Average Age by Department:");
                Map<String, Double> totalSalaryByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(Employee::department, Collectors.summingDouble(Employee::salary)));
                Map<String, Double> avgAgeByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(Employee::department, Collectors.averagingDouble(Employee::age)));
                
                totalSalaryByDept.forEach((dept, total) -> {
                    System.out.printf("   %-12s | Total Salary: $%,.2f | Average Age: %.1f years%n", 
                        dept, total, avgAgeByDept.get(dept));
                });
            }
        ));

        cards.add(new Flashcard(
            "STREAM-3",
            "Mapping and Filtering Downstream",
            "Java 8 & 9",
            "How do Collectors.mapping and Collectors.filtering allow you to shape values within groups?",
            "Downstream collectors can map or filter values before applying final storage.\n\n" +
            "Key Downstream Collectors:\n" +
            "  - 'Collectors.mapping(mapper, downstream)': Extracts/transforms a field from the group elements (e.g. names) before collecting them.\n" +
            "  - 'Collectors.filtering(predicate, downstream)' (Java 9): Filters elements *during* the grouping process. Unlike pre-filtering the main stream, downstream filtering preserves departments with 0 matching elements (they get mapped to empty collections instead of being omitted entirely).",
            """
            // 1. Group by department, collect only employee names to a Set
            Map<String, Set<String>> namesByDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                    Employee::department,
                    Collectors.mapping(Employee::name, Collectors.toSet())
                ));

            // 2. Group by department, filter employees earning > 100k downstream (Java 9)
            Map<String, List<Employee>> highEarnersByDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                    Employee::department,
                    Collectors.filtering(e -> e.salary() > 100000, Collectors.toList())
                ));
            """,
            () -> {
                System.out.println("1. Mapping to sets of names per department:");
                Map<String, Set<String>> namesByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.mapping(Employee::name, Collectors.toSet())
                    ));
                System.out.println("   " + namesByDept);

                System.out.println("\n2. Downstream Filtering (salary > 100,000):");
                // Notice that HR is kept in the map with an empty list, whereas a normal stream filter would have removed HR completely
                Map<String, List<Employee>> highEarnersByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.filtering(e -> e.salary() > 100000, Collectors.toList())
                    ));
                highEarnersByDept.forEach((dept, list) -> {
                    System.out.printf("   Department: %-12s | High Earners: %s%n", 
                        dept, list.stream().map(Employee::name).toList());
                });
            }
        ));

        cards.add(new Flashcard(
            "STREAM-4",
            "Partitioning By",
            "Java 8+",
            "What is partitioningBy and when should it be used instead of groupingBy?",
            "'Collectors.partitioningBy(predicate)' splits a stream into two groups based on a boolean condition.\n\n" +
            "Key Interview Insights:\n" +
            "  - The output type is always Map<Boolean, List<T>>.\n" +
            "  - It is highly optimized and faster than groupingBy because it only handles binary branches (true/false).\n" +
            "  - You can also chain a downstream collector inside partitioningBy.",
            """
            // Partition employees into high earners (>100k) and others
            Map<Boolean, List<Employee>> partitionedBySalary = EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(emp -> emp.salary() > 100000));
                
            List<Employee> highEarners = partitionedBySalary.get(true);
            List<Employee> lowerEarners = partitionedBySalary.get(false);
            """,
            () -> {
                Map<Boolean, List<Employee>> partitionedBySalary = EMPLOYEES.stream()
                    .collect(Collectors.partitioningBy(emp -> emp.salary() > 100000));
                
                System.out.println("Partitioned by Salary > $100,000:");
                System.out.println("   High Earners (true):  " + 
                    partitionedBySalary.get(true).stream().map(e -> e.name() + "($" + e.salary() + ")").toList());
                System.out.println("   Lower Earners (false): " + 
                    partitionedBySalary.get(false).stream().map(e -> e.name() + "($" + e.salary() + ")").toList());
            }
        ));

        cards.add(new Flashcard(
            "STREAM-5",
            "Complex Downstream Reductions (Max/Min)",
            "Java 8+",
            "How do you retrieve the highest-paid employee per department without getting Optionals in your map values?",
            "By default, 'Collectors.maxBy(comparator)' returns an 'Optional<T>', leading to a map of type 'Map<K, Optional<T>>'.\n\n" +
            "To clean this up, use 'Collectors.collectingAndThen(downstreamCollector, finisher)'. It performs the collection and then applies a transformer function (like 'Optional::get' or a default fallback) on the result.",
            """
            // Find highest-paid employee per department, returning Map<String, Employee>
            Map<String, Employee> topPaidByDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                    Employee::department,
                    Collectors.collectingAndThen(
                        Collectors.maxBy(Comparator.comparingDouble(Employee::salary)),
                        Optional::get // Safe to call get() because groupingBy will only process groups that have elements
                    )
                ));
            """,
            () -> {
                System.out.println("Highest Paid Employee per Department:");
                Map<String, Employee> topPaidByDept = EMPLOYEES.stream()
                    .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.collectingAndThen(
                            Collectors.maxBy(Comparator.comparingDouble(Employee::salary)),
                            Optional::orElseThrow // Finisher extracting Employee from Optional
                        )
                    ));
                
                topPaidByDept.forEach((dept, emp) -> {
                    System.out.printf("   Department: %-12s | Top Earner: %s (Salary: $%,.2f)%n", 
                        dept, emp.name(), emp.salary());
                });
            }
        ));

        return cards;
    }
}
