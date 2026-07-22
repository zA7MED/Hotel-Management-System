import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HotelManagementSystem extends Application {

    // --- FILES ---
    private static final String DATA_FILE = "bookings.csv";
    private static final String ROOM_FILE = "rooms.csv";
    private static final String SERVICE_FILE = "services.csv";
    private static final String USER_FILE = "users.csv";

    // --- DATA STATE ---
    private ObservableList<Room> roomData = FXCollections.observableArrayList();
    private ObservableList<Booking> bookingData = FXCollections.observableArrayList();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private ObservableList<Service> serviceData = FXCollections.observableArrayList();

    // --- GUI STATE ---
    private BorderPane rootLayout;
    private Stage primaryStage;
    private User currentUser;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        loadUsersFromFile(); // Modified to load from file
        loadRoomsFromFile();
        loadServicesFromFile();
        try { loadDataFromFile(new File(DATA_FILE)); } catch (Exception e) { System.out.println("Starting fresh bookings."); }

        showLogin();
    }

    @Override
    public void stop() {
        saveDataToFile();
        saveRoomsToFile();
        saveServicesToFile();
        saveUsersToFile(); // Added save
    }

    // ==================== 0. INITIALIZATION ====================
    private void initializeDefaultRooms() {
        roomData.clear();
        for (int i = 1; i <= 6; i++) roomData.add(new Room(String.valueOf(i), "Standard", 100.0, "Available"));
        for (int i = 7; i <= 8; i++) roomData.add(new Room(String.valueOf(i), "Deluxe", 200.0, "Available"));
        for (int i = 9; i <= 10; i++) roomData.add(new Room(String.valueOf(i), "Suite", 500.0, "Available"));
    }

    private void initializeDefaultServices() {
        serviceData.clear();
        serviceData.add(new Service("Breakfast", 20.0, true));
        serviceData.add(new Service("Spa", 50.0, false));
        serviceData.add(new Service("Parking", 15.0, true));
    }

    private void initializeDefaultUsers() {
        userList.clear();
        userList.add(new User(1, "System Admin", "admin@grandluxe.com", "+1-555-0199", "admin", "admin123", "ADMIN"));
        userList.add(new User(2, "Sarah Receptionist", "sarah@grandluxe.com", "+1-555-0200", "reception", "user123", "RECEPTIONIST"));
        userList.add(new User(3, "John Guest", "john.doe@gmail.com", "+1-555-0300", "guest", "guest123", "GUEST"));
    }

    // ==================== 1. LOGIN SCREEN ====================
    private void showLogin() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #E9E9E2;");

        VBox card = new VBox(15);
        card.setMaxSize(350, 420);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label title = new Label("Grand Luxe Portal");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #556B55;");

        Label roleLbl = new Label("Select Role:");
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Admin", "Receptionist", "Guest");
        roleBox.setPromptText("Choose Role");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        TextField userF = new TextField(); userF.setPromptText("Username");
        PasswordField passF = new PasswordField(); passF.setPromptText("Password");

        Button loginBtn = new Button("Secure Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #556B55; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");

        Label error = new Label(); error.setTextFill(Color.RED); error.setWrapText(true);

        Runnable attemptLogin = () -> {
            String u = userF.getText().trim();
            String p = passF.getText().trim();
            String selectedRole = roleBox.getValue();

            if (selectedRole == null) { error.setText("Select a role."); return; }

            User foundUser = userList.stream()
                    .filter(usr -> usr.getUsername().equals(u) && usr.getPassword().equals(p) && usr.getRole().equalsIgnoreCase(selectedRole))
                    .findFirst().orElse(null);

            if (foundUser != null) {
                currentUser = foundUser;
                showDashboard();
            } else {
                error.setText("Invalid Credentials");
            }
        };

        loginBtn.setOnAction(e -> attemptLogin.run());
        passF.setOnAction(e -> attemptLogin.run());

        card.getChildren().addAll(title, roleLbl, roleBox, new Label("Username:"), userF, new Label("Password:"), passF, loginBtn, error);
        root.getChildren().add(card);

        primaryStage.setScene(new Scene(root, 1200, 800));
        primaryStage.setTitle("Hotel Management System");
        primaryStage.show();
    }

    // ==================== 2. DASHBOARD ====================
    private void showDashboard() {
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: #F4F4F4;");

        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 0);");

        Label brand = new Label("GRAND LUXE");
        brand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #556B55;");
        Label userDisplay = new Label("User: " + currentUser.getName() + " (ID: " + currentUser.getId() + ")");
        userDisplay.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        sidebar.getChildren().addAll(brand, userDisplay, new Separator());

        sidebar.getChildren().add(createNavBtn("📊 Dashboard", e -> loadStatsView()));

        if (currentUser.getRole().equalsIgnoreCase("GUEST")) {
            sidebar.getChildren().add(createNavBtn("🏨 Book a Room", e -> loadBookingView()));
            sidebar.getChildren().add(createNavBtn("⭐ My History", e -> loadGuestHistoryView()));
        }
        else {
            sidebar.getChildren().add(createNavBtn("📅 Manage Bookings", e -> loadBookingView()));
            sidebar.getChildren().add(createNavBtn("🛏 Room Management", e -> loadRoomView()));
            sidebar.getChildren().add(createNavBtn("💰 Checkout & Billing", e -> loadBillingView()));

            if (currentUser.getRole().equalsIgnoreCase("ADMIN")) {
                sidebar.getChildren().add(new Separator());
                sidebar.getChildren().add(createNavBtn("🛠 Manage Services", e -> loadServicesView()));
                sidebar.getChildren().add(createNavBtn("📈 Reports & Analytics", e -> loadReportsView()));
                sidebar.getChildren().add(createNavBtn("👥 User Management", e -> loadSettingsView()));
            }
        }

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logoutBtn = createNavBtn("🚪 Logout", e -> {
            stop(); // Saves everything
            showLogin();
        });
        logoutBtn.setStyle("-fx-text-fill: red; -fx-background-color: transparent; -fx-cursor: hand;");
        sidebar.getChildren().addAll(spacer, logoutBtn);

        rootLayout.setLeft(sidebar);

        if (currentUser.getRole().equalsIgnoreCase("GUEST")) loadGuestHistoryView();
        else loadStatsView();

        primaryStage.getScene().setRoot(rootLayout);
    }

    // ==================== 3. VIEWS ====================

    // --- A. DASHBOARD VIEW ---
    private void loadStatsView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));
        Label title = new Label("Real-Time Overview"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        if (currentUser.getRole().equalsIgnoreCase("GUEST")) {
            content.getChildren().addAll(title, new Label("Welcome back, " + currentUser.getName()));
        } else {
            HBox row1 = new HBox(20);
            HBox row2 = new HBox(20);

            long active = bookingData.stream().filter(b -> b.getStatus().equals("Active")).count();
            double revenue = bookingData.stream().mapToDouble(Booking::getTotalCost).sum();

            String popRoomTxt = "N/A";
            String revRoomTxt = "N/A";
            String topServiceTxt = "N/A";
            long totalRequests = 0;

            if (!bookingData.isEmpty()) {
                Map<String, Long> roomCounts = bookingData.stream().collect(Collectors.groupingBy(Booking::getRoomNumber, Collectors.counting()));
                if (!roomCounts.isEmpty()) {
                    String topRoom = Collections.max(roomCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
                    String cat1 = getRoomCategory(topRoom);
                    popRoomTxt = "Room " + topRoom + "\n(" + cat1 + ")";
                }

                Map<String, Double> roomRev = bookingData.stream().collect(Collectors.groupingBy(Booking::getRoomNumber, Collectors.summingDouble(Booking::getTotalCost)));
                if (!roomRev.isEmpty()) {
                    String maxRevRoom = Collections.max(roomRev.entrySet(), Map.Entry.comparingByValue()).getKey();
                    String cat2 = getRoomCategory(maxRevRoom);
                    revRoomTxt = "Room " + maxRevRoom + "\n(" + cat2 + ") $" + roomRev.get(maxRevRoom);
                }

                List<String> allServices = bookingData.stream()
                        .flatMap(b -> Arrays.stream(b.getServices().split(",")))
                        .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
                totalRequests = allServices.size();
                if (!allServices.isEmpty()) {
                    Map<String, Long> serviceCounts = allServices.stream().collect(Collectors.groupingBy(s -> s, Collectors.counting()));
                    topServiceTxt = Collections.max(serviceCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
                }
            }

            row1.getChildren().add(createCard("Active Guests", String.valueOf(active)));
            row1.getChildren().add(createCard("Total Revenue", String.format("$%.2f", revenue)));
            row1.getChildren().add(createCard("Most Reserved", popRoomTxt));
            row2.getChildren().add(createCard("Highest Rev Room", revRoomTxt));
            row2.getChildren().add(createCard("Total Requests", String.valueOf(totalRequests)));
            row2.getChildren().add(createCard("Top Service", topServiceTxt));

            content.getChildren().addAll(title, row1, row2);
        }
        rootLayout.setCenter(content);
    }

    private String getRoomCategory(String rNum) {
        return roomData.stream().filter(r -> r.getRoomNumber().equals(rNum)).findFirst().map(Room::getType).orElse("Unknown");
    }

    // --- B. BOOKING VIEW (With Category Filter) ---
    private void loadBookingView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));
        Label title = new Label("Manage Reservations"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        GridPane form = new GridPane(); form.setHgap(15); form.setVgap(15);

        TextField nameF = new TextField();
        if (currentUser.getRole().equalsIgnoreCase("GUEST")) {
            nameF.setText(currentUser.getName()); nameF.setDisable(true);
        } else { nameF.setPromptText("Guest Name"); }

        // --- Category Filter Logic ---
        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add("All Categories");
        categoryFilter.getItems().addAll(roomData.stream().map(Room::getType).distinct().collect(Collectors.toList()));
        categoryFilter.setValue("All Categories");

        ComboBox<String> roomF = new ComboBox<>();
        // Helper to populate rooms based on category
        Runnable populateRooms = () -> {
            String selectedCat = categoryFilter.getValue();
            List<String> filteredRooms = roomData.stream()
                    .filter(r -> selectedCat.equals("All Categories") || r.getType().equals(selectedCat))
                    .map(r -> r.getRoomNumber() + " (" + r.getType() + " - $" + r.getPrice() + ")")
                    .collect(Collectors.toList());
            roomF.setItems(FXCollections.observableArrayList(filteredRooms));
        };
        populateRooms.run();
        categoryFilter.setOnAction(e -> populateRooms.run());
        roomF.setPromptText("Select Room");

        TextField daysF = new TextField(); daysF.setPromptText("Nights");

        // Dynamic Services
        VBox svcBox = new VBox(5);
        List<CheckBox> serviceCheckBoxes = new ArrayList<>();
        for (Service s : serviceData) {
            String label = s.getName() + " ($" + s.getPrice() + (s.isPerNight() ? "/night" : " flat") + ")";
            CheckBox cb = new CheckBox(label); cb.setUserData(s);
            serviceCheckBoxes.add(cb); svcBox.getChildren().add(cb);
        }

        Button bookBtn = new Button("Create Reservation");
        bookBtn.setStyle("-fx-background-color: #556B55; -fx-text-fill: white;");
        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f0ad4e; -fx-text-fill: white;");
        Button cancelBtn = new Button("Cancel Reservation"); // Requirement met
        cancelBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");
        Button clearAllBtn = new Button("🗑 Clear All Data");

        Button importBtn = new Button("📂 Import CSV");
        Button exportBtn = new Button("💾 Export CSV");

        form.addRow(0, new Label("Guest Name:"), nameF);
        form.addRow(1, new Label("Category Filter:"), categoryFilter); // Added preference filter
        form.addRow(2, new Label("Select Room:"), roomF);
        form.addRow(3, new Label("Duration (Nights):"), daysF);
        form.addRow(4, new Label("Additional Services:"), svcBox);

        HBox actions = new HBox(10, bookBtn, updateBtn, cancelBtn);
        if(!currentUser.getRole().equalsIgnoreCase("GUEST")) {
            actions.getChildren().addAll(new Separator(Orientation.VERTICAL), importBtn, exportBtn, clearAllBtn);
        }
        form.add(actions, 1, 5, 2, 1);

        TableView<Booking> table = currentUser.getRole().equalsIgnoreCase("GUEST") ? null : createBookingTable(bookingData);

        if (table != null) {
            table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
                if (newSel != null) {
                    nameF.setText(newSel.getGuestName());
                    daysF.setText(String.valueOf(newSel.getNights()));
                    // Simple logic to find the room in the box
                    categoryFilter.setValue("All Categories"); // Reset filter to find all rooms
                    populateRooms.run();
                    for(String item : roomF.getItems()) {
                        if(item.startsWith(newSel.getRoomNumber() + " ")) {
                            roomF.setValue(item); break;
                        }
                    }
                    for (CheckBox cb : serviceCheckBoxes) {
                        Service s = (Service) cb.getUserData();
                        cb.setSelected(newSel.getServices().contains(s.getName()));
                    }
                }
            });
        }

        bookBtn.setOnAction(e -> {
            try {
                processBooking(nameF, roomF, daysF, serviceCheckBoxes, false, null);
                if(table != null) table.refresh();
            } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Invalid Input: " + ex.getMessage()).show(); }
        });

        updateBtn.setOnAction(e -> {
            if (table == null) return;
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    processBooking(nameF, roomF, daysF, serviceCheckBoxes, true, selected);
                    table.refresh();
                    new Alert(Alert.AlertType.INFORMATION, "Booking Updated!").show();
                } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Error Updating").show(); }
            }
        });

        cancelBtn.setOnAction(e -> {
            if (table == null) return;
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if(selected.getStatus().equals("Completed") || selected.getStatus().equals("Cancelled")) {
                    new Alert(Alert.AlertType.ERROR, "Cannot cancel this booking.").show(); return;
                }
                selected.setStatus("Cancelled");
                updateRoomStatus(selected.getRoomNumber(), "Available");
                table.refresh();
                saveDataToFile();
            }
        });

        clearAllBtn.setOnAction(e -> {
            bookingData.clear(); roomData.forEach(r -> r.setStatus("Available")); saveDataToFile(); if(table!=null) table.refresh();
        });

        exportBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser(); fc.setTitle("Export");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            File f = fc.showSaveDialog(primaryStage);
            if (f != null) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(f))) {
                    writer.write("Guest,Room,Type,Nights,TotalCost,Status,Services,Creator,Date"); writer.newLine();
                    for(Booking b : bookingData) {
                        writer.write(String.join(",", b.getGuestName(), b.getRoomNumber(), b.getRoomType(),
                                String.valueOf(b.getNights()), String.valueOf(b.getTotalCost()),
                                b.getStatus(), b.getServices().replace(",", "|"), b.getCreatedBy(), b.getDate().toString()));
                        writer.newLine();
                    }
                    new Alert(Alert.AlertType.INFORMATION, "Export Successful!").show();
                } catch (IOException ex) { new Alert(Alert.AlertType.ERROR, "Export Failed").show(); }
            }
        });

        importBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            File f = fc.showOpenDialog(primaryStage);
            if (f != null) { loadDataFromFile(f); if(table!=null) table.refresh(); }
        });

        content.getChildren().addAll(title, form);
        if (table != null) content.getChildren().add(table);
        rootLayout.setCenter(content);
    }

    private void processBooking(TextField nameF, ComboBox<String> roomF, TextField daysF, List<CheckBox> serviceBoxes, boolean isEdit, Booking editTarget) {
        if (roomF.getValue() == null) throw new IllegalArgumentException("Select a room");
        String rNum = roomF.getValue().split(" ")[0];
        int nights = Integer.parseInt(daysF.getText());
        Room r = roomData.stream().filter(rm -> rm.getRoomNumber().equals(rNum)).findFirst().orElse(null);

        if (r != null) {
            if (isEdit && editTarget != null && !editTarget.getRoomNumber().equals(rNum)) {
                updateRoomStatus(editTarget.getRoomNumber(), "Available");
            } else if (!isEdit && !r.getStatus().equals("Available")) {
                new Alert(Alert.AlertType.WARNING, "Room is occupied!").show(); return;
            }

            double base = r.getPrice() * nights;
            double extras = 0;
            StringBuilder sList = new StringBuilder();

            for (CheckBox cb : serviceBoxes) {
                if (cb.isSelected()) {
                    Service s = (Service) cb.getUserData();
                    if (s.isPerNight()) extras += (s.getPrice() * nights); else extras += s.getPrice();
                    sList.append(s.getName()).append(", ");
                }
            }
            String servicesStr = sList.length() > 0 ? sList.substring(0, sList.length() - 2) : "";
            String creator = currentUser.getName();

            if (isEdit) {
                editTarget.setGuestName(nameF.getText()); editTarget.setRoomNumber(rNum); editTarget.setRoomType(r.getType());
                editTarget.setNights(nights); editTarget.setTotalCost(base + extras); editTarget.setServices(servicesStr);
            } else {
                bookingData.add(new Booking(nameF.getText(), rNum, r.getType(), nights, base + extras, "Active", servicesStr, 0, "", creator, LocalDate.now()));
            }
            updateRoomStatus(rNum, "Occupied");
            saveDataToFile();
        }
    }

    // --- C. MANAGE SERVICES ---
    private void loadServicesView() {
        VBox content = new VBox(15); content.setPadding(new Insets(30));
        Label title = new Label("Manage Additional Services"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField searchField = new TextField(); searchField.setPromptText("🔍 Search Services...");
        TableView<Service> table = new TableView<>();
        FilteredList<Service> filteredData = new FilteredList<>(serviceData, p -> true);
        table.setItems(filteredData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Service, String> cName = new TableColumn<>("Service Name"); cName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Service, Double> cPrice = new TableColumn<>("Price"); cPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<Service, Boolean> cType = new TableColumn<>("Is Per Night?"); cType.setCellValueFactory(new PropertyValueFactory<>("perNight"));
        table.getColumns().addAll(cName, cPrice, cType);

        HBox form = new HBox(10);
        TextField txtName = new TextField(); txtName.setPromptText("Service Name");
        TextField txtPrice = new TextField(); txtPrice.setPromptText("Price");
        CheckBox chkPerNight = new CheckBox("Charge Per Night?");
        Button addBtn = new Button("Add"); addBtn.setStyle("-fx-background-color: #5cb85c; -fx-text-fill: white;");
        Button updateBtn = new Button("Update"); updateBtn.setStyle("-fx-background-color: #f0ad4e; -fx-text-fill: white;");
        Button delBtn = new Button("Remove"); delBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");

        form.getChildren().addAll(txtName, txtPrice, chkPerNight, addBtn, updateBtn, delBtn);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(s -> { if (newVal == null || newVal.isEmpty()) return true; return s.getName().toLowerCase().contains(newVal.toLowerCase()); });
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) { txtName.setText(newVal.getName()); txtPrice.setText(String.valueOf(newVal.getPrice())); chkPerNight.setSelected(newVal.isPerNight()); }
        });

        addBtn.setOnAction(e -> {
            try { serviceData.add(new Service(txtName.getText(), Double.parseDouble(txtPrice.getText()), chkPerNight.isSelected())); saveServicesToFile(); txtName.clear(); txtPrice.clear(); } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Invalid Input").show(); }
        });
        updateBtn.setOnAction(e -> {
            Service s = table.getSelectionModel().getSelectedItem();
            if (s != null) { s.setName(txtName.getText()); s.setPrice(Double.parseDouble(txtPrice.getText())); s.setPerNight(chkPerNight.isSelected()); table.refresh(); saveServicesToFile(); }
        });
        delBtn.setOnAction(e -> { Service s = table.getSelectionModel().getSelectedItem(); if(s != null) { serviceData.remove(s); saveServicesToFile(); } });

        content.getChildren().addAll(title, searchField, table, new Separator(), new Label("Edit/Add Service"), form);
        rootLayout.setCenter(content);
    }

    // --- D. ROOM MANAGEMENT ---
    private void loadRoomView() {
        VBox content = new VBox(15); content.setPadding(new Insets(30));
        Label title = new Label("Room Inventory Management"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField searchField = new TextField(); searchField.setPromptText("🔍 Search Room Number, Type or Status...");
        searchField.setMaxWidth(300);

        TableView<Room> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        FilteredList<Room> filteredData = new FilteredList<>(roomData, p -> true);
        table.setItems(filteredData);

        TableColumn<Room, String> cNum = new TableColumn<>("Number"); cNum.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Room, String> cType = new TableColumn<>("Category"); cType.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Room, Double> cPrice = new TableColumn<>("Price"); cPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<Room, String> cStatus = new TableColumn<>("Status"); cStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cStatus.setCellFactory(col -> new TableCell<Room, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    if (item.equals("Available")) setTextFill(Color.GREEN); else if (item.equals("Occupied")) setTextFill(Color.RED); else setTextFill(Color.ORANGE);
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        table.getColumns().addAll(cNum, cType, cPrice, cStatus);

        VBox adminPanel = new VBox(10);
        if (!currentUser.getRole().equalsIgnoreCase("GUEST")) {
            Separator sep = new Separator(); Label formLbl = new Label("Manage Rooms"); formLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #556B55;");
            GridPane form = new GridPane(); form.setHgap(10); form.setVgap(10);

            TextField txtNum = new TextField(); txtNum.setPromptText("Room Number");
            ComboBox<String> typeBox = new ComboBox<>(); typeBox.getItems().addAll("Standard", "Deluxe", "Suite"); typeBox.setEditable(true); typeBox.setPromptText("Type");
            TextField txtPrice = new TextField(); txtPrice.setPromptText("Price");
            ComboBox<String> statusBox = new ComboBox<>(); statusBox.getItems().addAll("Available", "Occupied", "Maintenance"); statusBox.setValue("Available");

            Button addBtn = new Button("➕ Add"); Button updateBtn = new Button("✏ Update"); Button delBtn = new Button("🗑 Remove");
            addBtn.setStyle("-fx-background-color: #5cb85c; -fx-text-fill: white;"); updateBtn.setStyle("-fx-background-color: #f0ad4e; -fx-text-fill: white;"); delBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");

            form.addRow(0, new Label("Number:"), txtNum, new Label("Type:"), typeBox);
            form.addRow(1, new Label("Price:"), txtPrice, new Label("Status:"), statusBox);
            form.add(new HBox(10, addBtn, updateBtn, delBtn), 1, 2, 3, 1);

            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                filteredData.setPredicate(room -> {
                    if (newVal == null || newVal.isEmpty()) return true;
                    String lower = newVal.toLowerCase();
                    return room.getRoomNumber().toLowerCase().contains(lower) ||
                            room.getStatus().toLowerCase().contains(lower) ||
                            room.getType().toLowerCase().contains(lower);
                });
            });

            table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) { txtNum.setText(newVal.getRoomNumber()); typeBox.setValue(newVal.getType()); txtPrice.setText(String.valueOf(newVal.getPrice())); statusBox.setValue(newVal.getStatus()); }
            });
            addBtn.setOnAction(e -> { try { roomData.add(new Room(txtNum.getText(), typeBox.getValue(), Double.parseDouble(txtPrice.getText()), statusBox.getValue())); saveRoomsToFile(); } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Invalid Input").show(); } });
            updateBtn.setOnAction(e -> { Room r = table.getSelectionModel().getSelectedItem(); if (r != null) { r.setRoomNumber(txtNum.getText()); r.setType(typeBox.getValue()); r.setPrice(Double.parseDouble(txtPrice.getText())); r.setStatus(statusBox.getValue()); table.refresh(); saveRoomsToFile(); } });
            delBtn.setOnAction(e -> { Room r = table.getSelectionModel().getSelectedItem(); if (r != null) { roomData.remove(r); saveRoomsToFile(); } });
            adminPanel.getChildren().addAll(sep, formLbl, form);
        }
        content.getChildren().addAll(title, searchField, table, adminPanel);
        rootLayout.setCenter(content);
    }

    // --- E. REPORTS (EXTENDED FOR REQUIREMENTS) ---
    private void loadReportsView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));
        Label title = new Label("Analytics & Reports Engine"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        HBox controls = new HBox(15);
        DatePicker startP = new DatePicker(LocalDate.now().minusMonths(1));
        DatePicker endP = new DatePicker(LocalDate.now());
        Button genBtn = new Button("Generate All Reports");
        genBtn.setStyle("-fx-background-color: #556B55; -fx-text-fill: white;");

        TabPane tabs = new TabPane();
        TextArea roomReport = new TextArea(); roomReport.setEditable(false);
        TextArea serviceReport = new TextArea(); serviceReport.setEditable(false);
        TextArea userReport = new TextArea(); userReport.setEditable(false);
        TextArea financeReport = new TextArea(); financeReport.setEditable(false);

        tabs.getTabs().add(new Tab("Rooms", roomReport));
        tabs.getTabs().add(new Tab("Services", serviceReport));
        tabs.getTabs().add(new Tab("Users", userReport));
        tabs.getTabs().add(new Tab("Financials", financeReport));

        genBtn.setOnAction(e -> {
            LocalDate s = startP.getValue(); LocalDate end = endP.getValue();
            List<Booking> filtered = bookingData.stream().filter(b -> !b.getDate().isBefore(s) && !b.getDate().isAfter(end)).collect(Collectors.toList());

            // 1. Room Reports
            StringBuilder rb = new StringBuilder("=== ROOM REPORTS ===\nPeriod: " + s + " to " + end + "\n\n");
            if (!filtered.isEmpty()) {
                Map<String, Long> roomCounts = filtered.stream().collect(Collectors.groupingBy(Booking::getRoomNumber, Collectors.counting()));
                Map<String, Double> roomRev = filtered.stream().collect(Collectors.groupingBy(Booking::getRoomNumber, Collectors.summingDouble(Booking::getTotalCost)));

                String topRoom = Collections.max(roomCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
                String topRoomCat = getRoomCategory(topRoom);
                rb.append("Most Reserved Room: ").append(topRoom).append(" (Category: ").append(topRoomCat).append(")\n");
                rb.append("  - Reservation Count: ").append(roomCounts.get(topRoom)).append("\n");

                String maxRevRoom = Collections.max(roomRev.entrySet(), Map.Entry.comparingByValue()).getKey();
                String maxRevRoomCat = getRoomCategory(maxRevRoom);
                rb.append("Most Revenue Room: ").append(maxRevRoom).append(" (Category: ").append(maxRevRoomCat).append(")\n");
                rb.append("  - Total Revenue: $").append(String.format("%.2f", roomRev.get(maxRevRoom))).append("\n\n");

                rb.append("--- Details by Category ---\n");
                Map<String, List<Booking>> byCat = filtered.stream().collect(Collectors.groupingBy(b -> getRoomCategory(b.getRoomNumber())));
                byCat.forEach((cat, list) -> {
                    rb.append("Category: ").append(cat).append(" - Reservations: ").append(list.size()).append("\n");
                });
            } else rb.append("No data for period.");
            roomReport.setText(rb.toString());

            // 2. Service Reports
            StringBuilder sb = new StringBuilder("=== SERVICE REPORTS ===\n\n");
            List<String> allSvcs = filtered.stream().flatMap(b -> Arrays.stream(b.getServices().split(","))).map(String::trim).filter(str -> !str.isEmpty()).collect(Collectors.toList());
            sb.append("Total Service Requests: ").append(allSvcs.size()).append("\n");
            if (!allSvcs.isEmpty()) {
                Map<String, Long> svcCounts = allSvcs.stream().collect(Collectors.groupingBy(k -> k, Collectors.counting()));
                String topSvc = Collections.max(svcCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
                sb.append("Most Requested Service: ").append(topSvc).append(" (").append(svcCounts.get(topSvc)).append(" requests)\n\n");

                // Approximate Revenue (Naive calculation based on current prices, as historic price isn't stored per service)
                sb.append("Service Revenue Estimates (Based on current prices):\n");
                Map<String, Double> svcRev = new HashMap<>();
                for(String svcName : svcCounts.keySet()) {
                    double price = serviceData.stream().filter(ser -> ser.getName().equals(svcName)).findFirst().map(Service::getPrice).orElse(0.0);
                    double rev = price * svcCounts.get(svcName);
                    svcRev.put(svcName, rev);
                    sb.append(" - ").append(svcName).append(": $").append(rev).append("\n");
                }
                String topRevSvc = Collections.max(svcRev.entrySet(), Map.Entry.comparingByValue()).getKey();
                sb.append("\nMost Revenue Service: ").append(topRevSvc);
            }
            serviceReport.setText(sb.toString());

            // 3. User Reports
            StringBuilder ub = new StringBuilder("=== USER REPORTS ===\n\n");
            // Receptionists
            ub.append("--- RECEPTIONISTS ---\n");
            Map<String, List<Booking>> byUser = filtered.stream().collect(Collectors.groupingBy(Booking::getCreatedBy));
            String topRecep = "None"; double maxRecRev = 0; int maxRecCount = 0;

            for(String creator : byUser.keySet()) {
                // Check if creator is a receptionist
                boolean isRecep = userList.stream().anyMatch(u -> u.getName().equals(creator) && u.getRole().equalsIgnoreCase("RECEPTIONIST"));
                if(isRecep) {
                    List<Booking> bl = byUser.get(creator);
                    double rev = bl.stream().mapToDouble(Booking::getTotalCost).sum();
                    ub.append("Name: ").append(creator).append(" | Res: ").append(bl.size()).append(" | Rev: $").append(rev).append("\n");
                    if (bl.size() > maxRecCount) { maxRecCount = bl.size(); topRecep = creator; }
                }
            }
            ub.append("\nTop Receptionist (Count): ").append(topRecep).append("\n\n");

            // Guests
            ub.append("--- GUESTS ---\n");
            Map<String, List<Booking>> byGuest = filtered.stream().collect(Collectors.groupingBy(Booking::getGuestName));
            String topGuest = "None"; String topGuestRev = "None";
            int maxGuestCount = 0; double maxGuestRev = 0;

            for(String gName : byGuest.keySet()) {
                List<Booking> bl = byGuest.get(gName);
                double rev = bl.stream().mapToDouble(Booking::getTotalCost).sum();
                ub.append("Guest: ").append(gName).append(" | Res: ").append(bl.size()).append(" | Rev: $").append(rev).append("\n");
                if (bl.size() > maxGuestCount) { maxGuestCount = bl.size(); topGuest = gName; }
                if (rev > maxGuestRev) { maxGuestRev = rev; topGuestRev = gName; }
            }
            ub.append("\nGuest with Max Reservations: ").append(topGuest);
            ub.append("\nGuest with Max Revenue: ").append(topGuestRev);
            userReport.setText(ub.toString());

            // 4. Financials
            StringBuilder fb = new StringBuilder("=== FINANCIALS & RESERVATIONS ===\n\n");
            double periodRev = filtered.stream().mapToDouble(Booking::getTotalCost).sum();
            fb.append("Total Revenue: $").append(String.format("%.2f", periodRev)).append("\n");
            if(!filtered.isEmpty()) {
                fb.append("Average Revenue per Booking: $").append(String.format("%.2f", periodRev / filtered.size())).append("\n");
            }
            fb.append("\nDetailed Reservations List:\n");
            for(Booking b : filtered) {
                fb.append(String.format("ID: [%s] | Guest: %s | Room: %s | Cost: $%.2f | Status: %s\n",
                        b.getDate(), b.getGuestName(), b.getRoomNumber(), b.getTotalCost(), b.getStatus()));
            }
            financeReport.setText(fb.toString());
        });

        controls.getChildren().addAll(new Label("From:"), startP, new Label("To:"), endP, genBtn);
        content.getChildren().addAll(title, controls, tabs);
        rootLayout.setCenter(content);
    }

    // --- F. BILLING (RESTORED HISTORY) ---
    private void loadBillingView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));

        FilteredList<Booking> activeBookings = new FilteredList<>(bookingData, b -> b.getStatus().equals("Active"));
        TableView<Booking> table = createBookingTable(activeBookings);
        Button checkoutBtn = new Button("Process Checkout");
        checkoutBtn.setStyle("-fx-background-color: #556B55; -fx-text-fill: white;");
        checkoutBtn.setOnAction(e -> {
            Booking b = table.getSelectionModel().getSelectedItem();
            if(b != null) { b.setStatus("Completed"); updateRoomStatus(b.getRoomNumber(), "Available"); saveDataToFile(); loadBillingView(); }
        });

        Label histLbl = new Label("Checked Out History"); histLbl.setStyle("-fx-font-weight: bold;");
        FilteredList<Booking> histBookings = new FilteredList<>(bookingData, b -> b.getStatus().equals("Completed"));
        TableView<Booking> histTable = createBookingTable(histBookings);

        content.getChildren().addAll(new Label("Active Bookings"), table, checkoutBtn, new Separator(), histLbl, histTable);
        rootLayout.setCenter(content);
    }

    // --- G. SETTINGS (Now Full CRUD for Users) ---
    private void loadSettingsView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));
        Label title = new Label("User Management"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TableView<User> table = new TableView<>(userList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<User, String> cName = new TableColumn<>("Name"); cName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<User, String> cUser = new TableColumn<>("Username"); cUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<User, String> cRole = new TableColumn<>("Role"); cRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        table.getColumns().addAll(cName, cUser, cRole);

        // CRUD Form
        GridPane form = new GridPane(); form.setHgap(10); form.setVgap(10);
        TextField tfName = new TextField(); tfName.setPromptText("Full Name");
        TextField tfUser = new TextField(); tfUser.setPromptText("Username");
        TextField tfPass = new TextField(); tfPass.setPromptText("Password");
        ComboBox<String> cbRole = new ComboBox<>(); cbRole.getItems().addAll("ADMIN", "RECEPTIONIST", "GUEST"); cbRole.setValue("GUEST");

        Button addBtn = new Button("Add User"); addBtn.setStyle("-fx-background-color: #5cb85c; -fx-text-fill: white;");
        Button editBtn = new Button("Edit Selected"); editBtn.setStyle("-fx-background-color: #f0ad4e; -fx-text-fill: white;");
        Button delBtn = new Button("Remove"); delBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");

        form.addRow(0, new Label("Name:"), tfName, new Label("Role:"), cbRole);
        form.addRow(1, new Label("Username:"), tfUser, new Label("Password:"), tfPass);
        form.add(new HBox(10, addBtn, editBtn, delBtn), 1, 2, 2, 1);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, n) -> {
            if (n != null) { tfName.setText(n.getName()); tfUser.setText(n.getUsername()); tfPass.setText(n.getPassword()); cbRole.setValue(n.getRole()); }
        });

        addBtn.setOnAction(e -> {
            int newId = userList.stream().mapToInt(User::getId).max().orElse(0) + 1;
            userList.add(new User(newId, tfName.getText(), "", "", tfUser.getText(), tfPass.getText(), cbRole.getValue()));
            saveUsersToFile();
        });

        editBtn.setOnAction(e -> {
            User u = table.getSelectionModel().getSelectedItem();
            if (u != null) {
                u.setName(tfName.getText()); u.setUsername(tfUser.getText()); u.setPassword(tfPass.getText()); u.setRole(cbRole.getValue());
                table.refresh(); saveUsersToFile();
            }
        });

        delBtn.setOnAction(e -> {
            User u = table.getSelectionModel().getSelectedItem();
            if(u != null) { userList.remove(u); saveUsersToFile(); }
        });

        content.getChildren().addAll(title, table, new Separator(), new Label("Edit/Create User"), form);
        rootLayout.setCenter(content);
    }

    // --- H. GUEST HISTORY (WITH RATING) ---
    private void loadGuestHistoryView() {
        VBox content = new VBox(20); content.setPadding(new Insets(30));
        Label title = new Label("My Stay History"); title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        FilteredList<Booking> myBookings = new FilteredList<>(bookingData, b -> b.getGuestName().equalsIgnoreCase(currentUser.getName()));
        TableView<Booking> table = createBookingTable(myBookings);

        // Add Rating Column
        TableColumn<Booking, Void> rateCol = new TableColumn<>("Action");
        rateCol.setCellFactory(param -> new TableCell<Booking, Void>() {
            private final Button btn = new Button("Rate");
            {
                btn.setOnAction(event -> {
                    Booking data = getTableView().getItems().get(getIndex());
                    TextInputDialog dialog = new TextInputDialog(String.valueOf(data.getRating() > 0 ? data.getRating() : 5));
                    dialog.setTitle("Rate Stay");
                    dialog.setHeaderText("Rate your stay at Room " + data.getRoomNumber());
                    dialog.setContentText("Enter Rating (1-5):");
                    dialog.showAndWait().ifPresent(rating -> {
                        try {
                            int r = Integer.parseInt(rating);
                            if (r < 1 || r > 5) throw new NumberFormatException();
                            data.setRating(r);
                            saveDataToFile();
                            new Alert(Alert.AlertType.INFORMATION, "Thank you for rating!").show();
                        } catch (NumberFormatException e) {
                            new Alert(Alert.AlertType.ERROR, "Please enter number 1-5").show();
                        }
                    });
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Booking b = getTableView().getItems().get(getIndex());
                    if (b.getStatus().equals("Completed")) setGraphic(btn);
                    else setGraphic(null);
                }
            }
        });
        table.getColumns().add(rateCol);

        content.getChildren().addAll(title, table);
        rootLayout.setCenter(content);
    }

    // --- HELPERS ---
    private TableView<Booking> createBookingTable(ObservableList<Booking> data) {
        TableView<Booking> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Booking, String> c1 = new TableColumn<>("Date"); c1.setCellValueFactory(new PropertyValueFactory<>("date"));
        TableColumn<Booking, String> c2 = new TableColumn<>("Guest"); c2.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        TableColumn<Booking, String> c3 = new TableColumn<>("Room"); c3.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Booking, Integer> cNights = new TableColumn<>("Nights"); cNights.setCellValueFactory(new PropertyValueFactory<>("nights"));
        TableColumn<Booking, Double> c4 = new TableColumn<>("Total"); c4.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        TableColumn<Booking, String> c5 = new TableColumn<>("Status"); c5.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<Booking, Integer> c6 = new TableColumn<>("Rating"); c6.setCellValueFactory(new PropertyValueFactory<>("rating"));

        table.getColumns().addAll(c1, c2, c3, cNights, c4, c5, c6);
        return table;
    }

    private void updateRoomStatus(String roomNum, String status) {
        for (Room r : roomData) if (r.getRoomNumber().equals(roomNum)) r.setStatus(status);
        saveRoomsToFile();
    }

    private Button createNavBtn(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button btn = new Button(text); btn.setMaxWidth(Double.MAX_VALUE); btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 12;");
        btn.setOnAction(action);
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #f0f0f0; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 12;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 12;"));
        return btn;
    }

    private VBox createCard(String title, String value) {
        VBox card = new VBox(10); card.setPadding(new Insets(20)); card.setPrefSize(200, 120);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 3);");
        card.getChildren().addAll(new Label(title), new Label(value));
        return card;
    }

    // --- PERSISTENCE ---
    private void saveDataToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Booking b : bookingData) {
                writer.write(String.join(",",
                        b.getGuestName(), b.getRoomNumber(), b.getRoomType(), String.valueOf(b.getNights()),
                        String.valueOf(b.getTotalCost()), b.getStatus(), b.getServices().replace(",","|"),
                        String.valueOf(b.getRating()), b.getFeedback().replace(",",";"), b.getCreatedBy(), b.getDate().toString()
                ));
                writer.newLine();
            }
        } catch (IOException e) {}
    }

    private void saveRoomsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOM_FILE))) {
            for (Room r : roomData) {
                writer.write(r.getRoomNumber() + "," + r.getType() + "," + r.getPrice() + "," + r.getStatus());
                writer.newLine();
            }
        } catch (IOException e) {}
    }

    private void saveServicesToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SERVICE_FILE))) {
            for (Service s : serviceData) {
                writer.write(s.getName() + "," + s.getPrice() + "," + s.isPerNight());
                writer.newLine();
            }
        } catch (IOException e) {}
    }

    private void saveUsersToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USER_FILE))) {
            for (User u : userList) {
                writer.write(u.getId() + "," + u.getName() + "," + u.getUsername() + "," + u.getPassword() + "," + u.getRole());
                writer.newLine();
            }
        } catch (IOException e) {}
    }

    private void loadRoomsFromFile() {
        File file = new File(ROOM_FILE);
        if (!file.exists()) { initializeDefaultRooms(); return; }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) { roomData.add(new Room(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3])); }
            }
        } catch (IOException e) {}
    }

    private void loadServicesFromFile() {
        File file = new File(SERVICE_FILE);
        if (!file.exists()) { initializeDefaultServices(); return; }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) { serviceData.add(new Service(parts[0], Double.parseDouble(parts[1]), Boolean.parseBoolean(parts[2]))); }
            }
        } catch (IOException e) {}
    }

    private void loadUsersFromFile() {
        File file = new File(USER_FILE);
        if (!file.exists()) { initializeDefaultUsers(); return; }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    userList.add(new User(Integer.parseInt(parts[0]), parts[1], "", "", parts[2], parts[3], parts[4]));
                }
            }
        } catch (IOException e) {}
    }

    private void loadDataFromFile(File file) {
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 11) {
                    Booking b = new Booking(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), Double.parseDouble(parts[4]),
                            parts[5], parts[6].replace("|",","), Integer.parseInt(parts[7]), parts[8].replace(";",","), parts[9], LocalDate.parse(parts[10]));
                    bookingData.add(b);
                    if(parts[5].equals("Active")) updateRoomStatus(parts[1], "Occupied");
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    // ==================== MODELS ====================
    public static class User {
        private int id; private String name, email, phone, username, password, role;
        public User(int id, String n, String e, String p, String u, String pass, String r) { this.id=id; name=n; email=e; phone=p; username=u; password=pass; role=r; }
        public int getId() { return id; } public String getUsername() { return username; } public String getPassword() { return password; } public String getRole() { return role; } public String getName() { return name; } public String getEmail() { return email; } public String getPhone() { return phone; }
        public void setUsername(String username) { this.username = username; } public void setPassword(String password) { this.password = password; } public void setEmail(String email) { this.email = email; }
        public void setRole(String role) { this.role = role; } public void setName(String name) { this.name = name; }
    }

    public static class Room {
        private String roomNumber, type; private double price; private SimpleStringProperty status;
        public Room(String rNum, String type, double price, String status) { this.roomNumber = rNum; this.type = type; this.price = price; this.status = new SimpleStringProperty(status); }
        public String getRoomNumber() { return roomNumber; } public String getType() { return type; } public double getPrice() { return price; } public String getStatus() { return status.get(); }
        public void setRoomNumber(String n) { this.roomNumber = n; } public void setType(String t) { this.type = t; } public void setPrice(double p) { this.price = p; } public void setStatus(String s) { this.status.set(s); }
    }

    public static class Service {
        private SimpleStringProperty name; private SimpleDoubleProperty price; private SimpleBooleanProperty perNight;
        public Service(String n, double p, boolean pn) { this.name = new SimpleStringProperty(n); this.price = new SimpleDoubleProperty(p); this.perNight = new SimpleBooleanProperty(pn); }
        public String getName() { return name.get(); } public void setName(String n) { this.name.set(n); }
        public double getPrice() { return price.get(); } public void setPrice(double p) { this.price.set(p); }
        public boolean isPerNight() { return perNight.get(); } public void setPerNight(boolean b) { this.perNight.set(b); }
    }

    public static class Booking {
        private SimpleStringProperty guestName; private String roomNumber; private String roomType; private int nights; private double totalCost;
        private SimpleStringProperty status; private String services; private int rating; private String feedback;
        private String createdBy; private LocalDate date;

        public Booking(String name, String room, String rType, int nights, double cost, String status, String services, int rating, String feedback, String createdBy, LocalDate date) {
            this.guestName = new SimpleStringProperty(name); this.roomNumber = room; this.roomType = rType; this.nights = nights; this.totalCost = cost;
            this.status = new SimpleStringProperty(status); this.services = services; this.rating = rating; this.feedback = feedback;
            this.createdBy = createdBy; this.date = date;
        }

        public void setGuestName(String n) { this.guestName.set(n); } public void setRoomNumber(String r) { this.roomNumber = r; } public void setRoomType(String t) { this.roomType = t; }
        public void setNights(int n) { this.nights = n; } public void setTotalCost(double c) { this.totalCost = c; } public void setServices(String s) { this.services = s; }

        public String getGuestName() { return guestName.get(); } public String getRoomNumber() { return roomNumber; } public String getRoomType() { return roomType; }
        public int getNights() { return nights; } public double getTotalCost() { return totalCost; } public String getStatus() { return status.get(); }
        public void setStatus(String s) { this.status.set(s); } public String getServices() { return services; }
        public int getRating() { return rating; } public void setRating(int r) { this.rating = r; } public String getFeedback() { return feedback; } public void setFeedback(String f) { this.feedback = f; }
        public String getCreatedBy() { return createdBy; } public LocalDate getDate() { return date; }
    }
}