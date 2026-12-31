package customer;

import exception.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class CustomerService {
    private final Path file = Path.of("customers.txt");
    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public CustomerService() throws IOException, InvalidInputException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split(",");
            if (p.length != 3) throw new InvalidInputException("Bad line: " + line);
            customers.put(p[0], new Customer(p[0], p[1], p[2]));
        }
    }

    public Collection<Customer> getAll() { return customers.values(); }

    public void add(Customer item) throws IOException, DuplicateRecordException {
        if (customers.containsKey(item.getId())) throw new DuplicateRecordException("ID already exists");
        customers.put(item.getId(), item);
        save();
    }

    public void update(Customer item) throws IOException, RecordNotFoundException {
        if (!customers.containsKey(item.getId())) throw new RecordNotFoundException("ID not found");
        customers.put(item.getId(), item);
        save();
    }

    public void delete(String id) throws IOException, RecordNotFoundException {
        if (customers.remove(id) == null) throw new RecordNotFoundException("ID not found");
        save();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Customer item : customers.values()) lines.add(item.toFileString());
        Files.write(file, lines);
    }
}
