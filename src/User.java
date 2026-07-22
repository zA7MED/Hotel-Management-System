
import java.io.*;
import java.util.ArrayList;

public abstract class User implements Serializable, File_IO<User> {

    private static final long serialVersionUID = 1L;

    protected int userId;
    protected String name;
    protected String email;
    protected String phone;
    protected String username;
    protected String password;
    protected UserRole role;

    protected static ArrayList<User> allUsers = new ArrayList<>();
    protected static ArrayList<User> searchResults = new ArrayList<>();
    private static final String USER_DATA_FILE = "users.dat";

    public User(int userId, String name, String email, String phone,
                String username, String password, UserRole role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public abstract void displayInfo();

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setEmail(String email) {
        this.email = email;
        saveAllUsers();
    }

    public void setPhone(String phone) {
        this.phone = phone;
        saveAllUsers();
    }

    public void setUsername(String username) {
        this.username = username;
        saveAllUsers();
    }

    public void setPassword(String password) {
        this.password = password;
        saveAllUsers();
    }

    // File_IO Implementation
    @Override
    public void saveData(String filename, ArrayList<User> list) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
            System.out.println("Users saved: " + filename);
        }
    }

    @Override
    public ArrayList<User> loadData(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            @SuppressWarnings("unchecked")
            ArrayList<User> loaded = (ArrayList<User>) ois.readObject();
            System.out.println("Users loaded: " + filename);
            return loaded;
        } catch (FileNotFoundException e) {
            System.out.println("No users file found");
            return new ArrayList<>();
        }
    }

    // Static file methods
    public static void saveAllUsers() {
        try {
            FileHandlerUser handler = new FileHandlerUser();
            handler.saveData(USER_DATA_FILE, allUsers);
        } catch (Exception e) {
            System.err.println("Save users error: " + e.getMessage());
        }
    }

    public static void loadAllUsers() {
        try {
            FileHandlerUser handler = new FileHandlerUser();
            allUsers = handler.loadData(USER_DATA_FILE);
        } catch (Exception e) {
            System.err.println("Load users error: " + e.getMessage());
        }
    }

    // Static user management
    public static void addUser(User user) {
        try {
            if (user == null) {
                throw new IllegalArgumentException("User cannot be null");
            }

            for (User existing : allUsers) {
                if (existing.getUserId() == user.getUserId()) {
                    throw new IllegalArgumentException("User ID already exists: " + user.getUserId());
                }
            }

            allUsers.add(user);
            saveAllUsers();
        } catch (Exception e) {
            System.err.println("Add user error: " + e.getMessage());
            throw e;
        }
    }

    public static void editUser(String userId, User updated) {
        try {
            if (updated == null) {
                throw new IllegalArgumentException("Updated user cannot be null");
            }

            int id = Integer.parseInt(userId);
            boolean found = false;
            for (int i = 0; i < allUsers.size(); i++) {
                if (allUsers.get(i).getUserId() == id) {
                    allUsers.set(i, updated);
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new RuntimeException("User not found: " + userId);
            }
            saveAllUsers();
        } catch (Exception e) {
            System.err.println("Edit user error: " + e.getMessage());
            throw e;
        }
    }

    public static void removeUser(String userId) {
        try {
            int id = Integer.parseInt(userId);
            boolean removed = allUsers.removeIf(user -> user.getUserId() == id);
            if (!removed) {
                throw new RuntimeException("User not found: " + userId);
            }
            saveAllUsers();
        } catch (Exception e) {
            System.err.println("Remove user error: " + e.getMessage());
            throw e;
        }
    }

    public static ArrayList<User> listUsers() {
        return new ArrayList<>(allUsers);
    }

    public static ArrayList<User> searchUsers(String field, String value) {
        try {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("Search value cannot be empty");
            }

            searchResults.clear();
            for (User user : allUsers) {
                boolean match = false;
                switch (field.toLowerCase()) {
                    case "name":
                        match = user.getName().toLowerCase().contains(value.toLowerCase());
                        break;
                    case "email":
                        match = user.getEmail().toLowerCase().contains(value.toLowerCase());
                        break;
                    case "username":
                        match = user.getUsername().toLowerCase().contains(value.toLowerCase());
                        break;
                    case "role":
                        match = user.getRole().name().equalsIgnoreCase(value);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid search field: " + field);
                }
                if (match) {
                    searchResults.add(user);
                }
            }
            return searchResults;
        } catch (Exception e) {
            System.err.println("Search users error: " + e.getMessage());
            throw e;
        }
    }

    // Helper class for file operations
    private static class FileHandlerUser extends User {

        public FileHandlerUser() {
            super(0, "FileHandler", "handler@system.com", "0000000000", "filehandler", "password", UserRole.Guest);
        }

        @Override
        public void displayInfo() {
        }
    }

    @Override
    public String toString() {
        return String.format("User{id=%d, name='%s', role=%s}", userId, name, role);
    }
}
