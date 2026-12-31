package employee;

import exception.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class EmployeeService {
    private final Path file = Path.of("employees.txt");
    private final Map<String, Employee> employees = new LinkedHashMap<>();

    public EmployeeService() throws IOException, InvalidInputException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split(",");
            if (p.length != 4) throw new InvalidInputException("Bad line: " + line);
            employees.put(p[0], new Employee(p[0], p[1], p[2], Double.parseDouble(p[3])));
        }
    }

    public Collection<Employee> getAll() { return employees.values(); }

    public void add(Employee e) throws IOException, DuplicateRecordException {
        if (employees.containsKey(e.getId())) throw new DuplicateRecordException("ID already exists");
        employees.put(e.getId(), e);
        save();
    }

    public void update(Employee e) throws IOException, RecordNotFoundException {
        if (!employees.containsKey(e.getId())) throw new RecordNotFoundException("ID not found");
        employees.put(e.getId(), e);
        save();
    }

    public void delete(String id) throws IOException, RecordNotFoundException {
        if (employees.remove(id) == null) throw new RecordNotFoundException("ID not found");
        save();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Employee e : employees.values()) lines.add(e.toFileString());
        Files.write(file, lines);
    }
}