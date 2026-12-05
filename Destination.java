// A destination. The fare is added on top of the seat price.
public class Destination {

    private String name;
    private double fare;

    public Destination(String name, double fare) {
        this.name = name;
        this.fare = fare;
    }

    public String getName() {
        return name;
    }

    public double getFare() {
        return fare;
    }
}
