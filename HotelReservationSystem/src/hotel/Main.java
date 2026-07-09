package hotel;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static HotelService service;

    public static void main(String[] args) {
        FileStorage storage = new FileStorage("data");
        service = new HotelService(storage);

        System.out.println("=================================================");
        System.out.println("      WELCOME TO NIET GRAND HOTEL RESERVATIONS");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> searchRooms();
                case "2" -> bookRoom();
                case "3" -> cancelReservation();
                case "4" -> viewBookingDetails();
                case "5" -> viewAllReservations();
                case "6" -> viewAllRooms();
                case "0" -> {
                    running = false;
                    System.out.println("Thank you for using NIET Grand Hotel system. Goodbye!");
                }
                default -> System.out.println("Invalid choice, please try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Search Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Reservation");
        System.out.println("4. View Booking Details (by Reservation ID)");
        System.out.println("5. View All Reservations");
        System.out.println("6. View All Rooms (Admin view)");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static RoomType askRoomTypeFilter() {
        System.out.println("Filter by category? 1. Standard  2. Deluxe  3. Suite  4. Any");
        System.out.print("Enter choice: ");
        String c = sc.nextLine().trim();
        return switch (c) {
            case "1" -> RoomType.STANDARD;
            case "2" -> RoomType.DELUXE;
            case "3" -> RoomType.SUITE;
            default -> null;
        };
    }

    private static void searchRooms() {
        RoomType filter = askRoomTypeFilter();
        List<Room> available = service.searchAvailableRooms(filter);
        System.out.println("\n--- Available Rooms ---");
        if (available.isEmpty()) {
            System.out.println("No available rooms matching your filter.");
            return;
        }
        for (Room r : available) {
            System.out.println(r);
        }
    }

    private static LocalDate readDate(String label) {
        while (true) {
            System.out.print(label + " (yyyy-MM-dd): ");
            String input = sc.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Try again, e.g. 2026-07-15");
            }
        }
    }

    private static void bookRoom() {
        RoomType filter = askRoomTypeFilter();
        List<Room> available = service.searchAvailableRooms(filter);
        if (available.isEmpty()) {
            System.out.println("No available rooms in this category.");
            return;
        }
        System.out.println("\n--- Available Rooms ---");
        for (Room r : available) System.out.println(r);

        System.out.print("\nEnter Room Number to book: ");
        int roomNumber;
        try {
            roomNumber = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter your phone number: ");
        String phone = sc.nextLine().trim();
        Guest guest = new Guest(name, phone);

        LocalDate checkIn = readDate("Check-in date");
        LocalDate checkOut = readDate("Check-out date");
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out must be after check-in. Booking cancelled.");
            return;
        }

        Room targetRoom = available.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst().orElse(null);
        if (targetRoom == null) {
            System.out.println("That room is not available. Booking cancelled.");
            return;
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * targetRoom.getPricePerNight();

        PaymentSimulator.PaymentResult payment = PaymentSimulator.process(sc, total);
        if (!payment.success()) {
            System.out.println("Booking not confirmed since payment failed. Please retry.");
            return;
        }

        Reservation res = service.bookRoom(roomNumber, guest, checkIn, checkOut, payment.reference());
        if (res != null) {
            System.out.println("\nBooking CONFIRMED!");
            System.out.println(res);
        } else {
            System.out.println("Booking failed - room may no longer be available.");
        }
    }

    private static void cancelReservation() {
        System.out.print("Enter Reservation ID to cancel: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }
        boolean cancelled = service.cancelReservation(id);
        if (cancelled) {
            System.out.println("Reservation #" + id + " cancelled successfully. Room is now available.");
        } else {
            System.out.println("Reservation not found or already cancelled.");
        }
    }

    private static void viewBookingDetails() {
        System.out.print("Enter Reservation ID: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }
        Reservation res = service.getReservation(id);
        if (res == null) {
            System.out.println("Reservation not found.");
        } else {
            System.out.println(res);
        }
    }

    private static void viewAllReservations() {
        List<Reservation> all = service.getAllReservations();
        if (all.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : all) {
            System.out.println(r);
        }
    }

    private static void viewAllRooms() {
        System.out.println("\n--- All Rooms ---");
        for (Room r : service.getAllRooms()) {
            System.out.println(r);
        }
    }
}
