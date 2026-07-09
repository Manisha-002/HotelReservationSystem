package hotel;

public class Room {
    private final int roomNumber;
    private final RoomType type;
    private boolean available;

    public Room(int roomNumber, RoomType type, boolean available) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getPricePerNight() {
        return type.getBasePricePerNight();
    }

    // Format used for saving to rooms.csv -> roomNumber,type,available
    public String toCsv() {
        return roomNumber + "," + type + "," + available;
    }

    public static Room fromCsv(String line) {
        String[] parts = line.split(",");
        int number = Integer.parseInt(parts[0].trim());
        RoomType type = RoomType.valueOf(parts[1].trim());
        boolean isAvailable = Boolean.parseBoolean(parts[2].trim());
        return new Room(number, type, isAvailable);
    }

    @Override
    public String toString() {
        return String.format("Room #%-4d | %-8s | Rs.%-8.2f/night | %s",
                roomNumber, type, getPricePerNight(),
                available ? "AVAILABLE" : "BOOKED");
    }
}
