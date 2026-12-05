public class RegularSeat extends Seat {

    private AirconditionOrNot aircon;

    public RegularSeat(String seatNumber, AirconditionOrNot aircon) {
        super(seatNumber);
        this.aircon = aircon;
    }

    @Override
    public double getPrice() {
        return aircon.getPrice();
    }

    @Override
    public String getSeatType() {
        return "Regular - " + aircon.getLabel();
    }

    @Override
    public void displayInfo(double extraFare) {
        System.out.printf(
            "%-10s %-24s PHP %-10.2f %-10s%n",
            getSeatNumber(),
            getSeatType(),
            getPrice() + extraFare,
            getStatus()
        );
    }
}
