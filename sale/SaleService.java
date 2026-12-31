package sale;

import customer.Customer;
import exception.*;
import product.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

public class SaleService {
    private final Path file = Path.of("sales.txt");

    // Returns the invoice text
    public String sell(ProductService products, Product p, Customer c, int quantity, double discount)
            throws IOException, InvalidInputException {
        if (quantity <= 0) throw new InvalidInputException("Quantity must be more than 0");
        if (quantity > p.getStock()) {
            throw new InsufficientStockException("Only " + p.getStock() + " in stock");
        }
        if (!(discount >= 0 && discount <= 10)) {
            throw new InvalidInputException("Discount must be 0 to 10%");
        }
        double subtotal = p.getPrice() * quantity;
        double less = subtotal * discount / 100;
        double total = subtotal - less;
        String number = "INV-" + (getAll().size() + 1);

        p.setStock(p.getStock() - quantity);
        products.update(p);

        String line = String.join(",", c.getId(), p.getId(), String.valueOf(quantity),
                String.valueOf(total), LocalDate.now().toString(), String.valueOf(discount));
        Files.writeString(file, line + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

        String invoice = "TechZone Computer Shop\n"
                + "Invoice: " + number + "    Date: " + LocalDate.now() + "\n"
                + "Customer: " + c.getName() + " (" + c.getId() + ")\n"
                + "--------------------------------\n"
                + "Product : " + p.getName() + "\n"
                + "Price   : " + p.getPrice() + " x " + quantity + "\n"
                + "Subtotal: " + subtotal + " Tk\n"
                + "Discount: " + discount + "% (-" + less + " Tk)\n"
                + "TOTAL   : " + total + " Tk\n"
                + "Warranty: " + p.getWarrantyMonths() + " months\n";
        Files.createDirectories(Path.of("invoices"));
        Files.writeString(Path.of("invoices", number + ".txt"), invoice);
        return invoice;
    }

    public List<String> getAll() throws IOException {
        return Files.exists(file) ? Files.readAllLines(file) : List.of();
    }
}