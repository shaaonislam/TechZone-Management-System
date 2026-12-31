package product;

import exception.InvalidInputException;

public class Laptop extends Product {
    public Laptop(String id, String name, double price, int stock) throws InvalidInputException {
        super(id, name, price, stock);
    }

    @Override
    public String getType() { return "Laptop"; }

    @Override
    public int getWarrantyMonths() { return 24; }
}
