package customer;

import exception.InvalidInputException;

public class Customer {
    private final String id;
    private final String name;
    private final String phone;

    public Customer(String id, String name, String phone) throws InvalidInputException {
        if (id.isBlank() || name.isBlank() || (id + name).contains(",")) {
            throw new InvalidInputException("ID or name is invalid");
        }
        if (!phone.matches("01\\d{9}")) {
            throw new InvalidInputException("Phone must be 11 digits, starting with 01");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String toFileString() { return id + "," + name + "," + phone; }
}
