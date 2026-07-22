import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class AdditionalService implements Serializable, File_IO<AdditionalService> {
    private static final long serialVersionUID = 1L;
    private int serviceId;
    private String name;
    private int requestsCount;
    private double price;
    private ArrayList<Reservation> reservations;
    private static ArrayList<AdditionalService> allServices = new ArrayList<>();
    private static ArrayList<AdditionalService> searchResults = new ArrayList<>();
    private static final String SERVICES_DATA_FILE = "services.dat";

    public AdditionalService(int serviceId, String name, double price) {
        this.serviceId = serviceId;
        this.name = name;
        this.price = price;
        this.requestsCount = 0;
        this.reservations = new ArrayList<>();
        allServices.add(this);
        saveAllServices();
    }

    // File_IO Implementation
    @Override
    public void saveData(String filename, ArrayList<AdditionalService> list) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
            System.out.println("Services saved: " + filename);
        }
    }

    @Override
    public ArrayList<AdditionalService> loadData(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            @SuppressWarnings("unchecked")
            ArrayList<AdditionalService> loaded = (ArrayList<AdditionalService>) ois.readObject();
            System.out.println("Services loaded: " + filename);
            return loaded;
        } catch (FileNotFoundException e) {
            System.out.println("No services file found");
            return new ArrayList<>();
        }
    }

    // Static file methods
    public static void saveAllServices() {
        try {
            new AdditionalService(0, "Temp", 0).saveData(SERVICES_DATA_FILE, allServices);
        } catch (IOException e) {
            System.err.println("Save error: " + e.getMessage());
        }
    }

    public static void loadAllServices() {
        try {
            AdditionalService temp = new AdditionalService(0, "Temp", 0);
            allServices = temp.loadData(SERVICES_DATA_FILE);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Load error: " + e.getMessage());
        }
    }

    // Getters and Setters
    public int getId() { return serviceId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getRequestsCount() { return requestsCount; }

    public void setName(String name) {
        this.name = name;
        saveAllServices();
    }

    public void setPrice(double price) {
        this.price = price;
        saveAllServices();
    }

    public void setRequestsCount(int count) { this.requestsCount = count; }
    public boolean matchesSearch(String criteria) {
        return name.toLowerCase().contains(criteria.toLowerCase());
    }
    public void incrementRequestCount() {
        requestsCount++;
        saveAllServices();
    }
    public void addReservation(Reservation reservation) {
        if (reservation != null) reservations.add(reservation);
    }

    // Static management methods
    public static void addService(AdditionalService service) {
        try {
            allServices.add(service);
            saveAllServices();
        } catch (Exception e) {
            System.err.println("Add service error: " + e.getMessage());
        }
    }

    public static void editService(int serviceId, AdditionalService updated) {
        try {
            for (int i = 0; i < allServices.size(); i++) {
                if (allServices.get(i).getId() == serviceId) {
                    allServices.set(i, updated);
                    saveAllServices();
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("Edit service error: " + e.getMessage());
        }
    }

    public static void removeService(int serviceId) {
        try {
            allServices.removeIf(service -> service.getId() == serviceId);
            saveAllServices();
        } catch (Exception e) {
            System.err.println("Remove service error: " + e.getMessage());
        }
    }

    public static ArrayList<AdditionalService> listServices() {
        return new ArrayList<>(allServices);
    }

    public static ArrayList<AdditionalService> searchServices(String field, String value) {
        try {
            searchResults.clear();
            for (AdditionalService service : allServices) {
                if (service.matchesSearch(value)) searchResults.add(service);
            }
            return searchResults;
        } catch (Exception e) {
            System.err.println("Search error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static int getServiceRequestCount(AdditionalService service, Date start, Date end) {
        try {
            int count = 0;
            for (Reservation r : Reservation.getAllReservations()) {
                if (r.getServices().contains(service) &&
                        !r.getStartDate().before(start) &&
                        !r.getEndDate().after(end)) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            System.err.println("Request count error: " + e.getMessage());
            return 0;
        }
    }

    public static AdditionalService getMostRequestedService(Date start, Date end) {
        try {
            AdditionalService mostRequested = null;
            int maxCount = 0;
            for (AdditionalService service : allServices) {
                int count = getServiceRequestCount(service, start, end);
                if (count > maxCount) {
                    maxCount = count;
                    mostRequested = service;
                }
            }
            return mostRequested;
        } catch (Exception e) {
            System.err.println("Most requested error: " + e.getMessage());
            return null;
        }
    }

    public static AdditionalService getMostRevenueService(Date start, Date end) {
        try {
            AdditionalService topService = null;
            double maxRevenue = 0;
            HashMap<AdditionalService, Double> serviceRevenue = new HashMap<>();

            for (Reservation r : Reservation.getAllReservations()) {
                if (!r.getStartDate().before(start) &&
                        !r.getEndDate().after(end) &&
                        r.getStatus().equals("CHECKED_OUT")) {
                    for (AdditionalService service : r.getServices()) {
                        double revenue = serviceRevenue.getOrDefault(service, 0.0) + service.getPrice();
                        serviceRevenue.put(service, revenue);
                        if (revenue > maxRevenue) {
                            maxRevenue = revenue;
                            topService = service;
                        }
                    }
                }
            }
            return topService;
        } catch (Exception e) {
            System.err.println("Most revenue error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("Service{id=%d, name='%s', price=%.2f, requests=%d}", serviceId, name, price, requestsCount);
    }
}