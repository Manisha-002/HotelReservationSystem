package hotel;

public enum RoomType {
    STANDARD(2000.0),
    DELUXE(3500.0),
    SUITE(6000.0);

    private final double basePricePerNight;

    RoomType(double basePricePerNight) {
        this.basePricePerNight = basePricePerNight;
    }

    public double getBasePricePerNight() {
        return basePricePerNight;
    }
}
