import java.util.Scanner;

public class BookingApp {

    static Scanner scanner = new Scanner(System.in);

    // Bus trip information
    static final String BUS_NAME = "Cebu Provincial Express";
    static final String ROUTE = "Cebu to Calbayog";
    static final String DATE = "December 15, 2026";
    static final String TIME = "8:00 AM";

    // Array of seats
    static Seat[] seats = {
        new RegularSeat("A1"),
        new RegularSeat("A2"),
        new RegularSeat("A3"),
        new RegularSeat("A4"),
        new RegularSeat("A5"),
        new RegularSeat("A6"),
        new VipSeat("V1"),
        new VipSeat("V2"),
        new VipSeat("V3"),
        new VipSeat("V4")
    };

    // Read and validate menu numbers
    public static int readNumber(String message) {
        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(
                    scanner.nextLine()
                );
                return number;
            } catch (NumberFormatException e) {
                System.out.println(
                    "Invalid input! Please enter a number."
                );
            }
        }
    }

    // Display bus information
    public static void displayTrip() {

        System.out.println("\n======================================");
        System.out.println("          BUS TRIP INFORMATION");
        System.out.println("======================================");

        System.out.println("Bus Name : " + BUS_NAME);
        System.out.println("Route    : " + ROUTE);
        System.out.println("Date     : " + DATE);
        System.out.println("Time     : " + TIME);

        System.out.println("======================================");
    }

    // Display all seats
    public static void viewSeats() {

        System.out.println("\n========== AVAILABLE BUS SEATS ==========");

        System.out.printf(
            "%-10s %-12s %-16s %-10s%n",
            "Seat No.",
            "Type",
            "Price",
            "Status"
        );

        System.out.println("-----------------------------------------");

        // POLYMORPHISM
        for (Seat seat : seats) {
            seat.displayInfo();
        }

        System.out.println("-----------------------------------------");
        System.out.println("Regular Seat: PHP 500.00");
        System.out.println("VIP Seat    : PHP 800.00");
    }

    // Find seat using its seat number
    public static Seat findSeat(String seatNumber) {

        for (Seat seat : seats) {

            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return seat;
            }
        }

        return null;
    }

    // BOOKING TRANSACTION
    public static void bookTickets() {

        System.out.println("\n========== BOOK BUS TICKETS ==========");

        displayTrip();
        viewSeats();

        System.out.print("\nEnter passenger name: ");
        String passengerName = scanner.nextLine().trim();

        if (passengerName.isEmpty()) {
            System.out.println("Passenger name cannot be empty.");
            return;
        }

        double total = 0;
        int bookedCount = 0;

        // Store selected seats for the ticket summary
        Seat[] bookedSeats = new Seat[seats.length];

        System.out.println("\nEnter seat numbers.");
        System.out.println("Type DONE when you finish.");

        while (bookedCount < seats.length) {

            System.out.print("\nEnter seat number: ");
            String seatNumber = scanner.nextLine().trim();

            if (seatNumber.equalsIgnoreCase("DONE")) {
                break;
            }

            if (seatNumber.isEmpty()) {
                System.out.println("Seat number cannot be empty.");
                continue;
            }

            Seat selectedSeat = findSeat(seatNumber);

            // Check if seat exists
            if (selectedSeat == null) {
                System.out.println("Seat does not exist!");
                continue;
            }

            // Check if already booked
            if (selectedSeat.getStatus().equals("Booked")) {
                System.out.println("This seat is already booked!");
                continue;
            }

            // INTERFACE-TYPE REFERENCE
            Bookable booking = selectedSeat;

            if (booking.book()) {

                selectedSeat.setPassengerName(passengerName);

                bookedSeats[bookedCount] = selectedSeat;

                total += selectedSeat.getPrice();
                bookedCount++;

                System.out.println(
                    selectedSeat.getSeatNumber() +
                    " successfully booked!"
                );

            } else {
                System.out.println("Unable to book this seat.");
            }
        }

        // Check whether at least one seat was booked
        if (bookedCount == 0) {
            System.out.println("\nNo seats were booked.");
            return;
        }

        // PRINT TICKET SUMMARY
        System.out.println("\n======================================");
        System.out.println("          BUS BOOKING TICKET");
        System.out.println("======================================");

        System.out.println("Bus Name       : " + BUS_NAME);
        System.out.println("Passenger Name : " + passengerName);
        System.out.println("Route          : " + ROUTE);
        System.out.println("Travel Date    : " + DATE);
        System.out.println("Departure Time : " + TIME);

        System.out.println("--------------------------------------");
        System.out.printf("%-10s %-12s %-12s%n",
            "Seat No.", "Seat Type", "Price");

        System.out.println("--------------------------------------");

        for (int i = 0; i < bookedCount; i++) {

            Seat seat = bookedSeats[i];

            String type;

            if (seat instanceof VipSeat) {
                type = "VIP";
            } else {
                type = "Regular";
            }

            System.out.printf(
                "%-10s %-12s PHP %-10.2f%n",
                seat.getSeatNumber(),
                type,
                seat.getPrice()
            );
        }

        System.out.println("--------------------------------------");

        System.out.println("Total Seats Booked: " + bookedCount);

        System.out.printf("TOTAL AMOUNT: PHP %.2f%n", total);

        System.out.println("======================================");
        System.out.println("       BOOKING SUCCESSFUL!");
        System.out.println("======================================");
    }

    // OPTIONAL: CANCEL BOOKING
    public static void cancelBooking() {

        System.out.println("\n========== CANCEL BOOKING ==========");

        viewSeats();

        System.out.print("\nEnter seat number to cancel: ");
        String seatNumber = scanner.nextLine().trim();

        Seat selectedSeat = findSeat(seatNumber);

        if (selectedSeat == null) {
            System.out.println("Seat does not exist!");
            return;
        }

        // INTERFACE-TYPE REFERENCE
        Bookable booking = selectedSeat;

        if (booking.cancel()) {

            System.out.println(
                "Booking for seat " + seatNumber +
                " has been cancelled."
            );

            System.out.println("Seat is now Open.");

        } else {

            System.out.println(
                "This seat is not currently booked."
            );
        }
    }

    // MAIN MENU
    public static void main(String[] args) {

        int choice;

        System.out.println("======================================");
        System.out.println("       BUS TICKET BOOKING SYSTEM");
        System.out.println("======================================");

        do {

            System.out.println("\n============== MAIN MENU ==============");
            System.out.println("[1] View Bus Information");
            System.out.println("[2] View Available Seats");
            System.out.println("[3] Book Bus Tickets");
            System.out.println("[4] Cancel Booking");
            System.out.println("[0] Exit");
            System.out.println("======================================");

            choice = readNumber("Enter your choice: ");

            switch (choice) {

                case 1:
                    displayTrip();
                    break;

                case 2:
                    viewSeats();
                    break;

                case 3:
                    bookTickets();
                    break;

                case 4:
                    cancelBooking();
                    break;

                case 0:
                    System.out.println(
                        "\nThank you for using the Bus Ticket Booking System!"
                    );
                    break;

                default:
                    System.out.println(
                        "Invalid choice! Please select from 0 to 4."
                    );
            }

        } while (choice != 0);

        scanner.close();
    }
}
