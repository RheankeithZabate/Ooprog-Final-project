// Economic (Regular) seat options
public enum AirconditionOrNot {

    WITHOUT_AIRCON("Without Aircon", 500.00),
    WITH_AIRCON("With Aircon", 650.00);

    private final String label;
    private final double price;

    AirconditionOrNot(String label, double price) {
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
