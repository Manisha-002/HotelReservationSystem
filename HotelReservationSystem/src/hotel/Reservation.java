package hotel;

import java.time.LocalDate;

public class Reservation {
    private final int reservationId;
    private final int roomNumber;
    private final RoomType roomType;
    private final String guestName;
    private final String guestPhone;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private ReservationStatus status;
    private final String paymentRef;

    public Reservation(int reservationId, int roomNumber, RoomType roomType,
                        Guest guest, LocalDate checkIn, LocalDate checkOut,
                        double totalAmount, ReservationStatus status, String paymentRef) {
        this.reservationId = reservationId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.guestName = guest.getName();
        this.guestPhone = guest.getPhone();
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentRef = paymentRef;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public long getNights() {
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    // reservationId,roomNumber,roomType,guestName,guestPhone,checkIn,checkOut,totalAmount,status,paymentRef
    public String toCsv() {
        return reservationId + "," + roomNumber + "," + roomType + "," + guestName + ","
                + guestPhone + "," + checkIn + "," + checkOut + "," + totalAmount + ","
                + status + "," + paymentRef;
    }

    public static Reservation fromCsv(String line) {
        String[] p = line.split(",", -1);
        int id = Integer.parseInt(p[0].trim());
        int roomNum = Integer.parseInt(p[1].trim());
        RoomType type = RoomType.valueOf(p[2].trim());
        Guest guest = new Guest(p[3].trim(), p[4].trim());
        LocalDate in = LocalDate.parse(p[5].trim());
        LocalDate out = LocalDate.parse(p[6].trim());
        double amount = Double.parseDouble(p[7].trim());
        ReservationStatus status = ReservationStatus.valueOf(p[8].trim());
        String payRef = p[9].trim();
        return new Reservation(id, roomNum, type, guest, in, out, amount, status, payRef);
    }

    @Override
    public String toString() {
        return String.format(
                "Res#%-4d | Room #%-4d (%-8s) | %s -> %s (%d nights) | Guest: %-20s | Rs.%-9.2f | %s | Pay:%s",
                reservationId, roomNumber, roomType, checkIn, checkOut, getNights(),
                guestName, totalAmount, status, paymentRef);
    }
}
