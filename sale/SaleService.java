package sale;

import customer.Customer;
import exception.*;
import product.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SaleService {
    // sales.txt: customer,product,qty,total,date,discount,time,payment,staff,pointsUsed
    private final Path sales = Path.of("sales.txt");
    // purchases.txt: date,product,qty,buyingPrice,total
    private final Path purchases = Path.of("purchases.txt");

    // Rule: earn 1 point for every 100 Tk paid. 1 point = 1 Tk off.
    public int getPoints(String customerId) throws IOException {
        int points = 0;
        for (String line : getAll()) {
            String[] s = line.split(",");
            if (!s[0].equals(customerId)) continue;
            points += (int) (Double.parseDouble(s[3]) / 100);
            if (s.length > 9) points -= Integer.parseInt(s[9]);
        }
        return points;
    }

    // Returns the invoice text
    public String sell(ProductService products, Product p, Customer c, int quantity, double discount,
            String payment, String staffId, boolean usePoints) throws IOException, InvalidInputException {
        if (quantity <= 0) throw new InvalidInputException("Quantity must be more than 0");
        if (quantity > p.getStock()) {
            throw new InsufficientStockException("Only " + p.getStock() + " in stock");
        }
        if (!(discount >= 0 && discount <= 10)) {
            throw new InvalidInputException("Discount must be 0 to 10%");
        }
        double subtotal = p.getPrice() * quantity;
        double less = subtotal * discount / 100;
        int used = usePoints ? (int) Math.min(getPoints(c.getId()), subtotal - less) : 0;
        double total = subtotal - less - used;
        String number = "INV-" + (getAll().size() + 1);
        String date = LocalDate.now().toString();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

        p.setStock(p.getStock() - quantity);
        products.update(p);
        append(sales, String.join(",", c.getId(), p.getId(), String.valueOf(quantity),
                String.valueOf(total), date, String.valueOf(discount), time, payment, staffId,
                String.valueOf(used)));

        String invoice = "TechZone Computer Shop\n"
                + "Invoice: " + number + "\n"
                + "Date: " + date + "    Time: " + time + "\n"
                + "Customer: " + c.getName() + " (" + c.getId() + ")\n"
                + "Sold by: " + staffId + "\n"
                + "--------------------------------\n"
                + "Product : " + p.getName() + "\n"
                + "Price   : " + p.getPrice() + " x " + quantity + "\n"
                + "Subtotal: " + subtotal + " Tk\n"
                + "Discount: " + discount + "% (-" + less + " Tk)\n"
                + "Points used: " + used + "\n"
                + "TOTAL   : " + total + " Tk\n"
                + "Payment : " + payment + "\n"
                + "Points balance: " + getPoints(c.getId()) + "\n"
                + "Warranty: " + p.getWarrantyMonths() + " months\n";
        Files.createDirectories(Path.of("invoices"));
        Files.writeString(Path.of("invoices", number + ".txt"), invoice);
        return invoice;
    }

    // New products coming into the shop
    public void stockIn(ProductService products, Product p, int quantity, double buyingPrice)
            throws IOException, InvalidInputException {
        if (quantity <= 0 || !(buyingPrice > 0)) {
            throw new InvalidInputException("Quantity and buying price must be more than 0");
        }
        p.setStock(p.getStock() + quantity);
        products.update(p);
        append(purchases, String.join(",", LocalDate.now().toString(), p.getId(),
                String.valueOf(quantity), String.valueOf(buyingPrice),
                String.valueOf(quantity * buyingPrice)));
    }

    public List<String> getAll() throws IOException { return read(sales); }

    public List<String> getPurchases() throws IOException { return read(purchases); }

    private List<String> read(Path file) throws IOException {
        return Files.exists(file) ? Files.readAllLines(file) : List.of();
    }

    private void append(Path file, String line) throws IOException {
        Files.writeString(file, line + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}