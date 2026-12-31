package product;

import exception.InvalidInputException;

public class GeneralProduct extends Product {
    private final String type;
    private final int warranty;

    public GeneralProduct(String type, int warranty, String id, String name, double price, int stock)
            throws InvalidInputException {
        super(id, name, price, stock);
        this.type = type;
        this.warranty = warranty;
    }

    @Override
    public String getType() { return type; }

    @Override
    public int getWarrantyMonths() { return warranty; }
}