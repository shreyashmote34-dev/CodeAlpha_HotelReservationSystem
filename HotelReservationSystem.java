
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

// Room Class
class Room {
    String type;
    int totalRooms;
    double price;

    Room(String type, int totalRooms, double price) {
        this.type = type;
        this.totalRooms = totalRooms;
        this.price = price;
    }
}

// Booking Class
class Booking {
    int bookingId;
    String customerName;
    String roomType;
    String checkIn;
    String checkOut;
    int days;
    double amount;
    String status;

    Booking(int id, String name, String type,
            String in, String out, int days,
            double amount, String status) {

        bookingId = id;
        customerName = name;
        roomType = type;
        checkIn = in;
        checkOut = out;
        this.days = days;
        this.amount = amount;
        this.status = status;
    }

    void display() {
        System.out.println("\nBooking ID: " + bookingId);
        System.out.println("Customer: " + customerName);
        System.out.println("Room Type: " + roomType);
        System.out.println("Check-in: " + checkIn);
        System.out.println("Check-out: " + checkOut);
        System.out.println("Days: " + days);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Status: " + status);
    }
}

// Main Class
public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Booking> bookings = new ArrayList<>();

    static Room[] rooms = {
        new Room("Standard", 10, 1500),
        new Room("Deluxe", 8, 2500),
        new Room("Suite", 5, 4000)
    };

    static final String FILE_NAME = "bookings.txt";

    // Load Booking Data
    static void loadBookings() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (Scanner reader = new Scanner(file)) {

            while (reader.hasNextLine()) {
                String line = reader.nextLine();

                String[] data = line.split("#", -1);

                if (data.length != 8) {
                    continue;
                }

                Booking b = new Booking(
                    Integer.parseInt(data[0]),
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    Integer.parseInt(data[5]),
                    Double.parseDouble(data[6]),
                    data[7]
                );

                bookings.add(b);
            }

        } catch (Exception e) {
            System.out.println("Error loading bookings: " + e.getMessage());
        }
    }

    // Save Booking Data
    static void saveBookings() {

        try (PrintWriter writer =
             new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Booking b : bookings) {

                writer.println(
                    b.bookingId + "#" +
                    b.customerName + "#" +
                    b.roomType + "#" +
                    b.checkIn + "#" +
                    b.checkOut + "#" +
                    b.days + "#" +
                    b.amount + "#" +
                    b.status
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Find Room
    static Room findRoom(int choice) {

        if (choice >= 1 && choice <= rooms.length) {
            return rooms[choice - 1];
        }

        return null;
    }

    // Calculate Available Rooms
    static int availableRooms(Room room,
                              LocalDate in,
                              LocalDate out) {

        int booked = 0;

        for (Booking b : bookings) {

            if (b.status.equals("Booked") &&
                b.roomType.equals(room.type)) {

                LocalDate oldIn = LocalDate.parse(b.checkIn);
                LocalDate oldOut = LocalDate.parse(b.checkOut);

                if (in.isBefore(oldOut) && out.isAfter(oldIn)) {
                    booked++;
                }
            }
        }

        return room.totalRooms - booked;
    }

    // Input Dates
    static LocalDate[] getDates() {

        try {
            System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
            LocalDate in = LocalDate.parse(sc.nextLine());

            System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
            LocalDate out = LocalDate.parse(sc.nextLine());

            if (in.isBefore(LocalDate.now()) || !out.isAfter(in)) {
                System.out.println("Invalid dates!");
                return null;
            }

            return new LocalDate[]{in, out};

        } catch (Exception e) {
            System.out.println("Invalid date format! Use YYYY-MM-DD.");
            return null;
        }
    }

    // Search Rooms
    static void searchRooms() {

        System.out.println("\n===== SEARCH AVAILABLE ROOMS =====");

        LocalDate[] dates = getDates();

        if (dates == null) return;

        for (Room r : rooms) {

            System.out.println("\nRoom Type: " + r.type);
            System.out.println("Price Per Day: Rs. " + r.price);
            System.out.println("Available Rooms: " +
                availableRooms(r, dates[0], dates[1]));
        }
    }

    // Book Room
    static void bookRoom() {

        System.out.println("\n===== ROOM BOOKING =====");

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty() || name.contains("#")) {
            System.out.println("Invalid customer name!");
            return;
        }

        System.out.println("\n1. Standard - Rs.1500/day");
        System.out.println("2. Deluxe   - Rs.2500/day");
        System.out.println("3. Suite    - Rs.4000/day");

        System.out.print("Select Room Type: ");

        int choice;

        try {
            choice = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
            return;
        }

        Room room = findRoom(choice);

        if (room == null) {
            System.out.println("Invalid room selection!");
            return;
        }

        LocalDate[] dates = getDates();

        if (dates == null) return;

        LocalDate in = dates[0];
        LocalDate out = dates[1];

        int available = availableRooms(room, in, out);

        if (available <= 0) {
            System.out.println("Sorry! No rooms available.");
            return;
        }

        int days = (int) ChronoUnit.DAYS.between(in, out);

        double amount = days * room.price;

        System.out.println("\n===== BOOKING SUMMARY =====");
        System.out.println("Customer Name: " + name);
        System.out.println("Room Type: " + room.type);
        System.out.println("Total Days: " + days);
        System.out.println("Total Amount: Rs. " + amount);

        System.out.println("\n===== PAYMENT =====");
        System.out.println("1. Pay Now");
        System.out.println("2. Cancel");

        System.out.print("Enter Payment Choice: ");

        int pay;

        try {
            pay = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid payment choice!");
            return;
        }

        if (pay == 1) {

            int id = 1001;

            for (Booking b : bookings) {
                if (b.bookingId >= id) {
                    id = b.bookingId + 1;
                }
            }

            Booking booking = new Booking(
                id,
                name,
                room.type,
                in.toString(),
                out.toString(),
                days,
                amount,
                "Booked"
            );

            bookings.add(booking);
            saveBookings();

            System.out.println("\nPayment Successful!");
            System.out.println("Room Booked Successfully!");
            System.out.println("Booking ID: " + id);

        } else if (pay == 2) {
            System.out.println("Booking Cancelled!");
        } else {
            System.out.println("Invalid payment choice!");
        }
    }

    // View Booking Details
    static void viewBookings() {

        System.out.println("\n===== BOOKING DETAILS =====");

        if (bookings.isEmpty()) {
            System.out.println("No bookings found!");
            return;
        }

        for (Booking b : bookings) {
            b.display();
        }
    }

    // Cancel Booking
    static void cancelBooking() {

        System.out.println("\n===== CANCEL RESERVATION =====");

        System.out.print("Enter Booking ID: ");

        int id;

        try {
            id = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Booking ID!");
            return;
        }

        for (Booking b : bookings) {

            if (b.bookingId == id && b.status.equals("Booked")) {

                b.status = "Cancelled";

                saveBookings();

                System.out.println("Reservation Cancelled Successfully!");
                System.out.println("Refund Simulation Successful!");
                return;
            }
        }

        System.out.println("Booking Not Found!");
    }

    // Main Method
    public static void main(String[] args) {

        loadBookings();

        int choice = 0;

        do {

            System.out.println("\n==================================");
            System.out.println("      HOTEL RESERVATION SYSTEM");
            System.out.println("==================================");

            System.out.println("1. Search Available Rooms");
            System.out.println("2. Book Hotel Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");

            System.out.print("\nEnter Your Choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {

                case 1:
                    searchRooms();
                    break;

                case 2:
                    bookRoom();
                    break;

                case 3:
                    cancelBooking();
                    break;

                case 4:
                    viewBookings();
                    break;

                case 5:
                    System.out.println("Thank You for Using Hotel Reservation System!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
