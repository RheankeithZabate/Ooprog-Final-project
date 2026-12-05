// VIP seat categories
public enum DeluxeOrLuxury {

    DELUXE("Deluxe", 800.00),
    LUXURY("Luxury", 1000.00);

    private final String label;
    private final double price;

    DeluxeOrLuxury(String label, double price) {
        this.label = label;
        this.price = price;
    }

    public String getLabel() {
        return label;
    }

    public double getPrice() {
        return price;
    }
}
