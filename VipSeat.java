public class VipSeat extends Seat {

    public VipSeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPrice() {
        return 800.00;
    }

    @Override
    public void displayInfo() {
        System.out.printf(
            "%-10s %-12s PHP %-10.2f %-10s%n",
            getSeatNumber(),
            "VIP",
            getPrice(),
            getStatus()
        );
    }
}
