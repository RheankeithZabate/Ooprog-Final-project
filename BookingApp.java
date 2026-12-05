import java.util.Scanner;

public class BookingApp {

    static Scanner scanner = new Scanner(System.in);

    // Bus trip information
    static final String ORIGIN = "Cebu";
    static final String DATE = "December 15, 2026";

    // Array of buses
    static BusChoice[] buses = {
        new BusChoice("Cebu Provincial Express", "8:00 AM"),
        new BusChoice("Island Star Liner", "1:00 PM"),
        new BusChoice("Night Owl Transit", "8:00 PM")
    };

    // Array of destinations (fare is added to the seat price)
    static Destination[] destinations = {
        new Destination("Calbayog", 0.00),
        new Destination("Catbalogan", 100.00),
        new Destination("Tacloban", 150.00),
        new Destination("Ormoc", 200.00)
    };

    // The bus the passenger is currently using
    static BusChoice selectedBus = null;

    // [NEW] Paid ticket receipts for the whole session
    static String[] receipts = new String[50];
    static int receiptCount = 0;

    // Read and validate menu numbers
    public static int readNumber(String message) {
        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(
                    scanner.nextLine().trim()
                );
                return number;
            } catch (NumberFormatException e) {
                System.out.println(
                    "Invalid input! Please enter a number."
                );
            }
        }
    }

    // [NEW] Read an amount of money
    public static double readAmount(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(
                    "Invalid amount! Please enter a number."
                );
            }
        }
    }

    // [NEW] Read a Yes/No answer
    public static boolean readYesNo(String message) {
        while (true) {
            System.out.print(message);
            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("YES")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N") || answer.equalsIgnoreCase("NO")) {
                return false;
            }

            System.out.println("Please type Y or N.");
        }
    }

    // Make sure a bus and destination are chosen first
    public static boolean tripIsReady() {

        if (selectedBus == null) {
            System.out.println("\nPlease choose a bus first (option 2).");
            return false;
        }

        if (selectedBus.getDestination() == null) {
            System.out.println("\nPlease choose a destination first (option 4).");
            return false;
        }

        return true;
    }

    // Display bus information
    public static void displayTrip() {

        System.out.println("\n======================================");
        System.out.println("          BUS TRIP INFORMATION");
        System.out.println("======================================");

        if (selectedBus == null) {
            System.out.println("No bus chosen yet.");
        } else {
            System.out.println("Bus Name : " + selectedBus.getBusName());

            if (selectedBus.getDestination() == null) {
                System.out.println("Route    : (no destination chosen)");
            } else {
                System.out.println("Route    : " + ORIGIN + " to "
                    + selectedBus.getDestination().getName());
            }

            System.out.println("Date     : " + DATE);
            System.out.println("Time     : " + selectedBus.getDepartureTime());
            System.out.println("Open Seats: " + selectedBus.countOpenSeats()
                + " of " + selectedBus.getSeats().length);
        }

        System.out.println("======================================");
    }

    // CHOOSE BUS
    public static void chooseBus() {

        System.out.println("\n============ AVAILABLE BUSES ============");

        for (int i = 0; i < buses.length; i++) {
            System.out.printf("[%d] %-26s %-10s Open seats: %d%n",
                i + 1,
                buses[i].getBusName(),
                buses[i].getDepartureTime(),
                buses[i].countOpenSeats());
        }

        int choice = readNumber("\nChoose bus number: ");

        if (choice < 1 || choice > buses.length) {
            System.out.println("Invalid bus number!");
            return;
        }

        selectedBus = buses[choice - 1];
        System.out.println("You chose: " + selectedBus.getBusName());
    }

    // DISPLAY DESTINATIONS
    public static void displayDestinations() {

        System.out.println("\n============== DESTINATIONS ==============");
        System.out.printf("%-5s %-15s %-15s%n", "No.", "Destination", "Added Fare");
        System.out.println("------------------------------------------");

        for (int i = 0; i < destinations.length; i++) {
            System.out.printf("[%d]   %-15s PHP %.2f%n",
                i + 1,
                destinations[i].getName(),
                destinations[i].getFare());
        }

        System.out.println("------------------------------------------");
    }

    // CHOOSE DESTINATION
    public static void chooseDestination() {

        if (selectedBus == null) {
            System.out.println("\nPlease choose a bus first (option 2).");
            return;
        }

        // Prices must not change after seats are booked
        if (selectedBus.hasBookings()) {
            System.out.println("\nThis bus already has booked seats."
                + " The destination can no longer be changed.");
            return;
        }

        displayDestinations();

        int choice = readNumber("\nChoose destination number: ");

        if (choice < 1 || choice > destinations.length) {
            System.out.println("Invalid destination number!");
            return;
        }

        selectedBus.setDestination(destinations[choice - 1]);
        System.out.println("Destination set to: "
            + destinations[choice - 1].getName());
    }

    // Display all seats
    public static void viewSeats() {

        if (!tripIsReady()) {
            return;
        }

        double fare = selectedBus.getDestination().getFare();

        System.out.println("\n========== AVAILABLE BUS SEATS ==========");
        System.out.println("Bus  : " + selectedBus.getBusName());
        System.out.println("Route: " + ORIGIN + " to "
            + selectedBus.getDestination().getName());
        System.out.println();

        System.out.printf(
            "%-10s %-24s %-14s %-10s%n",
            "Seat No.",
            "Type",
            "Price",
            "Status"
        );

        System.out.println("-------------------------------------------------------");

        // POLYMORPHISM
        for (Seat seat : selectedBus.getSeats()) {
            seat.displayInfo(fare);
        }

        System.out.println("-------------------------------------------------------");
        System.out.println("Prices include the destination fare of PHP "
            + String.format("%.2f", fare));
    }

    // =====================================================
    // [NEW] BOOKING HELPERS
    // =====================================================

    // Total price of the seats in the current booking
    public static double computeTotal(Seat[] bookedSeats, int bookedCount, double fare) {

        double total = 0;

        for (int i = 0; i < bookedCount; i++) {
            total += bookedSeats[i].getPrice() + fare;
        }

        return total;
    }

    // Release every seat of the current booking
    public static void releaseSeats(Seat[] bookedSeats, int bookedCount) {

        for (int i = 0; i < bookedCount; i++) {
            Bookable booking = bookedSeats[i];
            booking.cancel();
        }
    }

    // Remove one seat from the booking list and return the new count
    public static int removeFromList(Seat[] list, int count, Seat seat) {

        for (int i = 0; i < count; i++) {

            if (list[i] == seat) {

                for (int j = i; j < count - 1; j++) {
                    list[j] = list[j + 1];
                }

                list[count - 1] = null;
                return count - 1;
            }
        }

        return count;
    }

    // "Booking done" screen shown before payment
    public static void showBookingDone(String passengerName, Seat[] bookedSeats,
                                       int bookedCount, double fare, double total) {

        System.out.println("\n======================================");
        System.out.println("             BOOKING DONE");
        System.out.println("======================================");
        System.out.println("Bus Name       : " + selectedBus.getBusName());
        System.out.println("Passenger Name : " + passengerName);
        System.out.println("Route          : " + ORIGIN + " to "
            + selectedBus.getDestination().getName());

        System.out.println("--------------------------------------------------");
        System.out.printf("%-10s %-24s %-12s%n", "Seat No.", "Seat Type", "Price");
        System.out.println("--------------------------------------------------");

        for (int i = 0; i < bookedCount; i++) {
            System.out.printf("%-10s %-24s PHP %-10.2f%n",
                bookedSeats[i].getSeatNumber(),
                bookedSeats[i].getSeatType(),
                bookedSeats[i].getPrice() + fare);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Seats Booked: " + bookedCount);
        System.out.printf("TOTAL AMOUNT: PHP %.2f%n", total);
    }

    // =====================================================
    // [NEW] PAYMENT
    // =====================================================

    // Returns 3 lines of payment info, or null if the passenger went back
    public static String[] processPayment(double total) {

        System.out.println("\n========== PAYMENT METHOD ==========");
        System.out.printf("Amount to pay: PHP %.2f%n", total);
        System.out.println("[1] Cash");
        System.out.println("[2] Online Wallet");
        System.out.println("[0] Back");

        int method = readNumber("Choose payment method: ");

        if (method == 1) {
            return payCash(total);
        }

        if (method == 2) {
            return payOnlineWallet(total);
        }

        if (method != 0) {
            System.out.println("Invalid payment method!");
        }

        return null;
    }

    public static String[] payCash(double total) {

        while (true) {

            double amount = readAmount("Enter cash amount (0 to go back): PHP ");

            if (amount == 0) {
                return null;
            }

            if (amount < total) {
                System.out.printf(
                    "Insufficient amount! You still need PHP %.2f more.%n",
                    total - amount
                );
                continue;
            }

            double change = amount - total;

            return new String[] {
                "Cash",
                String.format("Cash Received  : PHP %.2f", amount),
                String.format("Change         : PHP %.2f", change)
            };
        }
    }

    public static String[] payOnlineWallet(double total) {

        System.out.println("\n--- Online Wallet ---");
        System.out.println("[1] GCash");
        System.out.println("[2] Maya");
        System.out.println("[3] ShopeePay");
        System.out.println("[0] Back");

        int wallet = readNumber("Choose wallet: ");
        String walletName;

        if (wallet == 1) {
            walletName = "GCash";
        } else if (wallet == 2) {
            walletName = "Maya";
        } else if (wallet == 3) {
            walletName = "ShopeePay";
        } else {
            if (wallet != 0) {
                System.out.println("Invalid wallet!");
            }
            return null;
        }

        String mobileNumber;

        while (true) {

            System.out.print("Enter mobile number (e.g. 09123456789, 0 to go back): ");
            mobileNumber = scanner.nextLine().trim();

            if (mobileNumber.equals("0")) {
                return null;
            }

            if (mobileNumber.matches("09\\d{9}")) {
                break;
            }

            System.out.println("Invalid mobile number! It must be 11 digits starting with 09.");
        }

        if (!readYesNo(String.format("Pay PHP %.2f using %s? (Y/N): ", total, walletName))) {
            System.out.println("Payment cancelled.");
            return null;
        }

        int referenceNumber = (int) (Math.random() * 900000) + 100000;

        return new String[] {
            "Online Wallet - " + walletName,
            "Mobile Number  : " + mobileNumber,
            "Reference No.  : " + referenceNumber
        };
    }

    // =====================================================
    // [NEW] RECEIPT / TICKET
    // =====================================================

    // Builds the whole bus ticket as text so it can be shown again at the end
    public static String buildReceipt(String passengerName, Seat[] bookedSeats,
                                      int bookedCount, double fare,
                                      double total, String[] payment) {

        StringBuilder sb = new StringBuilder();

        sb.append("==================================================\n");
        sb.append("                 BUS TICKET RECEIPT\n");
        sb.append("==================================================\n");
        sb.append(String.format("Ticket No.     : TKT-%04d%n", receiptCount + 1));
        sb.append("Bus Name       : " + selectedBus.getBusName() + "\n");
        sb.append("Passenger Name : " + passengerName + "\n");
        sb.append("Route          : " + ORIGIN + " to "
            + selectedBus.getDestination().getName() + "\n");
        sb.append("Travel Date    : " + DATE + "\n");
        sb.append("Departure Time : " + selectedBus.getDepartureTime() + "\n");
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("%-10s %-24s %-12s%n", "Seat No.", "Seat Type", "Price"));
        sb.append("--------------------------------------------------\n");

        for (int i = 0; i < bookedCount; i++) {
            sb.append(String.format("%-10s %-24s PHP %-10.2f%n",
                bookedSeats[i].getSeatNumber(),
                bookedSeats[i].getSeatType(),
                bookedSeats[i].getPrice() + fare));
        }

        sb.append("--------------------------------------------------\n");
        sb.append("Total Seats Booked: " + bookedCount + "\n");
        sb.append(String.format("TOTAL AMOUNT   : PHP %.2f%n", total));
        sb.append("--------------------------------------------------\n");
        sb.append("Payment Method : " + payment[0] + "\n");
        sb.append(payment[1] + "\n");
        sb.append(payment[2] + "\n");
        sb.append("Payment Status : PAID\n");
        sb.append("==================================================\n");

        return sb.toString();
    }

    // Shows every paid booking of the session, then the goodbye message
    public static void displayCompleteBookings() {

        System.out.println("\n##################################################");
        System.out.println("                COMPLETE BOOKINGS");
        System.out.println("##################################################");

        for (int i = 0; i < receiptCount; i++) {
            System.out.println("\nBooking " + (i + 1) + " of " + receiptCount);
            System.out.print(receipts[i]);
        }

        System.out.println("\n##################################################");
        System.out.println("      Have a Nice Trip, Thank you for Booking");
        System.out.println("##################################################");
    }

    // =====================================================
    // BOOKING TRANSACTION
    // Returns true only when the payment was completed
    // =====================================================
    public static boolean bookTickets() {

        if (!tripIsReady()) {
            return false;
        }

        System.out.println("\n========== BOOK BUS TICKETS ==========");

        displayTrip();
        viewSeats();

        double fare = selectedBus.getDestination().getFare();
        Seat[] busSeats = selectedBus.getSeats();

        System.out.print("\nEnter passenger name: ");
        String passengerName = scanner.nextLine().trim();

        if (passengerName.isEmpty()) {
            System.out.println("Passenger name cannot be empty.");
            return false;
        }

        int bookedCount = 0;

        // Store selected seats for the booking
        Seat[] bookedSeats = new Seat[busSeats.length];

        System.out.println("\nEnter seat numbers.");
        System.out.println("Type DONE when you finish.");

        while (bookedCount < busSeats.length) {

            System.out.print("\nEnter seat number: ");
            String seatNumber = scanner.nextLine().trim();

            if (seatNumber.equalsIgnoreCase("DONE")) {
                break;
            }

            if (seatNumber.isEmpty()) {
                System.out.println("Seat number cannot be empty.");
                continue;
            }

            Seat selectedSeat = selectedBus.findSeat(seatNumber);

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
            return false;
        }

        // [NEW] BOOKING DONE -> proceed to payment or not
        while (true) {

            double total = computeTotal(bookedSeats, bookedCount, fare);

            showBookingDone(passengerName, bookedSeats, bookedCount, fare, total);

            System.out.println("\nProceed to payment?");
            System.out.println("[1] Yes, Proceed to Payment");
            System.out.println("[2] No, Cancel a Seat");
            System.out.println("[3] No, Cancel Whole Booking");

            int option = readNumber("Enter your choice: ");

            if (option == 1) {

                String[] payment = processPayment(total);

                // payment == null means the passenger went back
                if (payment != null) {

                    System.out.println("\n======================================");
                    System.out.println("          PAYMENT IS COMPLETE!");
                    System.out.println("======================================");

                    String receipt = buildReceipt(
                        passengerName, bookedSeats, bookedCount,
                        fare, total, payment
                    );

                    System.out.println();
                    System.out.print(receipt);

                    if (receiptCount < receipts.length) {
                        receipts[receiptCount] = receipt;
                        receiptCount++;
                    }

                    return true;
                }

            } else if (option == 2) {

                System.out.print("Enter seat number to cancel: ");
                String seatNumber = scanner.nextLine().trim();

                Seat found = null;

                for (int i = 0; i < bookedCount; i++) {
                    if (bookedSeats[i].getSeatNumber().equalsIgnoreCase(seatNumber)) {
                        found = bookedSeats[i];
                    }
                }

                if (found == null) {
                    System.out.println("That seat is not in your current booking.");
                } else {

                    // INTERFACE-TYPE REFERENCE
                    Bookable booking = found;
                    booking.cancel();

                    bookedCount = removeFromList(bookedSeats, bookedCount, found);

                    System.out.println("Seat " + found.getSeatNumber()
                        + " has been cancelled. Seat is now Open.");

                    if (bookedCount == 0) {
                        System.out.println("All seats were cancelled. No booking made.");
                        return false;
                    }
                }

            } else if (option == 3) {

                if (readYesNo("Cancel the whole booking? (Y/N): ")) {
                    releaseSeats(bookedSeats, bookedCount);
                    System.out.println("Booking cancelled. All seats are now Open.");
                    return false;
                }

            } else {
                System.out.println("Invalid choice! Please select from 1 to 3.");
            }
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
            System.out.println("[2] Choose Bus");
            System.out.println("[3] Display Destinations");
            System.out.println("[4] Choose Destination");
            System.out.println("[5] View Available Seats");
            System.out.println("[6] Book Bus Tickets");
            System.out.println("[0] Exit");
            System.out.println("======================================");

            choice = readNumber("Enter your choice: ");

            switch (choice) {

                case 1:
                    displayTrip();
                    break;

                case 2:
                    chooseBus();
                    break;

                case 3:
                    displayDestinations();
                    break;

                case 4:
                    chooseDestination();
                    break;

                case 5:
                    viewSeats();
                    break;

                case 6:
                    // [NEW] after a completed payment, ask for another booking
                    if (bookTickets()) {

                        if (!readYesNo("\nWill you make another booking? (Y/N): ")) {
                            displayCompleteBookings();
                            choice = 0;
                        }
                    }
                    break;

                case 0:
                    if (receiptCount > 0) {
                        displayCompleteBookings();
                    } else {
                        System.out.println(
                            "\nThank you for using the Bus Ticket Booking System!"
                        );
                    }
                    break;

                default:
                    System.out.println(
                        "Invalid choice! Please select from 0 to 6."
                    );
            }

        } while (choice != 0);

        scanner.close();
    }
}
