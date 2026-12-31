package product;

import exception.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class ProductService {
    private final Path file = Path.of("products.txt");
    private final Map<String, Product> products = new LinkedHashMap<>();

    public ProductService() throws IOException, InvalidInputException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split(",");
            if (p.length != 5) throw new InvalidInputException("Bad line: " + line);
            Product item = create(p[0], p[1], p[2], Double.parseDouble(p[3]), Integer.parseInt(p[4]));
            products.put(item.getId(), item);
        }
    }

    public static Product create(String type, String id, String name, double price, int stock)
            throws InvalidInputException {
        if (type.equals("Laptop")) return new Laptop(id, name, price, stock);
        return new Component(id, name, price, stock);
    }

    public Collection<Product> getAll() { return products.values(); }

    public void add(Product item) throws IOException, DuplicateRecordException {
        if (products.containsKey(item.getId())) throw new DuplicateRecordException("ID already exists");
        products.put(item.getId(), item);
        save();
    }

    public void update(Product item) throws IOException, RecordNotFoundException {
        if (!products.containsKey(item.getId())) throw new RecordNotFoundException("ID not found");
        products.put(item.getId(), item);
        save();
    }

    public void delete(String id) throws IOException, RecordNotFoundException {
        if (products.remove(id) == null) throw new RecordNotFoundException("ID not found");
        save();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Product item : products.values()) lines.add(item.toFileString());
        Files.write(file, lines);
    }
}
