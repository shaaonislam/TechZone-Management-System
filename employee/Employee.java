package employee;

import exception.InvalidInputException;

public class Employee {
    // A: field
    private final String id;
    private final String name;
    private final String role;
    private final double salary;

    // B: constructor
    public Employee(String id, String name, String role, double salary)
            throws InvalidInputException {
        if (id.isBlank() || name.isBlank() || role.isBlank()) {
            throw new InvalidInputException("ID, name and role are required");
        }
        if ((id + name + role).contains(",")) {
            throw new InvalidInputException("Comma is not allowed");
        }
        if (!(salary > 0)) {
            throw new InvalidInputException("Salary must be more than 0");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.role = role.trim();
        this.salary = salary;
    }

    // C: getter ar toFileString
    public String getId() { return id; }

    public String toFileString() {
        return id + "," + name + "," + role + "," + salary;
    }
}