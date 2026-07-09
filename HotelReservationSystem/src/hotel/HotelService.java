package hotel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelService {
    private final List<Room> rooms;
    private final List<Reservation> reservations;
    private final FileStorage storage;
    private int nextReservationId;

    public HotelService(FileStorage storage) {
        this.storage = storage;
        this.rooms = storage.loadRooms();
        this.reservations = storage.loadReservations();

        if (rooms.isEmpty()) {
            seedDefaultRooms();
        }
        this.nextReservationId = reservations.stream()
                .mapToInt(Reservation::getReservationId)
                .max()
                .orElse(0) + 1;
    }

    // Seeds rooms 101-120 the first time the app runs (no data on disk yet)
    private void seedDefaultRooms() {
        for (int i = 0; i < 20; i++) {
            int roomNumber = 101 + i;
            RoomType type;
            if (i < 10) type = RoomType.STANDARD;
            else if (i < 16) type = RoomType.DELUXE;
            else type = RoomType.SUITE;
            rooms.add(new Room(roomNumber, type, true));
        }
        storage.saveRooms(rooms);
    }

    public List<Room> searchAvailableRooms(RoomType typeFilter) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.isAvailable() && (typeFilter == null || r.getType() == typeFilter)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Room> getAllRooms() {
        return rooms;
    }

    private Room findRoom(int roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) return r;
        }
        return null;
    }

    public Reservation bookRoom(int roomNumber, Guest guest, LocalDate checkIn,
                                 LocalDate checkOut, String paymentRef) {
        Room room = findRoom(roomNumber);
        if (room == null || !room.isAvailable()) {
            return null;
        }
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) nights = 1;
        double total = nights * room.getPricePerNight();

        Reservation res = new Reservation(nextReservationId++, roomNumber, room.getType(),
                guest, checkIn, checkOut, total, ReservationStatus.BOOKED, paymentRef);

        room.setAvailable(false);
        reservations.add(res);
        persist();
        return res;
    }

    public boolean cancelReservation(int reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId() == reservationId && r.getStatus() == ReservationStatus.BOOKED) {
                r.setStatus(ReservationStatus.CANCELLED);
                Room room = findRoom(r.getRoomNumber());
                if (room != null) {
                    room.setAvailable(true);
                }
                persist();
                return true;
            }
        }
        return false;
    }

    public Reservation getReservation(int reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId() == reservationId) return r;
        }
        return null;
    }

    public List<Reservation> getAllReservations() {
        return reservations;
    }

    private void persist() {
        storage.saveRooms(rooms);
        storage.saveReservations(reservations);
    }
}
