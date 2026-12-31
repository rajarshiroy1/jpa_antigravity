import java.util.*;
import java.util.stream.Collectors;

public class CollectionsPlayGround {

    record Employee(
            int id,
            String name,
            String department,
            String city,
            int age,
            double salary,
            boolean active,
            List<String> skills
    ) {}

    public static List<Employee> getEmployees() {
        return List.of(
                new Employee(1,  "Alice",   "Engineering", "Bangalore", 29, 120_000, true,  List.of("Java", "Spring", "Kafka")),
                new Employee(2,  "Bob",     "Engineering", "Pune",      34, 145_000, true,  List.of("Java", "Docker", "Kubernetes")),
                new Employee(3,  "Charlie", "Engineering", "Bangalore", 25,  85_000, false, List.of("Python", "FastAPI")),
                new Employee(4,  "Diana",   "Sales",       "Mumbai",    31,  95_000, true,  List.of("CRM", "Negotiation")),
                new Employee(5,  "Evan",    "Sales",       "Delhi",     28,  80_000, true,  List.of("CRM", "Excel", "Pitching")),
                new Employee(6,  "Fiona",   "HR",          "Pune",      36,  75_000, true,  List.of("Recruiting", "Excel")),
                new Employee(7,  "George",  "Finance",     "Mumbai",    42, 130_000, true,  List.of("Accounting", "Excel", "SQL")),
                new Employee(8,  "Hannah",  "Engineering", "Delhi",     30, 115_000, true,  List.of("Java", "React", "AWS")),
                new Employee(9,  "Ian",     "Finance",     "Bangalore", 27,  90_000, false, List.of("SQL", "Tableau")),
                new Employee(10, "Julia",   "HR",          "Mumbai",    33,  88_000, true,  List.of("Recruiting", "Onboarding"))
        );
    }

    public static void main(String[] args) {
        List<Employee> employees = getEmployees();

        // Example 1: Filter active employees in Engineering, sorted by salary descending
        List<String> topEng = employees.stream()
                .filter(e -> e.active() && e.department().equals("Engineering"))
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .map(Employee::name)
                .toList();
        System.out.println("Active Engineers (by salary): " + topEng);

        // Example 2: Group employees by department
        Map<String, List<Employee>> byDept = employees.stream()
                .collect(Collectors.groupingBy(Employee::department));
        System.out.println("Count in Engineering: " + byDept.get("Engineering").size());

        // --- YOUR TURN TO PRACTICE BELOW ---
        // 1. Count employees per department: Map<String, Long>
        Map<String,Long> deptCount =employees.stream().collect(Collectors.groupingBy(Employee::department,Collectors.counting()));

        // 2. Average salary per department: Map<String, Double>
        Map<String,Double> deptCountAvg = employees.stream().
                collect(Collectors.groupingBy(Employee::department,Collectors.averagingDouble(Employee::salary)));

        // 3. Highest-paid employee in each department: Map<String, Optional<Employee>>
        Map<String, Optional<Employee>> maxEmployeeDept = employees.stream()
                .collect(Collectors.groupingBy(Employee::department,Collectors.maxBy(Comparator.comparing(Employee::salary))));
        // 4. Partition employees into active vs inactive: Map<Boolean, List<Employee>>
        Map<Boolean, List<Employee>> activeList= employees.stream().collect(Collectors.partitioningBy(x->x.active));

        // 5. Get all unique skills across the company, sorted alphabetically (hint: flatMap)

        List<String> skillsList = employees.stream().flatMap(x->x.skills.stream()).collect(Collectors.toUnmodifiableList());

        // 6. Find the 2nd highest salary in the company
            Double secondSalary = employees.stream().sorted(Comparator.comparing(Employee::salary)).skip(1).findFirst().get().salary;

        // 7. Group by city, then get just the list of names per city (hint: groupingBy + mapping)


        // 8. Join all Engineering names into a single comma-separated String

        List<String>enggNames = employees.stream().filter(x->x.department.equals("Engineering")).
                map(x->x.name).collect(Collectors.toUnmodifiableList());

        // 9. Create a Map<Integer, String> of id -> name (handle duplicate keys if any)


        // 10. Find the department with the highest total salary payout

    }
}