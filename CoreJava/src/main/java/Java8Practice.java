package com.core.java;

import java.util.*;
import java.util.function.Function;
import java.util.stream.*;

public class Java8Practice {

    public static class Student {
        private final int id;
        private final String name;
        private final int age;
        private final String gender;
        private final String department;
        private final double gpa;
        private final List<String> courses;

        public Student(int id, String name, int age, String gender, String department, double gpa, List<String> courses) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.department = department;
            this.gpa = gpa;
            this.courses = courses;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getGender() { return gender; }
        public String getDepartment() { return department; }
        public double getGpa() { return gpa; }
        public List<String> getCourses() { return courses; }

        @Override
        public String toString() {
            return String.format("%s (ID:%d, Age:%d , %s, GPA:%.2f)", name, id, age, department, gpa);
        }
    }

    public static List<Student> getStudents() {
        return Arrays.asList(
                new Student(1, "Alice", 21, "Female", "Computer Science", 3.85, Arrays.asList("Algorithms", "Databases", "AI")),
                new Student(2, "Bob", 23, "Male", "Electrical", 3.10, Arrays.asList("Circuits", "Signals", "Math")),
                new Student(3, "Charlie", 20, "Male", "Computer Science", 3.90, Arrays.asList("Databases", "Operating Systems")),
                new Student(4, "Diana", 22, "Female", "Mechanical", 3.45, Arrays.asList("Thermodynamics", "Statics")),
                new Student(5, "Evan", 19, "Male", "Computer Science", 2.80, Arrays.asList("Algorithms", "Java")),
                new Student(6, "Fiona", 24, "Female", "Electrical", 3.75, Arrays.asList("Circuits", "Power Systems", "Control Systems")),
                new Student(7, "George", 21, "Male", "Mechanical", 3.00, Arrays.asList("Statics", "Dynamics")),
                new Student(8, "Hannah", 22, "Female", "Computer Science", 3.95, Arrays.asList("AI", "Machine Learning", "Algorithms"))
        );
    }

    public static void main(String[] args) {
        List<Student> students = getStudents();

        // 1. Find names of all students with GPA > 3.5, sorted alphabetically.
        // TODO:
            List<String> studentsSelected =
                    students.stream().filter(x->x.getGpa()>3.5).map(x->x.getName()).sorted().collect(Collectors.toList());
            IO.println(studentsSelected);

        // 2. Get the top 3 students with the highest GPA.
        // TODO:
        List<Student> studentsSelected2 = students.stream().sorted(Comparator.comparing(Student::getGpa).reversed()).limit(3).collect(Collectors.toList());
        IO.println(studentsSelected2);
        // 3. Create a single comma-separated String of all unique course names across all students, sorted alphabetically.
        // TODO:
        String studentsSelected3= students.stream().
                flatMap(x->x.getCourses().stream()).distinct().sorted().collect(Collectors.joining(","));
        IO.println(studentsSelected3);

        // 4. Check if any student has a GPA below 3.0 (boolean).
        // TODO:
        Boolean anyStudent1= students.stream().anyMatch(x->x.getGpa()<3.0);
        IO.println(anyStudent1);

        // 5. Check if all students are at least 18 years old (boolean).
        // TODO:
        Boolean anyStudent2= students.stream().allMatch(x->x.getAge()>=18);
        IO.println(anyStudent2);

        // 6. [NEW] Check if no student has a GPA below 2.0 (boolean).
        // TODO:
        Boolean anyStudent3= students.stream().noneMatch(x->x.getGpa()<2.0);
        IO.println(anyStudent3);


        // 7. Find the student with the highest GPA (return Optional<Student>).
        // TODO:
        Optional<Student> student = students.stream().max(Comparator.comparing(Student::getGpa));
        IO.println(student);
        // 8. [NEW] Find the youngest student (minimum age).
        // TODO:

        Optional<Student> youngest = students.stream().min(Comparator.comparing(Student::getAge));
        IO.println("Youngest student  = " + youngest);
        // 9. Calculate the average GPA of students in the "Computer Science" department.
        // TODO:

            Double avgCSE= students.stream().filter(x->x.getDepartment().
                    equals("Computer Science")).collect(Collectors.averagingDouble(x->x.getGpa()));
            IO.println("Avg CSE "+ avgCSE);

        // 10. Generate summary statistics (count, sum, min, average, max) for GPAs of "Computer Science" students in one pass.
        // TODO:
        DoubleSummaryStatistics summary = students.stream().filter(x->x.getDepartment().
                equals("Computer Science")).collect(Collectors.summarizingDouble(x->x.gpa));
        IO.println(summary);

        // 11. Using Stream.reduce(), find the student name with the longest length.
        // TODO:

            Optional<String> stu = students.stream().reduce((x,y)->x.getName().length()>y.getName().length()?x:y).map(x->x.getName());
            IO.println(stu);
        // 12. [NEW] Collect names of all female students into a Set<String>.
        // TODO:
            Set<String> femaleStudents = students.stream().
                    filter(x->x.getGender().equals("Female")).map(x->x.getName()).collect(Collectors.toSet());
            IO.println(femaleStudents);

        // 13. [NEW] Count the total number of unique courses offered across all students.
        // TODO:
            Long courseCount= students.stream().flatMap(x->x.getCourses().stream()).distinct().count();
            IO.println(courseCount);

        // 14. [NEW] Create a Map<Integer, Student> mapping each student's ID to their Student object.
        // TODO:

            Map<Integer, Student> IdMap = students.stream().collect(Collectors.toMap(Student::getId,x->x));
            IO.println(IdMap);

        // 15. Group all students by their department (Map<String, List<Student>>).
        // TODO:

            Map<String,List<Student>> deptGroups = students.stream().collect(Collectors.groupingBy(Student::getDepartment));
            IO.println(deptGroups);

        // 16. Count how many students are in each department (Map<String, Long>).
        // TODO:
             Map<String,Long> countStudents = students.stream().collect(Collectors.groupingBy(x->x.getDepartment(),Collectors.counting()));
             IO.println(countStudents);

        // 17. Create a Map<String, List<String>> where key is department name and value is a list of student names.
        // TODO:
            Map<String,List<String>> studentGroups = students.stream().
                    collect(Collectors.groupingBy(Student::getDepartment,Collectors.mapping(Student::getName,Collectors.toList())));
            IO.println("#17 " + studentGroups);

        // 18. Find the top-performing student (highest GPA) in each department (Map<String, Optional<Student>>).
        // TODO:

        TreeMap<String,Optional<Student>> studentMap= students.stream().
                collect(Collectors.groupingBy(Student::getDepartment,TreeMap::new,Collectors.maxBy(Comparator.comparing(Student::getGpa))));
        IO.println(studentMap);
        // 19. Partition students into two groups: honors (GPA >= 3.5) vs regular (GPA < 3.5).
        // TODO:
        Map<Boolean,List<Student>> partitions = students.stream().collect(Collectors.partitioningBy(x->x.getGpa()>=3.5));
        IO.println(partitions);
        // 20. Calculate the average GPA for each gender (Map<String, Double>).
        // TODO:

        Map<String,Double> genderGpa = students.stream().collect(Collectors.groupingBy(Student::getGender,Collectors.averagingDouble(x->x.getGpa())));
        IO.println(genderGpa);
        // 21. Count how many total times each course was chosen across the university (e.g., "Algorithms" -> 3).
        // TODO:
        Map<String,Long> courseCounts = students.stream().flatMap(x->x.getCourses().stream()).collect(Collectors.groupingBy(x->x,Collectors.counting()));
        IO.println(courseCounts);
    }
}
