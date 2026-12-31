package product;

import exception.InvalidInputException;

public class Component extends Product {
    public Component(String id, String name, double price, int stock) throws InvalidInputException {
        super(id, name, price, stock);
    }

    @Override
    public String getType() { return "Component"; }

    @Override
    public int getWarrantyMonths() { return 12; }
}
