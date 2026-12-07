import java.util.Scanner;

public class BookingApp {

    static Scanner scanner = new Scanner(System.in);

    static final String ORIGIN = "Cebu";
    static final String DATE = "December 15, 2026";

    static BusChoice[] buses = {
        new BusChoice("Cebu Provincial Express", "8:00 AM"),
        new BusChoice("Island Star Liner", "1:00 PM"),
        new BusChoice("Night Owl Transit", "8:00 PM")
    };

    static Destination[] destinations = {
        new Destination("Calbayog", 0.00),
        new Destination("Catbalogan", 100.00),
        new Destination("Tacloban", 150.00),
        new Destination("Ormoc", 200.00)
    };

    static String[] paymentMethods = {"Cash", "GCash", "Credit/Debit Card"};

    // Saved bookings (30 = most seats that can ever be booked: 3 buses x 10 seats)
    static BusChoice[] savedBus = new BusChoice[30];
    static String[] savedName = new String[30];
    static Seat[][] savedSeats = new Seat[30][];
    static String[] savedPayment = new String[30];
    static int bookingCount = 0;

    // Ask for a number between min and max (asks again if wrong)
    static int askNumber(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            try {
                int number = Integer.parseInt(scanner.nextLine().trim());
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    // STEP 1: choose bus (one time)
    static BusChoice chooseBus() {
        System.out.println("\n--- Step 1: Choose your bus ---");
        for (int i = 0; i < buses.length; i++) {
            System.out.printf("[%d] %-26s %-9s Open seats: %d%n",
                i + 1,
                buses[i].getBusName(),
                buses[i].getDepartureTime(),
                buses[i].countOpenSeats());
        }
        while (true) {
            int choice = askNumber("Enter bus number: ", 1, buses.length);
            if (buses[choice - 1].countOpenSeats() > 0) {
                return buses[choice - 1];
            }
            System.out.println("That bus is fully booked. Please choose another bus.");
        }
    }

    // STEP 2: choose destination (one time)
    static void chooseDestination(BusChoice bus) {
        System.out.println("\n--- Step 2: Choose your destination ---");

        // Keep the destination if other passengers already booked this bus
        if (bus.hasBookings() && bus.getDestination() != null) {
            System.out.println("This bus already has bookings, so the destination is: "
                + bus.getDestination().getName());
            return;
        }

        for (int i = 0; i < destinations.length; i++) {
            System.out.printf("[%d] %-12s (added fare: PHP %.2f)%n",
                i + 1,
                destinations[i].getName(),
                destinations[i].getFare());
        }
        int choice = askNumber("Enter destination number: ", 1, destinations.length);
        bus.setDestination(destinations[choice - 1]);
    }

    // Show all seats (polymorphism: each seat prints itself)
    static void showSeats(BusChoice bus) {
        double fare = bus.getDestination().getFare();

        System.out.println("\n---------------- SEATS ----------------");
        System.out.printf("%-10s %-24s %-14s %-10s%n", "Seat No.", "Type", "Price", "Status");
        System.out.println("-------------------------------------------------------");
        for (Seat seat : bus.getSeats()) {
            seat.displayInfo(fare);
        }
        System.out.println("-------------------------------------------------------");
        System.out.println("(Prices already include the destination fare.)");
    }

    // STEP 3: choose seats (many times) - returns the seats booked
    static Seat[] chooseSeats(BusChoice bus) {
        System.out.println("\n--- Step 3: Choose your seats ---");

        Seat[] booked = new Seat[bus.getSeats().length];
        int count = 0;

        while (count < booked.length) {
            showSeats(bus);
            System.out.println("Type a seat number to book it, DONE to finish, or BACK to go back home.");
            System.out.print("Enter seat number: ");
            String input = scanner.nextLine().trim();

            // BACK: release the seats chosen so far and return to the home screen
            if (input.equalsIgnoreCase("BACK")) {
                for (int i = 0; i < count; i++) {
                    booked[i].cancel();
                }
                System.out.println("\nSeat selection cancelled. Your chosen seats were released.");
                return null;
            }

            if (input.equalsIgnoreCase("DONE")) {
                if (count == 0) {
                    System.out.println("Please choose at least one seat first.");
                    continue;
                }
                break;
            }

            Seat seat = bus.findSeat(input);

            if (seat == null) {
                System.out.println("Seat does not exist!");
                continue;
            }

            Bookable booking = seat; // interface reference
            if (booking.book()) {
                booked[count] = seat;
                count++;
                System.out.println("Seat " + seat.getSeatNumber() + " added to your booking.");
            } else {
                System.out.println("That seat is already booked!");
            }
        }

        if (count == booked.length) {
            System.out.println("\nAll seats on this bus are now booked.");
        }

        // Return an array with only the booked seats
        Seat[] result = new Seat[count];
        for (int i = 0; i < count; i++) {
            result[i] = booked[i];
        }
        return result;
    }

    // STEP 4: passenger name
    static String askName() {
        System.out.println("\n--- Step 4: Passenger name ---");
        while (true) {
            System.out.print("Enter passenger name: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name cannot be empty.");
        }
    }

    // STEP 5: choose payment
    static String choosePayment() {
        System.out.println("\n--- Step 5: Choose payment method ---");
        for (int i = 0; i < paymentMethods.length; i++) {
            System.out.println("[" + (i + 1) + "] " + paymentMethods[i]);
        }
        int choice = askNumber("Enter payment number: ", 1, paymentMethods.length);
        return paymentMethods[choice - 1];
    }

    // STEP 6: print ticket
    static double printTicket(BusChoice bus, String name, Seat[] seats, String payment) {
        double fare = bus.getDestination().getFare();
        double total = 0;

        System.out.println("\n==================================================");
        System.out.println("                BUS BOOKING TICKET");
        System.out.println("==================================================");
        System.out.println("Passenger Name : " + name);
        System.out.println("Bus Name       : " + bus.getBusName());
        System.out.println("Route          : " + ORIGIN + " to " + bus.getDestination().getName());
        System.out.println("Travel Date    : " + DATE);
        System.out.println("Departure Time : " + bus.getDepartureTime());
        System.out.println("Payment Method : " + payment);
        System.out.println("--------------------------------------------------");
        System.out.printf("%-10s %-24s %-12s%n", "Seat No.", "Seat Type", "Price");
        System.out.println("--------------------------------------------------");

        for (Seat seat : seats) {
            double price = seat.getPrice() + fare;
            total += price;
            seat.setPassengerName(name);
            System.out.printf("%-10s %-24s PHP %-10.2f%n",
                seat.getSeatNumber(), seat.getSeatType(), price);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Seats Booked: " + seats.length);
        System.out.printf("TOTAL AMOUNT: PHP %.2f%n", total);
        System.out.println("==================================================");
        System.out.println("               BOOKING SUCCESSFUL!");
        System.out.println("==================================================");

        return total;
    }

    // Save one finished booking so it can be shown again at the end
    static void saveBooking(BusChoice bus, String name, Seat[] seats, String payment) {
        savedBus[bookingCount] = bus;
        savedName[bookingCount] = name;
        savedSeats[bookingCount] = seats;
        savedPayment[bookingCount] = payment;
        bookingCount++;
    }

    // Show the whole ticket booking (all bookings made in this run)
    static void printAllTickets() {
        double grandTotal = 0;
        int totalSeats = 0;

        System.out.println("\n##################################################");
        System.out.println("            WHOLE TICKET BOOKING SUMMARY");
        System.out.println("##################################################");

        for (int i = 0; i < bookingCount; i++) {
            System.out.println("\nBooking " + (i + 1) + " of " + bookingCount);
            grandTotal += printTicket(savedBus[i], savedName[i], savedSeats[i], savedPayment[i]);
            totalSeats += savedSeats[i].length;
        }

        System.out.println("\n##################################################");
        System.out.println("Total Bookings    : " + bookingCount);
        System.out.println("Total Seats Booked: " + totalSeats);
        System.out.printf("GRAND TOTAL AMOUNT: PHP %.2f%n", grandTotal);
        System.out.println("##################################################");
    }

    // Count open seats on all buses
    static int totalOpenSeats() {
        int total = 0;
        for (BusChoice bus : buses) {
            total += bus.countOpenSeats();
        }
        return total;
    }

    // AVAILABLE BOOKINGS: check if there are seats to book (no destination needed yet)
    static void showAvailableBookings() {
        System.out.println("\n============== AVAILABLE BOOKINGS ==============");
        System.out.println("Route: " + ORIGIN + "    Date: " + DATE);

        for (BusChoice bus : buses) {
            System.out.println("\n" + bus.getBusName() + " - " + bus.getDepartureTime()
                + "   (Open seats: " + bus.countOpenSeats()
                + " of " + bus.getSeats().length + ")");
            System.out.printf("%-10s %-24s %-14s %-10s%n", "Seat No.", "Type", "Price", "Status");
            System.out.println("-------------------------------------------------------");
            for (Seat seat : bus.getSeats()) {
                seat.displayInfo(0.0);
            }
        }

        System.out.println("\n(Prices are seat prices only. The destination fare is added when you book.)");
    }

    // FIRST SCREEN: returns true to continue to booking, false to cancel
    static boolean readyToBook() {

        if (totalOpenSeats() == 0) {
            System.out.println("\nSorry, all buses are fully booked.");
            return false;
        }

        System.out.println("\n============== START ==============");
        System.out.println("[1] Available Bookings");
        System.out.println("[2] Proceed to Book");
        int choice = askNumber("Enter your choice: ", 1, 2);

        if (choice == 2) {
            return true;
        }

        // Option 1: check availability first, then decide
        showAvailableBookings();

        System.out.println("\n[1] Proceed to Book");
        System.out.println("[2] Cancel");
        return askNumber("Enter your choice: ", 1, 2) == 1;
    }

    // Ask: another booking or done
    static boolean anotherBooking() {
        System.out.println("\n[1] Make another booking");
        System.out.println("[2] Done");
        int choice = askNumber("Enter your choice: ", 1, 2);
        return choice == 1;
    }

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("       BUS TICKET BOOKING SYSTEM");
        System.out.println("======================================");
        System.out.println("From: " + ORIGIN + "    Date: " + DATE);

        boolean again = true;

        while (again) {
            // First screen: check available bookings, then proceed or cancel
            if (!readyToBook()) {
                break;
            }

            BusChoice bus = chooseBus();
            chooseDestination(bus);
            Seat[] seats = chooseSeats(bus);

            // User typed BACK: return to the home screen
            if (seats == null) {
                continue;
            }

            String name = askName();
            String payment = choosePayment();
            printTicket(bus, name, seats, payment);
            saveBooking(bus, name, seats, payment);

            again = anotherBooking();
        }

        if (bookingCount > 0) {
            printAllTickets();
        }

        System.out.println("\nThank you for booking, have a safe ride!");
        scanner.close();
    }
}
