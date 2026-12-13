
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookingApp {

    static Scanner scanner = new Scanner(System.in);

    static final String ORIGIN = "Cebu";
    static final DateTimeFormatter TRAVEL_DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    static String getCurrentBookingDateTime() {
        return LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("MMMM dd, yyyy - hh:mm:ss a"));
    }

    static String getCurrentBookingDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
    }

    static BusChoice[] buses = createBuses();
    static String selectedTravelDate;
    static Map<String, BusChoice[]> busSchedules = new HashMap<>();

    static Destination[] destinations = {
        new Destination("Calbayog", 0.00),
        new Destination("Catbalogan", 100.00),
        new Destination("Tacloban", 150.00),
        new Destination("Ormoc", 200.00)
    };

    // DEMO ONLY: fictional labels, not real payment accounts.
    static final String GCASH_ACCOUNT_NAME = "DEMO GCASH ACCOUNT";
    static final String GCASH_ACCOUNT_NUMBER = "DEMO-GCASH-001";
    static final String BDO_ACCOUNT_NAME = "DEMO BDO ACCOUNT";
    static final String BDO_ACCOUNT_NUMBER = "DEMO-BDO-001";
    static final String BPI_ACCOUNT_NAME = "DEMO BPI ACCOUNT";
    static final String BPI_ACCOUNT_NUMBER = "DEMO-BPI-001";

    // Put your QR image files in the same folder as BookingApp.java.
    static final String GCASH_QR_FILE = "gcash-qr.png";
    static final String BDO_QR_FILE = "bdo-qr.png";
    static final String BPI_QR_FILE = "bpi-qr.png";

    static String[] paymentMethods = {
        "Cash", "GCash", "BDO Bank", "BPI Bank", "Credit/Debit Card"
    };

    // Saved bookings
    static BusChoice[] savedBus = new BusChoice[300];
    static String[] savedName = new String[300];
    static Seat[][] savedSeats = new Seat[300][];
    static String[] savedPayment = new String[300];
    static String[] savedPassengerType = new String[300];
    static String[] savedIdNumber = new String[300];
    static boolean[] savedCancelled = new boolean[300];
    static double[] savedTotal = new double[300];
    static String[] savedBookingDate = new String[300];
    static String[] savedTravelDate = new String[300];

    static int bookingCount = 0;
    static boolean receiptSavingEnabled = true;
    static boolean exitRequested = false;

    // Create the bus schedules.
    static BusChoice[] createBuses() {
        return new BusChoice[] {
            new BusChoice("Cebu Provincial Express", "8:00 AM"),
            new BusChoice("Island Star Liner", "1:00 PM"),
            new BusChoice("Night Owl Transit", "8:00 PM")
        };
    }

    // Each travel date has its own bus and seat availability.
    static void selectTravelDate(LocalDate date) {
        String dateKey = date.toString();

        if (selectedTravelDate != null) {
            busSchedules.put(selectedTravelDate, buses);
        }

        buses = busSchedules.get(dateKey);

        if (buses == null) {
            buses = createBuses();
        }

        selectedTravelDate = dateKey;
    }

    // Ask the user for a valid boarding date.
    static LocalDate askTravelDate() {
        while (true) {
            System.out.println("\n--- SELECT YOUR TRAVEL DATE ---");
            System.out.println("Date format: YYYY-MM-DD");
            System.out.println("Example: 2026-12-15");

            System.out.print("Enter boarding date: ");

            try {
                LocalDate date = LocalDate.parse(scanner.nextLine().trim());

                if (!date.isBefore(LocalDate.now())) {
                    return date;
                }

                System.out.println("Boarding date cannot be in the past.");

            } catch (java.time.format.DateTimeParseException e) {
                System.out.println(
                    "Please enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    static String formatTravelDate(String date) {
        return LocalDate.parse(date).format(TRAVEL_DATE_FORMAT);
    }

    // Ask for a number between min and max.
    static int askNumber(String message, int min, int max) {
        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(scanner.nextLine().trim());

                if (number >= min && number <= max) {
                    return number;
                }

            } catch (NumberFormatException e) {
                // Ask again if the input is not a number.
            }

            System.out.println(
                "Please enter a number from " + min + " to " + max + ".");
        }
    }

    // STEP 1: Choose bus.
    // 0 returns the user to the Main Menu.
    static BusChoice chooseBus() {
        System.out.println("\n--- STEP 1: CHOOSE YOUR BUS ---");

        for (int i = 0; i < buses.length; i++) {
            System.out.printf("[%d] %-26s %-9s Open seats: %d%n",
                i + 1,
                buses[i].getBusName(),
                buses[i].getDepartureTime(),
                buses[i].countOpenSeats());
        }

        System.out.println("[0] Back to Main Menu");

        while (true) {
            int choice = askNumber(
                "Enter bus number: ", 0, buses.length);

            if (choice == 0) {
                System.out.println("Returning to Main Menu...");
                return null;
            }

            if (buses[choice - 1].countOpenSeats() > 0) {
                return buses[choice - 1];
            }

            System.out.println(
                "That bus is fully booked. Please choose another bus.");
        }
    }

    // STEP 2: Choose destination.
    static void chooseDestination(BusChoice bus) {
        System.out.println("\n--- STEP 2: CHOOSE YOUR DESTINATION ---");

        if (bus.hasBookings() && bus.getDestination() != null) {
            System.out.println(
                "This bus already has bookings, so the destination is: "
                + bus.getDestination().getName());
            return;
        }

        for (int i = 0; i < destinations.length; i++) {
            System.out.printf("[%d] %-12s (added fare: PHP %.2f)%n",
                i + 1,
                destinations[i].getName(),
                destinations[i].getFare());
        }

        int choice = askNumber(
            "Enter destination number: ", 1, destinations.length);

        bus.setDestination(destinations[choice - 1]);
    }

    // Display available seats.
    static void showSeats(BusChoice bus) {
        double fare = bus.getDestination().getFare();

        System.out.println(
            "\n====================== AVAILABLE SEATS ======================");

        System.out.println("REGULAR SEATS");
        System.out.printf("%-8s %-25s %-14s %-12s%n",
            "Seat", "Seat Type", "Price", "Status");

        System.out.println(
            "--------------------------------------------------------------");

        for (Seat seat : bus.getSeats()) {
            if (seat.getSeatType().startsWith("Regular")) {
                String status = seat.getStatus().equalsIgnoreCase("Open")
                    ? "OPEN" : "BOOKED";

                System.out.printf("%-8s %-25s PHP %-9.2f %-12s%n",
                    seat.getSeatNumber(),
                    seat.getSeatType(),
                    seat.getPrice() + fare,
                    status);
            }
        }

        System.out.println("Included: Complimentary drinking water");

        System.out.println("\nVIP SEATS");
        System.out.printf("%-8s %-25s %-14s %-12s%n",
            "Seat", "Seat Type", "Price", "Status");

        System.out.println(
            "--------------------------------------------------------------");

        for (Seat seat : bus.getSeats()) {
            if (seat.getSeatType().startsWith("VIP")) {
                String status = seat.getStatus().equalsIgnoreCase("Open")
                    ? "OPEN" : "BOOKED";

                System.out.printf("%-8s %-25s PHP %-9.2f %-12s%n",
                    seat.getSeatNumber(),
                    seat.getSeatType(),
                    seat.getPrice() + fare,
                    status);
            }
        }

        System.out.println(
            "Included VIP services: Free meal, gift bag, priority boarding");

        System.out.println(
            "==============================================================");

        System.out.println(
            "Prices include destination fare. Booked seats are unavailable.");
    }

    // STEP 3: Choose seats.
    static Seat[] chooseSeats(BusChoice bus) {
        System.out.println("\n--- STEP 3: CHOOSE YOUR SEATS ---");

        Seat[] booked = new Seat[bus.getSeats().length];
        int count = 0;

        showSeats(bus);

        while (count < booked.length) {
            System.out.println(
                "Enter a seat number to book it immediately, DONE to finish "
                + "seat selection, or BACK to cancel seat selection.");

            System.out.print("Enter seat number: ");
            String input = scanner.nextLine().trim();

            // BACK releases the selected seats.
            if (input.equalsIgnoreCase("BACK")) {
                for (int i = 0; i < count; i++) {
                    booked[i].cancel();
                }

                System.out.println(
                    "\nSeat selection cancelled. Your chosen seats were released.");

                return null;
            }

            if (input.equalsIgnoreCase("DONE")) {
                if (count == 0) {
                    System.out.println(
                        "Please choose at least one seat first.");
                    continue;
                }

                break;
            }

            Seat seat = bus.findSeat(input);

            if (seat == null) {
                System.out.println("Seat does not exist!");
                continue;
            }

            Bookable booking = seat;

            if (booking.book()) {
                booked[count] = seat;
                count++;

                System.out.println(
                    "Seat " + seat.getSeatNumber()
                    + " is now BOOKED and added to your booking.");

            } else {
                System.out.println("That seat is already booked!");
            }
        }

        if (count == booked.length) {
            System.out.println(
                "\nAll seats on this bus are now booked.");
        }

        Seat[] result = new Seat[count];

        for (int i = 0; i < count; i++) {
            result[i] = booked[i];
        }

        return result;
    }

    // STEP 4: Passenger name.
    static String askName() {
        System.out.println("\n--- STEP 4: PASSENGER NAME ---");

        while (true) {
            System.out.print("Enter passenger name: ");
            String name = scanner.nextLine().trim();

            if (!name.isEmpty()) {
                return name;
            }

            System.out.println("Name cannot be empty.");
        }
    }

    // Passenger discount category.
    static String askPassengerType() {
        System.out.println("\n--- PASSENGER CATEGORY ---");
        System.out.println("[1] Regular Passenger");
        System.out.println("[2] PWD (20% discount)");
        System.out.println("[3] Senior Citizen (20% discount)");

        int choice = askNumber(
            "Select passenger category: ", 1, 3);

        if (choice == 2) return "PWD";
        if (choice == 3) return "Senior Citizen";

        return "Regular";
    }

    static String askDiscountId(String passengerType) {
        if (passengerType.equals("Regular")) {
            return "N/A";
        }

        while (true) {
            System.out.print(
                "Enter " + passengerType + " ID number: ");

            String id = scanner.nextLine().trim();

            if (!id.isEmpty()) {
                return id;
            }

            System.out.println("ID number cannot be empty.");
        }
    }

    static double getDiscountRate(String passengerType) {
        return (passengerType.equals("PWD")
            || passengerType.equals("Senior Citizen")) ? 0.20 : 0.0;
    }

    // Determine seat benefits.
    static String getSeatBenefits(Seat seat) {
        String type = seat.getSeatType().toLowerCase();

        if (type.contains("vip")) {
            return "Free meal + gift bag + priority boarding";
        }

        if (type.contains("premium")) {
            return "Free snack + gift bag";
        }

        if (type.contains("regular") || type.contains("standard")) {
            return "Complimentary drinking water";
        }

        return "Standard service (see seat type)";
    }

    // Calculate the total amount.
    static double calculateTotal(
        BusChoice bus, Seat[] seats, String passengerType) {

        double subtotal = 0.0;
        double destinationFare = bus.getDestination().getFare();

        for (Seat seat : seats) {
            subtotal += seat.getPrice() + destinationFare;
        }

        return subtotal - (subtotal * getDiscountRate(passengerType));
    }

    // Display a QR image in console block characters.
    static void showQrCode(String fileName, String title) {
        File qrFile = new File(fileName);

        if (!qrFile.exists()) {
            System.out.println("QR image not found: " + fileName);
            System.out.println(
                "Add the supplied demo QR image to the project folder.");
            return;
        }

        try {
            BufferedImage image = ImageIO.read(qrFile);

            if (image == null) {
                System.out.println(
                    "Could not read QR image: " + fileName);
                return;
            }

            System.out.println("\n" + title);

            int maxDimension = 45;

            double scale = Math.min(
                1.0,
                (double) maxDimension
                / Math.max(image.getWidth(), image.getHeight()));

            int width = Math.max(
                1, (int) Math.round(image.getWidth() * scale));

            int height = Math.max(
                1, (int) Math.round(image.getHeight() * scale));

            for (int y = 0; y < height; y += 2) {
                for (int x = 0; x < width; x++) {
                    boolean topDark =
                        isDarkPixel(image, x, y, width, height);

                    boolean bottomDark = y + 1 < height
                        && isDarkPixel(image, x, y + 1, width, height);

                    if (topDark && bottomDark) {
                        System.out.print('\u2588');
                    } else if (topDark) {
                        System.out.print('\u2580');
                    } else if (bottomDark) {
                        System.out.print('\u2584');
                    } else {
                        System.out.print(' ');
                    }
                }

                System.out.println();
            }

        } catch (IOException e) {
            System.out.println(
                "Could not read QR image: " + e.getMessage());
        }
    }

    static boolean isDarkPixel(
        BufferedImage image, int x, int y, int width, int height) {

        int sourceX = Math.min(
            image.getWidth() - 1,
            (int) ((x + 0.5) * image.getWidth() / width));

        int sourceY = Math.min(
            image.getHeight() - 1,
            (int) ((y + 0.5) * image.getHeight() / height));

        int color = image.getRGB(sourceX, sourceY);

        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;

        return (red * 299 + green * 587 + blue * 114) / 1000 < 128;
    }

    // STEP 5: Choose payment.
    // This program does not verify payments online.
    static String choosePayment(double total) {
        System.out.println("\n--- STEP 5: CHOOSE PAYMENT METHOD ---");
        System.out.println("*** SCHOOL PROJECT DEMO: NO REAL PAYMENTS ***");

        for (int i = 0; i < paymentMethods.length; i++) {
            System.out.println(
                "[" + (i + 1) + "] " + paymentMethods[i]);
        }

        int choice = askNumber(
            "Enter payment number: ", 1, paymentMethods.length);

        String method = paymentMethods[choice - 1];

        System.out.printf("\nAmount to pay: PHP %.2f%n", total);

        if (choice == 1) {
            System.out.println(
                "Please pay the amount in cash to the bus staff.");

            return "Cash - to be collected by bus staff";
        }

        if (choice == 2) {
            System.out.println("\n--- GCASH DEMO PAYMENT DETAILS ---");
            System.out.println(
                "*** DEMONSTRATION ONLY - NOT A REAL PAYMENT ***");

            System.out.println("Account Name   : " + GCASH_ACCOUNT_NAME);
            System.out.println("GCash Number   : " + GCASH_ACCOUNT_NUMBER);

            showQrCode(
                GCASH_QR_FILE, "GCash QR Code - Scan to Pay");

        } else if (choice == 3) {
            System.out.println("\n--- BDO BANK DEMO PAYMENT DETAILS ---");
            System.out.println(
                "*** DEMONSTRATION ONLY - NOT A REAL PAYMENT ***");

            System.out.println("Account Name   : " + BDO_ACCOUNT_NAME);
            System.out.println("Account Number : " + BDO_ACCOUNT_NUMBER);

            showQrCode(
                BDO_QR_FILE, "BDO QR Code - Scan to Pay");

        } else if (choice == 4) {
            System.out.println("\n--- BPI BANK DEMO PAYMENT DETAILS ---");
            System.out.println(
                "*** DEMONSTRATION ONLY - NOT A REAL PAYMENT ***");

            System.out.println("Account Name   : " + BPI_ACCOUNT_NAME);
            System.out.println("Account Number : " + BPI_ACCOUNT_NUMBER);

            showQrCode(
                BPI_QR_FILE, "BPI QR Code - Scan to Pay");

        } else {
            System.out.println(
                "*** DEMONSTRATION ONLY - NO CARD CHARGE WILL BE MADE ***");

            System.out.println(
                "This is a sample card payment for project demonstration.");
        }

        System.out.println(
            "\nThis is a simulated payment flow. No money will be transferred.");

        System.out.println(
            "Enter any sample reference number to continue the demonstration.");

        System.out.print("Enter transaction/reference number: ");

        String reference = scanner.nextLine().trim();

        while (reference.isEmpty()) {
            System.out.print(
                "Reference number cannot be empty. Enter it again: ");

            reference = scanner.nextLine().trim();
        }

        System.out.println(
            "This confirmation is only for the school-project demo.");

        System.out.println("[1] I have completed the payment");
        System.out.println("[2] Go back and choose another method");

        int confirmation = askNumber(
            "Enter your choice: ", 1, 2);

        if (confirmation == 2) {
            return choosePayment(total);
        }

        return method + " | Demo Reference: " + reference
            + " | SIMULATED - NOT A REAL PAYMENT";
    }

    // Create and display the ticket receipt.
    static double printTicket(
        BusChoice bus,
        String name,
        Seat[] seats,
        String payment,
        String passengerType,
        String idNumber,
        String travelDate) {

        double destinationFare = bus.getDestination().getFare();
        double seatSubtotal = 0.0;
        double destinationSubtotal = destinationFare * seats.length;
        double total = 0.0;
        double discountRate = getDiscountRate(passengerType);

        String receiptNumber = "BKR-" + System.currentTimeMillis();
        String generatedAt = getCurrentBookingDateTime();

        String paymentMethod = payment;
        String reference = "N/A";
        String paymentStatus;

        if (payment.contains(" | Demo Reference: ")) {
            int splitAt = payment.indexOf(" | Demo Reference: ");

            paymentMethod = payment.substring(0, splitAt);

            reference = payment.substring(
                splitAt + " | Demo Reference: ".length());
        }

        if (payment.startsWith("Cash")) {
            paymentStatus = "TO BE COLLECTED BY BUS STAFF";

        } else if (payment.contains("SIMULATED - NOT A REAL PAYMENT")) {
            paymentStatus = "DEMO CONFIRMATION ONLY - NOT VERIFIED";

        } else {
            paymentStatus = "FOR MANUAL VERIFICATION";
        }

        StringBuilder receipt = new StringBuilder();

        receipt.append(
            "===============================================================\n");

        receipt.append(
            "                 BUS TICKET BOOKING SYSTEM\n");

        receipt.append(
            "                    OFFICIAL RECEIPT\n");

        receipt.append(
            "===============================================================\n");

        receipt.append("Receipt No.       : ")
            .append(receiptNumber).append("\n");

        receipt.append("Booking Date/Time : ")
            .append(generatedAt).append("\n");

        receipt.append(
            "Booking Status    : CONFIRMED - BOOKING COMPLETE\n");

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append("PASSENGER INFORMATION\n");

        receipt.append("Passenger Name    : ")
            .append(name).append("\n");

        receipt.append("Passenger Category: ")
            .append(passengerType).append("\n");

        receipt.append("PWD/Senior ID No.  : ")
            .append(idNumber).append("\n");

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append("TRIP INFORMATION\n");

        receipt.append("Bus Operator      : ")
            .append(bus.getBusName()).append("\n");

        receipt.append("Origin            : ")
            .append(ORIGIN).append("\n");

        receipt.append("Destination       : ")
            .append(bus.getDestination().getName()).append("\n");

        receipt.append("Travel Date       : ")
            .append(formatTravelDate(travelDate)).append("\n");

        receipt.append("Departure Time    : ")
            .append(bus.getDepartureTime()).append("\n");

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append("SEAT AND FARE DETAILS\n");

        receipt.append(String.format(
            "%-9s %-22s %13s %15s %13s%n",
            "Seat", "Seat Type", "Seat Fare",
            "Destination", "Line Total"));

        receipt.append(
            "---------------------------------------------------------------\n");

        for (Seat seat : seats) {
            double baseFare = seat.getPrice();
            double lineTotal = baseFare + destinationFare;

            seatSubtotal += baseFare;
            total += lineTotal;

            seat.setPassengerName(name);

            receipt.append(String.format(
                "%-9s %-22s PHP %9.2f PHP %9.2f PHP %9.2f%n",
                seat.getSeatNumber(),
                seat.getSeatType(),
                baseFare,
                destinationFare,
                lineTotal));

            receipt.append("          Included service: ")
                .append(getSeatBenefits(seat)).append("\n");
        }

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append(String.format(
            "Number of Seats    : %d%n", seats.length));

        receipt.append(String.format(
            "Seat Fare Subtotal : PHP %.2f%n", seatSubtotal));

        receipt.append(String.format(
            "Destination Fees   : PHP %.2f%n", destinationSubtotal));

        receipt.append("Additional Charges : PHP 0.00\n");

        double discountAmount = total * discountRate;

        receipt.append(String.format(
            "Discount (%3.0f%%)       : -PHP %.2f%n",
            discountRate * 100, discountAmount));

        total -= discountAmount;

        receipt.append(String.format(
            "TOTAL AMOUNT DUE   : PHP %.2f%n", total));

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append("PAYMENT INFORMATION\n");

        receipt.append("Payment Method     : ")
            .append(paymentMethod).append("\n");

        receipt.append(
            "Discount ID Check  : ID number recorded; manual validation required\n");

        receipt.append("Transaction Ref.   : ")
            .append(reference).append("\n");

        receipt.append("Payment Status     : ")
            .append(paymentStatus).append("\n");

        receipt.append(
            "---------------------------------------------------------------\n");

        receipt.append("IMPORTANT REMINDERS\n");

        receipt.append(
            "1. Please arrive at the terminal before departure.\n");

        receipt.append(
            "2. Present this receipt/ticket to the bus staff.\n");

        receipt.append(
            "3. Check your destination, travel date, and seat number.\n");

        receipt.append(
            "4. Keep this receipt for your travel reference.\n");

        receipt.append(
            "===============================================================\n");

        receipt.append(
            "       THANK YOU FOR CHOOSING OUR BUS SERVICE!\n");

        receipt.append(
            "             HAVE A SAFE AND HAPPY TRIP!\n");

        receipt.append(
            "===============================================================\n");

        receipt.append(
            "SCHOOL PROJECT DEMO: QR codes and e-payment confirmations are\n");

        receipt.append(
            "simulated only. No real payment is received or verified.\n");

        System.out.println("\n" + receipt.toString());

        if (receiptSavingEnabled) {
            saveReceipt(receipt.toString());
        }

        return total;
    }

    // Save the detailed receipt as a text file.
    static void saveReceipt(String receipt) {
        String fileName = "Receipt_" + System.currentTimeMillis() + ".txt";

        try (PrintWriter writer = new PrintWriter(fileName)) {
            writer.print(receipt);

            System.out.println(
                "Detailed receipt saved as: " + fileName);

        } catch (IOException e) {
            System.out.println(
                "Could not save receipt: " + e.getMessage());
        }
    }

    // Save one completed booking.
    static void saveBooking(
        BusChoice bus,
        String name,
        Seat[] seats,
        String payment,
        String passengerType,
        String idNumber,
        double total) {

        if (bookingCount >= savedBus.length) {
            System.out.println(
                "Booking storage is full for this demo run.");
            return;
        }

        savedBus[bookingCount] = bus;
        savedName[bookingCount] = name;
        savedSeats[bookingCount] = seats;
        savedPayment[bookingCount] = payment;
        savedPassengerType[bookingCount] = passengerType;
        savedIdNumber[bookingCount] = idNumber;
        savedCancelled[bookingCount] = false;
        savedTotal[bookingCount] = total;
        savedBookingDate[bookingCount] = getCurrentBookingDateTime();
        savedTravelDate[bookingCount] = selectedTravelDate;

        bookingCount++;
    }

    // Manage and cancel reservations.
    static void manageReservations() {
        System.out.println(
            "\n================ BOOKING MANAGEMENT ================");

        boolean found = false;

        for (int i = 0; i < bookingCount; i++) {
            if (!savedCancelled[i]) {
                found = true;

                System.out.printf(
                    "[%d] %-18s | %s to %s | Travel: %s | Seats: ",
                    i + 1,
                    savedName[i],
                    ORIGIN,
                    savedBus[i].getDestination().getName(),
                    formatTravelDate(savedTravelDate[i]));

                for (Seat seat : savedSeats[i]) {
                    System.out.print(seat.getSeatNumber() + " ");
                }

                System.out.printf(
                    "| Amount: PHP %.2f | BOOKED%n",
                    savedTotal[i]);
            }
        }

        if (!found) {
            System.out.println(
                "There are no active reservations to manage.");
            return;
        }

        System.out.println("[0] Go back");

        int choice = askNumber(
            "Enter reservation number to cancel: ", 0, bookingCount);

        if (choice == 0) {
            return;
        }

        int index = choice - 1;

        if (savedCancelled[index]) {
            System.out.println(
                "That reservation has already been cancelled.");
            return;
        }

        if (savedBus[index] == null) {
            System.out.println("Invalid reservation selection.");
            return;
        }

        System.out.println("\nReservation: " + savedName[index]);

        System.out.printf(
            "Refund amount (demo calculation): PHP %.2f%n",
            savedTotal[index]);

        System.out.println("[1] Confirm cancellation");
        System.out.println("[2] Keep reservation");

        if (askNumber("Choose an option: ", 1, 2) == 2) {
            System.out.println(
                "Reservation kept. No changes were made.");
            return;
        }

        // Release each seat immediately.
        for (Seat seat : savedSeats[index]) {
            seat.cancel();
        }

        savedCancelled[index] = true;

        System.out.println(
            "\n================ CANCELLATION / REFUND RECEIPT ================");

        System.out.println("Passenger          : " + savedName[index]);

        System.out.println(
            "Travel Date        : "
            + formatTravelDate(savedTravelDate[index]));

        System.out.println(
            "Original Booking   : " + savedBookingDate[index]);

        System.out.println(
            "Cancelled At       : " + getCurrentBookingDateTime());

        System.out.println("Released Seats     : ");

        for (Seat seat : savedSeats[index]) {
            System.out.println("  - " + seat.getSeatNumber());
        }

        System.out.printf(
            "Refund Amount      : PHP %.2f%n",
            savedTotal[index]);

        if (savedPayment[index].startsWith("Cash")) {
            System.out.println(
                "Refund Status      : DEMO CASH REFUND - STAFF ACTION REQUIRED");

        } else {
            System.out.println(
                "Refund Status      : SIMULATED REFUND - NOT TRANSFERRED");
        }

        System.out.println(
            "The seats are now OPEN and available for booking.");

        System.out.println(
            "===============================================================");
    }

    // Display all active tickets.
    static void printAllTickets() {
        double grandTotal = 0;
        int totalSeats = 0;

        System.out.println(
            "\n##################################################");

        System.out.println(
            "            WHOLE TICKET BOOKING SUMMARY");

        System.out.println(
            "##################################################");

        receiptSavingEnabled = false;

        int activeBookings = 0;

        for (int i = 0; i < bookingCount; i++) {
            if (!savedCancelled[i]) {
                activeBookings++;

                System.out.println(
                    "\nActive Booking " + activeBookings);

                grandTotal += printTicket(
                    savedBus[i],
                    savedName[i],
                    savedSeats[i],
                    savedPayment[i],
                    savedPassengerType[i],
                    savedIdNumber[i],
                    savedTravelDate[i]);

                totalSeats += savedSeats[i].length;
            }
        }

        receiptSavingEnabled = true;

        System.out.println(
            "\n##################################################");

        System.out.println(
            "Total Active Bookings: " + activeBookings);

        System.out.println(
            "Total Seats Booked: " + totalSeats);

        System.out.printf(
            "GRAND TOTAL AMOUNT: PHP %.2f%n", grandTotal);

        System.out.println(
            "##################################################");
    }

    // Count open seats on all buses for the selected date.
    static int totalOpenSeats() {
        int total = 0;

        for (BusChoice bus : buses) {
            total += bus.countOpenSeats();
        }

        return total;
    }

    // Display available bookings for the selected date.
    static void showAvailableBookings() {
        System.out.println(
            "\n============== AVAILABLE BOOKINGS ==============");

        System.out.println(
            "Route: " + ORIGIN + "    Date: "
            + formatTravelDate(selectedTravelDate));

        for (BusChoice bus : buses) {
            System.out.println(
                "\n" + bus.getBusName() + " - " + bus.getDepartureTime()
                + "   (Open seats: " + bus.countOpenSeats()
                + " of " + bus.getSeats().length + ")");

            System.out.printf(
                "%-10s %-24s %-14s %-10s%n",
                "Seat No.", "Type", "Price", "Status");

            System.out.println(
                "-------------------------------------------------------");

            for (Seat seat : bus.getSeats()) {
                String status =
                    seat.getStatus().equalsIgnoreCase("Open")
                    ? "OPEN" : "BOOKED";

                System.out.printf(
                    "%-10s %-24s PHP %-10.2f %-10s%n",
                    seat.getSeatNumber(),
                    seat.getSeatType(),
                    seat.getPrice(),
                    status);
            }
        }

        System.out.println(
            "\n(Prices are seat prices only. The destination fare is added when you book.)");
    }

    // Main Menu.
    static boolean readyToBook() {
        while (true) {
            System.out.println(
                "\n==================== MAIN MENU ====================");

            System.out.println("[1] Available Bookings");
            System.out.println("[2] Proceed to Book");
            System.out.println("[3] Manage / Cancel Reservation");
            System.out.println("[4] Exit");

            int choice = askNumber(
                "Enter your choice: ", 1, 4);

            if (choice == 2) {
                if (totalOpenSeats() == 0) {
                    System.out.println(
                        "\nSorry, all seats are currently booked.");
                } else {
                    return true;
                }

            } else if (choice == 3) {
                manageReservations();

            } else if (choice == 4) {
                exitRequested = true;
                return false;

            } else {
                showAvailableBookings();
            }
        }
    }

    // Ask if the user wants to make another booking.
    static boolean anotherBooking() {
        System.out.println("\n[1] Make another booking");
        System.out.println("[2] Done");

        int choice = askNumber(
            "Enter your choice: ", 1, 2);

        return choice == 1;
    }

    public static void main(String[] args) {

        System.out.println(" BUS TICKET BOOKING SYSTEM");
        System.out.println(
            "Booking Date: " + getCurrentBookingDate());

        boolean again = true;

        while (again) {

            // Ask for the boarding date.
            LocalDate travelDate = askTravelDate();

            selectTravelDate(travelDate);

            System.out.println(
                "Scheduled Travel Date: "
                + travelDate.format(TRAVEL_DATE_FORMAT));

            // Display Main Menu.
            if (!readyToBook()) {
                break;
            }

            // Choose bus.
            BusChoice bus = chooseBus();

            // If the user selects 0, return to the Main Menu.
            if (bus == null) {
                continue;
            }

            chooseDestination(bus);

            Seat[] seats = chooseSeats(bus);

            // BACK returns to the Main Menu.
            if (seats == null) {
                continue;
            }

            String name = askName();

            String passengerType = askPassengerType();

            String idNumber = askDiscountId(passengerType);

            double total = calculateTotal(
                bus, seats, passengerType);

            String payment = choosePayment(total);

            double paidTotal = printTicket(
                bus,
                name,
                seats,
                payment,
                passengerType,
                idNumber,
                selectedTravelDate);

            saveBooking(
                bus,
                name,
                seats,
                payment,
                passengerType,
                idNumber,
                paidTotal);

            again = anotherBooking();
        }

        if (bookingCount > 0 && !exitRequested) {
            printAllTickets();
        }

        System.out.println(
            "\nThank you for Visithing Us!");

        scanner.close();
    }
}
