
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class Admin {

    private ArrayList<Room> rooms;
    private ArrayList<Reservation> reservations;
    private ArrayList<AdditionalService> services;
    private ArrayList<User> users;

    private HashMap<String, Room> roomMap;
    private HashMap<Integer, Reservation> reservationMap;
    private HashMap<Integer, User> userMap;

    private int id;
    private String name;

    public Admin(int id, String name) {
        this.id = id;
        this.name = name;

        rooms = new ArrayList<>();
        reservations = new ArrayList<>();
        services = new ArrayList<>();
        users = new ArrayList<>();

        roomMap = new HashMap<>();
        reservationMap = new HashMap<>();
        userMap = new HashMap<>();
    }

    public void addRoom(Room room) {
        Room.addRoom(room);
        rooms.add(room);
        roomMap.put(room.getRoomNumber(), room);
    }

    public void editRoom(String roomId, Room updatedRoom) {
        Room.editRoom(roomId, updatedRoom);
        roomMap.put(roomId, updatedRoom);
    }

    public void removeRoom(String roomId) {
        Room.removeRoom(roomId);
        Room room = roomMap.remove(roomId);
        if (room != null) {
            rooms.remove(room);
        }
    }

    public ArrayList<Room> listRooms() {
        return Room.listRooms();
    }

    public ArrayList<Room> searchRooms(String field, String value) {
        return Room.searchRooms(field, value);
    }

    public void addService(AdditionalService service) {
        AdditionalService.addService(service);
        services.add(service);
    }

    public void editService(int serviceId, AdditionalService updated) {
        AdditionalService.editService(serviceId, updated);
    }

    public void removeService(int serviceId) {
        AdditionalService.removeService(serviceId);
        services.removeIf(s -> s.getId() == serviceId);
    }

    public ArrayList<AdditionalService> listServices() {
        return AdditionalService.listServices();
    }

    public ArrayList<AdditionalService> searchServices(String field, String value) {
        return AdditionalService.searchServices(field, value);
    }

    public void addUser(User user) {
        User.addUser(user);
        users.add(user);
        userMap.put(user.getUserId(), user);
    }

    public void editUser(String userId, User updated) {
        User.editUser(userId, updated);
    }

    public void removeUser(String userId) {
        User.removeUser(userId);
        try {
            int id = Integer.parseInt(userId);
            User user = userMap.remove(id);
            if (user != null) {
                users.remove(user);
            }
        } catch (NumberFormatException e) {
        }
    }

    public ArrayList<User> listUsers() {
        return User.listUsers();
    }

    public ArrayList<User> searchUsers(String field, String value) {
        return User.searchUsers(field, value);
    }

    public int getServiceRequestCount(AdditionalService service, Date start, Date end) {
        int count = 0;
        try {
            for (Reservation r : Reservation.getAllReservations()) {
                if (r.getServices().contains(service)
                        && !r.getStartDate().before(start)
                        && !r.getEndDate().after(end)) {
                    count++;
                }
            }
        } catch (Exception e) {
            System.err.println("Error counting service requests: " + e.getMessage());
        }
        return count;
    }

    public ArrayList<Reservation> getReceptionistReservations(Receptionist r, Date start, Date end) {
        ArrayList<Reservation> result = new ArrayList<>();
        try {
            for (Reservation res : Reservation.getAllReservations()) {
                if (res.getReceptionist().equals(r)
                        && !res.getStartDate().before(start)
                        && !res.getEndDate().after(end)) {
                    result.add(res);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting receptionist reservations: " + e.getMessage());
        }
        return result;
    }

    public Receptionist getTopReceptionist(Date start, Date end) {
        try {
            Receptionist topReceptionist = null;
            int maxCount = 0;

            for (Receptionist recep : getReceptionists()) {
                int count = getReceptionistReservations(recep, start, end).size();
                if (count > maxCount) {
                    maxCount = count;
                    topReceptionist = recep;
                }
            }
            return topReceptionist;
        } catch (Exception e) {
            System.err.println("Error finding top receptionist: " + e.getMessage());
            return null;
        }
    }

    public Room getMostReservedRoom(Date start, Date end) {
        return Room.getMostReservedRoom(start, end);
    }

    public Room getMostRevenueRoom(Date start, Date end) {
        return Room.getMostRevenueRoom(start, end);
    }

    public double getTotalRevenue(Date start, Date end) {
        return Reservation.getTotalRevenue(start, end);
    }

    public Reservation getReservationDetails(int reservationId) {
        return Reservation.getReservationDetails(reservationId);
    }

    public AdditionalService getMostRequestedService(Date start, Date end) {
        return AdditionalService.getMostRequestedService(start, end);
    }

    public AdditionalService getMostRevenueService(Date start, Date end) {
        return AdditionalService.getMostRevenueService(start, end);
    }

    public Guest getTopGuest(Date start, Date end) {
        return Guest.getTopGuest(start, end);
    }

    public Guest getTopRevenueGuest(Date start, Date end) {
        return Guest.getTopRevenueGuest(start, end);
    }

    public Receptionist getTopRevenueReceptionist(Date start, Date end) {
        return Receptionist.getTopRevenueReceptionist(start, end);
    }

    public ArrayList<Guest> getGuests() {
        ArrayList<Guest> guests = new ArrayList<>();
        for (User user : User.listUsers()) {
            if (user instanceof Guest) {
                guests.add((Guest) user);
            }
        }
        return guests;
    }

    public ArrayList<Reservation> getGuestReservations(Guest g, Date start, Date end) {
        return Guest.getGuestReservations(g, start, end);
    }

    public ArrayList<Receptionist> getReceptionists() {
        ArrayList<Receptionist> receptionists = new ArrayList<>();
        for (User user : User.listUsers()) {
            if (user instanceof Receptionist) {
                receptionists.add((Receptionist) user);
            }
        }
        return receptionists;
    }

    public Room_Category getRoomCategory(Room room) {
        return room.getCategory();
    }

    public int getRoomReservationCount(Room room, Date start, Date end) {
        return Room.getRoomReservationCount(room, start, end);
    }

    public double getAverageRevenue(Date start, Date end) {
        try {
            double total = getTotalRevenue(start, end);
            int count = 0;

            for (Reservation r : Reservation.getAllReservations()) {
                if (!r.getStartDate().before(start)
                        && !r.getEndDate().after(end)
                        && "CHECKED_OUT".equals(r.getStatus())) {
                    count++;
                }
            }

            return count > 0 ? total / count : 0.0;
        } catch (Exception e) {
            System.err.println("Error calculating average revenue: " + e.getMessage());
            return 0.0;
        }
    }

    // System state methods
    public void saveSystemState() {
        try {
            Room.saveAllRooms();
            Reservation.saveAllReservations();
            AdditionalService.saveAllServices();
            User.saveAllUsers();
            System.out.println("System state saved successfully");
        } catch (Exception e) {
            System.err.println("Error saving system state: " + e.getMessage());
        }
    }

    public void loadSystemState() {
        try {
            Room.loadAllRooms();
            Reservation.loadAllReservations();
            AdditionalService.loadAllServices();
            User.loadAllUsers();
            System.out.println("System state loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading system state: " + e.getMessage());
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    private Thread adminThread;

    public void startAdminThread() {
        adminThread = new Thread(() -> {
            System.out.println("Admin thread started");
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(6000);
                    System.out.println("Admin: Checking system status...");
                }
            } catch (InterruptedException e) {
                System.out.println("Admin thread stopped");
            }
        });
        adminThread.start();
    }
}
