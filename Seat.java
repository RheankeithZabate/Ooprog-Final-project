public abstract class Seat implements Bookable {

    private String seatNumber;
    private String status;
    private String passengerName;

    // Constructor
    public Seat(String seatNumber) {
        this.seatNumber = seatNumber;
        this.status = "Open";
        this.passengerName = "";
    }

    // Getters
    public String getSeatNumber() {
        return seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public String getPassengerName() {
        return passengerName;
    }

    // Setter
    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    // Abstract methods
    public abstract double getPrice();

    // Example: "Regular - With Aircon" or "VIP - Luxury"
    public abstract String getSeatType();

    // Polymorphism method (extraFare = destination fare)
    public abstract void displayInfo(double extraFare);

    // Interface implementation
    @Override
    public boolean book() {
        if (status.equals("Booked")) {
            return false;
        }

        status = "Booked";
        return true;
    }

    @Override
    public boolean cancel() {
        if (status.equals("Open")) {
            return false;
        }

        status = "Open";
        passengerName = "";
        return true;
    }
}
