public class RegularSeat extends Seat {

    public RegularSeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPrice() {
        return 500.00;
    }

    @Override
    public void displayInfo() {
        System.out.printf(
            "%-10s %-12s PHP %-10.2f %-10s%n",
            getSeatNumber(),
            "Regular",
            getPrice(),
            getStatus()
        );
    }
}
