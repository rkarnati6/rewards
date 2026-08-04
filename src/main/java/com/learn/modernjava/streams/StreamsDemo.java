package com.learn.modernjava.streams;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * EXERCISE 10.1 — Lambdas + Stream API
 * =====================================================================
 *
 * GOAL
 *   Practice the four most-used stream operations: filter, map,
 *   collect (groupingBy + summingInt), reduce.
 *
 * The data is in EMPLOYEES below. Each Employee has a name, dept, salary.
 *
 * WHAT TO TYPE inside main()
 *
 *   1. Filter: high earners (salary > 100k)
 *      List<Employee> highEarners = EMPLOYEES.stream()
 *              .filter(e -> e.salary() > 100_000)
 *              .toList();
 *      System.out.println("High earners: " + highEarners.size());
 *
 *   2. Map: extract names
 *      List<String> names = EMPLOYEES.stream()
 *              .map(Employee::name)
 *              .toList();
 *      System.out.println("Names: " + names);
 *
 *   3. groupingBy + summingInt: total salary by department
 *      Map<String, Integer> totalByDept = EMPLOYEES.stream()
 *              .collect(java.util.stream.Collectors.groupingBy(
 *                      Employee::dept,
 *                      java.util.stream.Collectors.summingInt(Employee::salary)));
 *      System.out.println("Total by dept: " + totalByDept);
 *
 *   4. reduce: total salary across all employees
 *      int totalSalary = EMPLOYEES.stream()
 *              .mapToInt(Employee::salary)
 *              .sum();
 *      System.out.println("Total salary: " + totalSalary);
 *
 *   5. anyMatch: is anyone in Engineering?
 *      boolean hasEng = EMPLOYEES.stream().anyMatch(e -> "Engineering".equals(e.dept()));
 *      System.out.println("Has Engineering: " + hasEng);
 *
 * EXPECTED OUTPUT
 *   High earners: 2
 *   Names: [Alice, Bob, Carol, Dave]
 *   Total by dept: {Engineering=240000, Sales=130000}
 *   Total salary: 370000
 *   Has Engineering: true
 *
 * BREAK IT
 *   Try replacing .toList() with .collect(Collectors.toList()) —
 *   .toList() (Java 16+) returns an UNMODIFIABLE list. Mutating it
 *   throws UnsupportedOperationException.
 * =====================================================================
 */
public class StreamsDemo {

    public record Employee(String name, String dept, int salary) {}

    static final List<Employee> EMPLOYEES = List.of(
            new Employee("Alice", "Engineering", 130_000),
            new Employee("Bob",   "Engineering", 110_000),
            new Employee("Carol", "Sales",        80_000),
            new Employee("Dave",  "Sales",        50_000_0)
    );

    public static void main(String[] args) {
        // TODO: type the five operations from the comment block.
        //Filter: high earners (salary > 100k)
        var employeeList = EMPLOYEES.stream().filter(e->e.salary() > 100_000).toList();
        System.out.println(employeeList);
        var employeeNames = employeeList.stream().map(Employee::name).toList().stream().filter(name -> name.startsWith("A")).toList();
        System.out.println(employeeNames);

    }
}
