package product;

import exception.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class ProductService {
    private final Path file = Path.of("products.txt");
    private final Map<String, Product> products = new LinkedHashMap<>();
    // types.txt: name,warrantyMonths (types added by the user)
    private final Path typeFile = Path.of("types.txt");
    private final Map<String, Integer> types = new LinkedHashMap<>();

    public ProductService() throws IOException, InvalidInputException {
        types.put("Laptop", 24);
        types.put("Component", 12);
        if (Files.exists(typeFile)) {
            for (String line : Files.readAllLines(typeFile)) {
                String[] t = line.split(",");
                types.put(t[0], Integer.parseInt(t[1]));
            }
        }
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split(",");
            if (p.length != 5 && p.length != 6) throw new InvalidInputException("Bad line: " + line);
            Product item = create(p[0], p[1], p[2], Double.parseDouble(p[3]), Integer.parseInt(p[4]));
            if (p.length == 6) item.setBuyPrice(Double.parseDouble(p[5]));
            products.put(item.getId(), item);
        }
    }

    public Product create(String type, String id, String name, double price, int stock)
            throws InvalidInputException {
        if (type.equals("Laptop")) return new Laptop(id, name, price, stock);
        if (type.equals("Component")) return new Component(id, name, price, stock);
        if (!types.containsKey(type)) throw new InvalidInputException("Unknown type: " + type);
        return new GeneralProduct(type, types.get(type), id, name, price, stock);
    }

    public Collection<String> getTypes() { return types.keySet(); }

    public void addType(String type, int warranty) throws IOException, InvalidInputException {
        type = type.trim();
        if (type.isEmpty() || type.contains(",") || warranty < 0) {
            throw new InvalidInputException("Invalid type name or warranty");
        }
        for (String old : types.keySet()) {
            if (old.equalsIgnoreCase(type)) throw new DuplicateRecordException("Type already exists");
        }
        types.put(type, warranty);
        Files.writeString(typeFile, type + "," + warranty + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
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