package hotel;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {
    private final String roomsFile;
    private final String reservationsFile;

    public FileStorage(String dataDir) {
        this.roomsFile = dataDir + File.separator + "rooms.csv";
        this.reservationsFile = dataDir + File.separator + "reservations.csv";
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.out.println("Could not create data directory: " + e.getMessage());
        }
    }

    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(roomsFile);
        if (!file.exists()) {
            return rooms;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                rooms.add(Room.fromCsv(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading rooms: " + e.getMessage());
        }
        return rooms;
    }

    public void saveRooms(List<Room> rooms) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(roomsFile))) {
            for (Room r : rooms) {
                bw.write(r.toCsv());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    public List<Reservation> loadReservations() {
        List<Reservation> list = new ArrayList<>();
        File file = new File(reservationsFile);
        if (!file.exists()) {
            return list;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                list.add(Reservation.fromCsv(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
        return list;
    }

    public void saveReservations(List<Reservation> reservations) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(reservationsFile))) {
            for (Reservation r : reservations) {
                bw.write(r.toCsv());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }
}
