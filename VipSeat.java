public class VipSeat extends Seat {

    private DeluxeOrLuxury category;

    public VipSeat(String seatNumber, DeluxeOrLuxury category) {
        super(seatNumber);
        this.category = category;
    }

    @Override
    public double getPrice() {
        return category.getPrice();
    }

    @Override
    public String getSeatType() {
        return "VIP - " + category.getLabel();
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
