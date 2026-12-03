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

    // Abstract method
    public abstract double getPrice();

    // Polymorphism method
    public abstract void displayInfo();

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
