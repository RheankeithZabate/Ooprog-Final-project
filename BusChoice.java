// A bus with its own array of seats and its own chosen destination
public class BusChoice {

    private String busName;
    private String departureTime;
    private Destination destination;
    private Seat[] seats;

    public BusChoice(String busName, String departureTime) {
        this.busName = busName;
        this.departureTime = departureTime;
        this.destination = null;

        seats = new Seat[10];
        seats[0] = new RegularSeat("A1", AirconditionOrNot.WITHOUT_AIRCON);
        seats[1] = new RegularSeat("A2", AirconditionOrNot.WITHOUT_AIRCON);
        seats[2] = new RegularSeat("A3", AirconditionOrNot.WITHOUT_AIRCON);
        seats[3] = new RegularSeat("A4", AirconditionOrNot.WITH_AIRCON);
        seats[4] = new RegularSeat("A5", AirconditionOrNot.WITH_AIRCON);
        seats[5] = new RegularSeat("A6", AirconditionOrNot.WITH_AIRCON);
        seats[6] = new VipSeat("V1", DeluxeOrLuxury.DELUXE);
        seats[7] = new VipSeat("V2", DeluxeOrLuxury.DELUXE);
        seats[8] = new VipSeat("V3", DeluxeOrLuxury.LUXURY);
        seats[9] = new VipSeat("V4", DeluxeOrLuxury.LUXURY);
    }

    public String getBusName() {
        return busName;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public Destination getDestination() {
        return destination;
    }

    public void setDestination(Destination destination) {
        this.destination = destination;
    }

    public Seat[] getSeats() {
        return seats;
    }

    // Find seat using its seat number
    public Seat findSeat(String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return seat;
            }
        }
        return null;
    }

    public int countOpenSeats() {
        int count = 0;
        for (Seat seat : seats) {
            if (seat.getStatus().equals("Open")) {
                count++;
            }
        }
        return count;
    }

    public boolean hasBookings() {
        return countOpenSeats() < seats.length;
    }
}
