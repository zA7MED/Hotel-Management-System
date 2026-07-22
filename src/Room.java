
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class Room implements Serializable, File_IO<Room> {

    private static final long serialVersionUID = 1L;
    private String roomNumber;
    private double price;
    private Room_Category category;
    private boolean isAvailable;
    private static ArrayList<Room> allRooms = new ArrayList<>();
    private static HashMap<String, Room> roomMap = new HashMap<>();
    private static ArrayList<Room> searchResults = new ArrayList<>();
    private static final String ROOM_DATA_FILE = "rooms.dat";

    public Room(String roomNumber, double price, Room_Category category) {
        this.roomNumber = roomNumber;
        this.price = price;
        this.category = category;
        this.isAvailable = true;
        allRooms.add(this);
        roomMap.put(roomNumber, this);
        saveAllRooms();
    }

    // File_IO Implementation
    @Override
    public void saveData(String filename, ArrayList<Room> list) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
            System.out.println("Rooms saved: " + filename);
        }
    }

    @Override
    public ArrayList<Room> loadData(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            @SuppressWarnings("unchecked")
            ArrayList<Room> loaded = (ArrayList<Room>) ois.readObject();
            System.out.println("Rooms loaded: " + filename);
            return loaded;
        } catch (FileNotFoundException e) {
            System.out.println("No rooms file found");
            return new ArrayList<>();
        }
    }

    // Static file methods
    public static void saveAllRooms() {
        try {
            new Room("TEMP", 0, null).saveData(ROOM_DATA_FILE, allRooms);
        } catch (IOException e) {
            System.err.println("Save error: " + e.getMessage());
        }
    }

    public static void loadAllRooms() {
        try {
            Room temp = new Room("TEMP", 0, null);
            allRooms = temp.loadData(ROOM_DATA_FILE);
            roomMap.clear();
            for (Room room : allRooms) {
                roomMap.put(room.getRoomNumber(), room);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Load error: " + e.getMessage());
        }
    }

    // Getters and Setters
    public boolean isAvailable() {
        return isAvailable;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public Room_Category getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return price;
    }

    public void setAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
        saveAllRooms();
    }

    public void setCategory(Room_Category category) {
        this.category = category;
        saveAllRooms();
    }

    public void setPricePerNight(double price) {
        this.price = price;
        saveAllRooms();
    }

    // Static management methods
    public static void addRoom(Room room) {
        try {
            if (room == null || room.getRoomNumber() == null || room.getPricePerNight() <= 0) {
                throw new IllegalArgumentException("Invalid room data");
            }
            if (roomMap.containsKey(room.getRoomNumber())) {
                throw new IllegalArgumentException("Room already exists: " + room.getRoomNumber());
            }
            allRooms.add(room);
            roomMap.put(room.getRoomNumber(), room);
            saveAllRooms();
        } catch (Exception e) {
            System.err.println("Add room error: " + e.getMessage());
            throw e;
        }
    }

    public static void editRoom(String roomId, Room updatedRoom) {
        try {
            if (updatedRoom == null || !roomMap.containsKey(roomId)) {
                throw new RuntimeException("Invalid room update");
            }
            Room oldRoom = roomMap.get(roomId);
            int index = allRooms.indexOf(oldRoom);
            if (index != -1) {
                allRooms.set(index, updatedRoom);
            }
            roomMap.put(roomId, updatedRoom);
            saveAllRooms();
        } catch (Exception e) {
            System.err.println("Edit room error: " + e.getMessage());
            throw e;
        }
    }

    public static void removeRoom(String roomId) {
        try {
            if (!roomMap.containsKey(roomId)) {
                throw new RuntimeException("Room not found");
            }
            Room room = roomMap.remove(roomId);
            allRooms.remove(room);
            saveAllRooms();
        } catch (Exception e) {
            System.err.println("Remove room error: " + e.getMessage());
            throw e;
        }
    }

    public static ArrayList<Room> listRooms() {
        return new ArrayList<>(allRooms);
    }

    public static ArrayList<Room> searchRooms(String field, String value) {
        try {
            searchResults.clear();
            for (Room room : allRooms) {
                boolean match = false;
                switch (field.toLowerCase()) {
                    case "roomnumber":
                        match = room.getRoomNumber().toLowerCase().contains(value.toLowerCase());
                        break;
                    case "category":
                        if (room.getCategory() != null) {
                            match = room.getCategory().getName().toLowerCase().contains(value.toLowerCase());

                        }
                        break;
                    case "price":
                        try {
                            match = room.getPricePerNight() <= Double.parseDouble(value);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid price");
                        }
                        break;
                    case "available":
                        match = room.isAvailable() == Boolean.parseBoolean(value);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid search field");
                }
                if (match) {
                    searchResults.add(room);
                }
            }
            return searchResults;
        } catch (Exception e) {
            System.err.println("Search error: " + e.getMessage());
            throw e;
        }
    }

    public static Room getMostReservedRoom(Date start, Date end) {
        try {
            if (start == null || end == null || start.after(end)) {
                throw new IllegalArgumentException("Invalid dates");
            }
            Room mostReserved = null;
            int maxCount = 0;
            for (Room room : allRooms) {
                int count = getRoomReservationCount(room, start, end);
                if (count > maxCount) {
                    maxCount = count;
                    mostReserved = room;
                }
            }
            return mostReserved;
        } catch (Exception e) {
            System.err.println("Most reserved error: " + e.getMessage());
            return null;
        }
    }

    public static int getRoomReservationCount(Room room, Date start, Date end) {
        try {
            if (room == null || start == null || end == null || start.after(end)) {
                throw new IllegalArgumentException("Invalid parameters");
            }
            int count = 0;
            for (Reservation r : Reservation.getAllReservations()) {
                if (r.getRoom().equals(room)
                        && !r.getStartDate().before(start)
                        && !r.getEndDate().after(end)
                        && !r.getStatus().equals("CANCELLED")) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            System.err.println("Reservation count error: " + e.getMessage());
            return 0;
        }
    }

    public static Room getMostRevenueRoom(Date start, Date end) {
        try {
            if (start == null || end == null || start.after(end)) {
                throw new IllegalArgumentException("Invalid dates");
            }
            Room topRoom = null;
            double maxRevenue = 0;
            HashMap<Room, Double> roomRevenue = new HashMap<>();
            for (Reservation r : Reservation.getAllReservations()) {
                if (!r.getStartDate().before(start)
                        && !r.getEndDate().after(end)
                        && r.getStatus().equals("CHECKED_OUT")) {
                    Room room = r.getRoom();
                    double revenue = roomRevenue.getOrDefault(room, 0.0) + r.getTotalPrice();
                    roomRevenue.put(room, revenue);
                    if (revenue > maxRevenue) {
                        maxRevenue = revenue;
                        topRoom = room;
                    }
                }
            }
            return topRoom;
        } catch (Exception e) {
            System.err.println("Most revenue error: " + e.getMessage());
            return null;
        }
    }

    public static ArrayList<Room> getAllRooms() {
        return new ArrayList<>(allRooms);
    }

    @Override
    public String toString() {
        return String.format("Room{number='%s', price=%.2f, category=%s, available=%s}", roomNumber, price, category != null ? category.getName() : "null", isAvailable);
    }
}
