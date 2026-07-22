
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

public class Receptionist extends User implements Serializable {

    public Receptionist(int userId, String name, String email, String phone, String username, String password) {
        super(userId, name, email, phone, username, password, UserRole.Receptionist);
        try {
            User.saveAllUsers();
        } catch (Exception e) {
            System.err.println("Save error: " + e.getMessage());
        }
    }

    @Override
    public void displayInfo() {
        System.out.println("Receptionist: " + getName() + " (ID: " + getUserId() + ")");
    }

    public static ArrayList<Reservation> getReceptionistReservations(Receptionist r, Date start, Date end) {
        try {
            ArrayList<Reservation> result = new ArrayList<>();
            for (Reservation res : Reservation.getAllReservations()) {
                if (res.getReceptionist().equals(r)
                        && !res.getStartDate().before(start)
                        && !res.getEndDate().after(end)) {
                    result.add(res);
                }
            }
            return result;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static Receptionist getTopReceptionist(Date start, Date end) {
        try {
            Receptionist top = null;
            int max = 0;
            for (Receptionist r : getAllReceptionists()) {
                int count = getReceptionistReservations(r, start, end).size();
                if (count > max) {
                    max = count;
                    top = r;
                }
            }
            return top;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    public static Receptionist getTopRevenueReceptionist(Date start, Date end) {
        try {
            Receptionist top = null;
            double max = 0;
            for (Receptionist r : getAllReceptionists()) {
                double revenue = 0;
                for (Reservation res : getReceptionistReservations(r, start, end)) {
                    if (res.getStatus().equals("CHECKED_OUT")) {
                        revenue += res.getTotalPrice();
                    }
                }
                if (revenue > max) {
                    max = revenue;
                    top = r;
                }
            }
            return top;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    public static ArrayList<Receptionist> getAllReceptionists() {
        ArrayList<Receptionist> list = new ArrayList<>();
        for (User user : User.listUsers()) {
            if (user instanceof Receptionist) {
                list.add((Receptionist) user);
            }
        }
        return list;
    }

    // Receptionist methods
    public Reservation createReservation(Guest guest, Room room, Date startDate, Date endDate) {
        try {
            if (guest == null || room == null || startDate == null || endDate == null || startDate.after(endDate)) {
                throw new IllegalArgumentException("Invalid parameters");
            }
            if (!room.isAvailable()) {
                throw new IllegalStateException("Room not available");
            }

            int reservationId = 1000 + (int) (Math.random() * 9000);
            return new Reservation(reservationId, startDate, endDate, guest, this, room);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    public boolean cancelReservation(Reservation reservation) {
        try {
            if (reservation == null) {
                return false;
            }
            if (reservation.getStatus().equals("CANCELLED")) {
                return false;
            }
            if (reservation.getStatus().equals("CHECKED_OUT")) {
                return false;
            }

            reservation.cancel();
            return true;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean addServiceToReservation(AdditionalService service, Reservation reservation) {
        try {
            if (service == null || reservation == null) {
                return false;
            }
            if (!reservation.getStatus().equals("ACTIVE")) {
                return false;
            }

            reservation.addService(service);
            return true;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean checkout(Reservation reservation) {
        try {
            if (reservation == null) {
                return false;
            }
            if (reservation.getStatus().equals("CANCELLED")) {
                return false;
            }
            if (reservation.getStatus().equals("CHECKED_OUT")) {
                return false;
            }

            reservation.checkout();
            return true;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Room> searchAvailableRooms(Room_Category category, Date startDate, Date endDate, String preferences) {
        try {
            ArrayList<Room> available = new ArrayList<>();
            for (Room room : Room.getAllRooms()) {
                if (category != null && !room.getCategory().equals(category)) {
                    continue;
                }
                if (!room.isAvailable()) {
                    continue;
                }

                boolean availableForDates = true;
                for (Reservation r : Reservation.getAllReservations()) {
                    if (r.getRoom().equals(room) && r.getStatus().equals("ACTIVE")
                            && r.getStartDate().before(endDate) && startDate.before(r.getEndDate())) {
                        availableForDates = false;
                        break;
                    }
                }
                if (availableForDates) {
                    available.add(room);
                }
            }
            return available;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    private Thread receptionistThread;

    public void startReceptionistThread() {
        receptionistThread = new Thread(() -> {
            System.out.println("Receptionist " + getName() + " thread started");
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(3000);
                    System.out.println("Receptionist " + getName() + " is available");
                }
            } catch (InterruptedException e) {
                System.out.println("Receptionist " + getName() + " thread stopped");
            }
        });
        receptionistThread.setDaemon(true);
        receptionistThread.start();
    }

    public void stopReceptionistThread() {
        if (receptionistThread != null) {
            receptionistThread.interrupt();
        }
    }

    @Override
    public String toString() {
        return String.format("Receptionist{id=%d, name='%s'}", getUserId(), getName());
    }
}
