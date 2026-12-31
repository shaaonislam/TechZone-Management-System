package product;

import exception.InvalidInputException;

public abstract class Product {
    private final String id;
    private String name;
    private double price;
    private int stock;
    private double buyPrice;

    public Product(String id, String name, double price, int stock) throws InvalidInputException {
        if (id == null || id.isBlank() || id.contains(",")) {
            throw new InvalidInputException("Invalid ID");
        }
        this.id = id.trim();
        setName(name);
        setPrice(price);
        setStock(stock);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public double getBuyPrice() { return buyPrice; }

    public void setBuyPrice(double buyPrice) throws InvalidInputException {
        if (!(buyPrice >= 0)) throw new InvalidInputException("Buying price cannot be negative");
        this.buyPrice = buyPrice;
    }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.isBlank() || name.contains(",")) {
            throw new InvalidInputException("Invalid name");
        }
        this.name = name.trim();
    }

    public void setPrice(double price) throws InvalidInputException {
        if (!(price > 0)) throw new InvalidInputException("Price must be more than 0");
        this.price = price;
    }

    public void setStock(int stock) throws InvalidInputException {
        if (stock < 0) throw new InvalidInputException("Stock cannot be negative");
        this.stock = stock;
    }

    public abstract String getType();
    public abstract int getWarrantyMonths();

    public String toFileString() {
        return String.join(",", getType(), id, name, String.valueOf(price), String.valueOf(stock),
                String.valueOf(buyPrice));
    }
}