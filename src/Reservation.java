
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class Reservation implements Serializable, File_IO<Reservation> {

    private static final long serialVersionUID = 1L;
    private int reservationId;
    private Date startDate;
    private Date endDate;
    private double totalPrice;
    private ArrayList<AdditionalService> services;
    private Guest guest;
    private Receptionist receptionist;
    private Room room;
    private ReservationStatus status;
    private double rating;
    private static ArrayList<Reservation> allReservations = new ArrayList<>();
    private static HashMap<Integer, Reservation> reservationMap = new HashMap<>();
    private static final String RESERVATION_DATA_FILE = "reservations.dat";

    public Reservation(int reservationId, Date startDate, Date endDate, Guest guest, Receptionist receptionist, Room room) {
        if (startDate == null || endDate == null || startDate.after(endDate)) {
            throw new IllegalArgumentException("Invalid dates");
        }
        this.reservationId = reservationId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.guest = guest;
        this.receptionist = receptionist;
        this.room = room;
        this.services = new ArrayList<>();
        this.status = ReservationStatus.Active;
        this.rating = 0.0;
        this.totalPrice = calculateBill();
        allReservations.add(this);
        reservationMap.put(reservationId, this);
        saveAllReservations();
    }

    // File_IO Implementation
    @Override
    public void saveData(String filename, ArrayList<Reservation> list) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
            System.out.println("Reservations saved: " + filename);
        }
    }

    @Override
    public ArrayList<Reservation> loadData(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            @SuppressWarnings("unchecked")
            ArrayList<Reservation> loaded = (ArrayList<Reservation>) ois.readObject();
            System.out.println("Reservations loaded: " + filename);
            return loaded;
        } catch (FileNotFoundException e) {
            System.out.println("No reservations file found");
            return new ArrayList<>();
        }
    }

    // Static file methods
    public static void saveAllReservations() {
        try {
            new Reservation(0, new Date(), new Date(), null, null, null).saveData(RESERVATION_DATA_FILE, allReservations);
        } catch (IOException e) {
            System.err.println("Save error: " + e.getMessage());
        }
    }

    public static void loadAllReservations() {
        try {
            Reservation temp = new Reservation(0, new Date(), new Date(), null, null, null);
            allReservations = temp.loadData(RESERVATION_DATA_FILE);
            reservationMap.clear();
            for (Reservation r : allReservations) {
                reservationMap.put(r.getReservationId(), r);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Load error: " + e.getMessage());
        }
    }

    // Calculation methods
    public double calculateBill() {
        try {
            long diff = endDate.getTime() - startDate.getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            if (days == 0) {
                days = 1;
            }
            double roomCost = days * room.getPricePerNight();
            double serviceCost = 0;
            for (AdditionalService service : services) {
                serviceCost += service.getPrice();
            }
            return roomCost + serviceCost;
        } catch (Exception e) {
            System.err.println("Bill calculation error: " + e.getMessage());
            return 0.0;
        }
    }

    // Operation methods
    public void addService(AdditionalService service) {
        try {
            if (service == null) {
                return;
            }
            services.add(service);
            totalPrice = calculateBill();
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Add service error: " + e.getMessage());
        }
    }

    public void cancel() {
        try {
            if (status.equals(ReservationStatus.Checked_out)) {
                System.err.println("Cannot cancel checked-out reservation");
                return;
            }
            status = ReservationStatus.Canceled;
            room.setAvailable(true);
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Cancel error: " + e.getMessage());
        }
    }

    public void checkout() {
        try {
            if (status.equals(ReservationStatus.Canceled)) {
                System.err.println("Cannot checkout cancelled reservation");
                return;
            }
            status = ReservationStatus.Checked_out;
            room.setAvailable(true);
            totalPrice = calculateBill();
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Checkout error: " + e.getMessage());
        }
    }

    // Getters
    public int getReservationId() {
        return reservationId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public ArrayList<AdditionalService> getServices() {
        return new ArrayList<>(services);
    }

    public Guest getGuest() {
        return guest;
    }

    public Receptionist getReceptionist() {
        return receptionist;
    }

    public Room getRoom() {
        return room;
    }

    public String getStatus() {
        return status.name();
    }

    public double getRating() {
        return rating;
    }

    // Setters
    public void setStatus(String statusStr) {
        try {
            this.status = ReservationStatus.valueOf(statusStr.toUpperCase());
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Set status error: " + e.getMessage());
        }
    }

    public void setRating(double rating) {
        this.rating = rating;
        saveAllReservations();
    }

    public void setTotalPrice(double price) {
        this.totalPrice = price;
        saveAllReservations();
    }

    // Static management methods
    public static Reservation getReservationDetails(int reservationId) {
        try {
            Reservation reservation = reservationMap.get(reservationId);
            if (reservation == null) {
                throw new RuntimeException("Reservation not found");
            }
            return reservation;
        } catch (Exception e) {
            System.err.println("Get details error: " + e.getMessage());
            return null;
        }
    }

    public static double getAverageRevenue(Date start, Date end) {
        try {
            double total = getTotalRevenue(start, end);
            int count = 0;
            for (Reservation r : allReservations) {
                if (r.getStatus().equals("CHECKED_OUT")) {
                    count++;
                }
            }
            return count > 0 ? total / count : 0.0;
        } catch (Exception e) {
            System.err.println("Average revenue error: " + e.getMessage());
            return 0.0;
        }
    }

    public static double getTotalRevenue(Date start, Date end) {
        try {
            if (start == null || end == null) {
                throw new IllegalArgumentException("Dates cannot be null");
            }
            double total = 0;
            for (Reservation r : allReservations) {
                if (r.getStatus().equals("CHECKED_OUT")) {
                    total += r.getTotalPrice();
                }
            }
            return total;
        } catch (Exception e) {
            System.err.println("Total revenue error: " + e.getMessage());
            return 0.0;
        }
    }

    public static ArrayList<Reservation> getAllReservations() {
        return new ArrayList<>(allReservations);
    }

    // Static helper methods
    public static void addReservation(Reservation reservation) {
        try {
            if (reservation == null || reservationMap.containsKey(reservation.getReservationId())) {
                throw new IllegalArgumentException("Invalid reservation");
            }
            allReservations.add(reservation);
            reservationMap.put(reservation.getReservationId(), reservation);
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Add reservation error: " + e.getMessage());
            throw e;
        }
    }

    public static void removeReservation(int reservationId) {
        try {
            if (!reservationMap.containsKey(reservationId)) {
                throw new RuntimeException("Reservation not found");
            }
            Reservation reservation = reservationMap.remove(reservationId);
            allReservations.remove(reservation);
            saveAllReservations();
        } catch (Exception e) {
            System.err.println("Remove reservation error: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public String toString() {
        return String.format("Reservation{id=%d, guest=%s, room=%s, status=%s, total=%.2f}",
                reservationId, guest != null ? guest.getName() : "null",
                room != null ? room.getRoomNumber() : "null",
                status, totalPrice);
    }
}
