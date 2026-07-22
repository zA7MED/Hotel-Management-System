
import java.io.*;
import java.util.ArrayList;
import java.util.Date;

public class Guest extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Reservation> reservationHistory;

    // Static lists for guest statistics
    private static ArrayList<Guest> allGuests = new ArrayList<>();
    private static ArrayList<Reservation> guestReservationsList = new ArrayList<>();

    public Guest(int id, String name) {
        super(id, name, "", "", "", "", UserRole.Guest);
        this.reservationHistory = new ArrayList<>();
        allGuests.add(this);
    }

    public Guest(int userId, String name, String email, String phone, String username, String password) {
        super(userId, name, email, phone, username, password, UserRole.Guest);
        this.reservationHistory = new ArrayList<>();
        allGuests.add(this);
        User.addUser(this);
    }

    // Instance methods with try-catch
    public void viewReservationHistory() {
        try {
            System.out.println("===== Reservation History for " + getName() + " =====");
            for (Reservation r : reservationHistory) {
                System.out.println("ID: " + r.getReservationId()
                        + ", Room: " + r.getRoom().getRoomNumber()
                        + ", Status: " + r.getStatus());
            }
        } catch (Exception e) {
            System.err.println("Error viewing reservation history: " + e.getMessage());
        }
    }

    public void rateReservation(Reservation reservation, int rating) {
        try {
            if (reservationHistory.contains(reservation)) {
                reservation.setRating(rating);
                System.out.println("Rated reservation " + reservation.getReservationId() + " with " + rating + " stars");
            }
        } catch (Exception e) {
            System.err.println("Error rating reservation: " + e.getMessage());
        }
    }

    public ArrayList<Reservation> getReservationHistory() {
        try {
            return reservationHistory;
        } catch (Exception e) {
            System.err.println("Error getting reservation history: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void addReservationToHistory(Reservation reservation) {
        try {
            reservationHistory.add(reservation);
        } catch (Exception e) {
            System.err.println("Error adding reservation to history: " + e.getMessage());
        }
    }

    // Static methods for statistics with try-catch
    public static Guest getTopGuest(Date start, Date end) {
        try {
            Guest topGuest = null;
            int maxReservations = 0;

            for (Guest guest : allGuests) {
                int count = getGuestReservations(guest, start, end).size();
                if (count > maxReservations) {
                    maxReservations = count;
                    topGuest = guest;
                }
            }
            return topGuest;
        } catch (Exception e) {
            System.err.println("Error getting top guest: " + e.getMessage());
            return null;
        }
    }

    public static ArrayList<Reservation> getGuestReservations(Guest g, Date start, Date end) {
        try {
            guestReservationsList.clear();
            for (Reservation r : g.reservationHistory) {
                if (!r.getStartDate().before(start)
                        && !r.getEndDate().after(end)) {
                    guestReservationsList.add(r);
                }
            }
            return guestReservationsList;
        } catch (Exception e) {
            System.err.println("Error getting guest reservations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static Guest getTopRevenueGuest(Date start, Date end) {
        try {
            Guest topGuest = null;
            double maxRevenue = 0;

            for (Guest guest : allGuests) {
                double revenue = 0;
                for (Reservation r : getGuestReservations(guest, start, end)) {
                    if (r.getStatus().equals("CHECKED_OUT")) {
                        revenue += r.getTotalPrice();
                    }
                }
                if (revenue > maxRevenue) {
                    maxRevenue = revenue;
                    topGuest = guest;
                }
            }
            return topGuest;
        } catch (Exception e) {
            System.err.println("Error getting top revenue guest: " + e.getMessage());
            return null;
        }
    }

    public static ArrayList<Guest> getAllGuests() {
        try {
            return new ArrayList<>(allGuests);
        } catch (Exception e) {
            System.err.println("Error getting all guests: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void displayInfo() {
        try {
            System.out.println("Guest: " + getName() + " (ID: " + getUserId() + ")");
        } catch (Exception e) {
            System.err.println("Error displaying guest info: " + e.getMessage());
        }
    }

    // Save guest data using User's system
    public static void saveGuestsData() {
        try {
            User.saveAllUsers(); // Guest data is saved through User
            System.out.println("Guest data saved successfully");
        } catch (Exception e) {
            System.err.println("Error saving guest data: " + e.getMessage());
        }
    }
}
