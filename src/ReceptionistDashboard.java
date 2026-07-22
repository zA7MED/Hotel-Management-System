import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class ReceptionistDashboard {

    private Stage stage;
    private BorderPane root;
    private VBox contentArea;

    public void show(Stage primaryStage) {
        stage = primaryStage;
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f0f0f0;");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        VBox topBar = createTopBar();
        root.setTop(topBar);

        contentArea = new VBox();
        contentArea.setPadding(new Insets(20));
        contentArea.setStyle("-fx-background-color: #f0f0f0;");
        showDashboardContent();
        root.setCenter(contentArea);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setWidth(1000);
        stage.setHeight(700);
    }

    private VBox createTopBar() {
        VBox topBar = new VBox();
        topBar.setStyle("-fx-background-color: #1e5f5f; -fx-padding: 15;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Receptionist Dashboard");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);

        topBar.getChildren().add(titleLabel);
        return topBar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setStyle("-fx-background-color: #2c5f5f; -fx-padding: 20;");
        sidebar.setPrefWidth(200);

        Label menuLabel = new Label("MENU");
        menuLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        menuLabel.setTextFill(Color.WHITE);

        Button dashboardBtn = createSidebarButton("Dashboard");
        Button checkInBtn = createSidebarButton("Check-in Guest");
        Button checkOutBtn = createSidebarButton("Check-out Guest");
        Button reservationsBtn = createSidebarButton("View Reservations");
        Button roomsBtn = createSidebarButton("Available Rooms");
        Button logoutBtn = createSidebarButton("Logout");
        logoutBtn.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #c23030; -fx-text-fill: white; -fx-cursor: hand;");

        dashboardBtn.setOnAction(e -> showDashboardContent());
        checkInBtn.setOnAction(e -> showCheckInForm());
        checkOutBtn.setOnAction(e -> showCheckOutForm());
        reservationsBtn.setOnAction(e -> showReservations());
        roomsBtn.setOnAction(e -> showAvailableRooms());
        logoutBtn.setOnAction(e -> logout());

        sidebar.getChildren().addAll(
                menuLabel,
                new Separator(),
                dashboardBtn,
                checkInBtn,
                checkOutBtn,
                reservationsBtn,
                roomsBtn,
                new Separator(),
                logoutBtn
        );

        return sidebar;
    }

    private Button createSidebarButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(160);
        button.setPrefHeight(40);
        button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #3d7a7a; -fx-text-fill: white; -fx-cursor: hand;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #4a9a9a; -fx-text-fill: white; -fx-cursor: hand;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #3d7a7a; -fx-text-fill: white; -fx-cursor: hand;"));
        return button;
    }

    private void showDashboardContent() {
        contentArea.getChildren().clear();

        VBox dashboardBox = new VBox(20);
        dashboardBox.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Receptionist Dashboard");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        HBox statsBox = new HBox(20);
        statsBox.getChildren().addAll(
                createStatCard("Check-ins Today", "8", "#4CAF50"),
                createStatCard("Check-outs Today", "5", "#2196F3"),
                createStatCard("Available Rooms", "13", "#FF9800"),
                createStatCard("Pending Reservations", "4", "#9C27B0")
        );

        dashboardBox.getChildren().addAll(welcomeLabel, statsBox);
        contentArea.getChildren().add(dashboardBox);
    }

    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: " + color + "; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        card.setPrefWidth(200);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", 12));
        titleLabel.setTextFill(Color.web("#666666"));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private void showCheckInForm() {
        contentArea.getChildren().clear();

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        formBox.setPrefWidth(500);

        Label titleLabel = new Label("Guest Check-in");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label resIdLabel = new Label("Reservation ID:");
        TextField resIdField = new TextField();
        resIdField.setPromptText("Enter Reservation ID");

        Label guestLabel = new Label("Guest Name:");
        TextField guestField = new TextField();
        guestField.setPromptText("Enter Guest Name");

        Label roomLabel = new Label("Room Number:");
        ComboBox<String> roomCombo = new ComboBox<>();
        roomCombo.getItems().addAll("101", "102", "103", "104", "105");

        Label arrivalLabel = new Label("Arrival Date:");
        DatePicker arrivalDate = new DatePicker();

        Button checkInBtn = new Button("Complete Check-in");
        checkInBtn.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: #4CAF50; -fx-text-fill: white;");

        Label successLabel = new Label();
        successLabel.setTextFill(Color.GREEN);

        checkInBtn.setOnAction(e -> {
            if (!resIdField.getText().isEmpty() && !guestField.getText().isEmpty() && roomCombo.getValue() != null) {
                successLabel.setText("✓ Check-in completed successfully for " + guestField.getText());
                resIdField.clear();
                guestField.clear();
            }
        });

        formBox.getChildren().addAll(
                titleLabel,
                resIdLabel, resIdField,
                guestLabel, guestField,
                roomLabel, roomCombo,
                arrivalLabel, arrivalDate,
                checkInBtn,
                successLabel
        );

        contentArea.getChildren().add(formBox);
    }

    private void showCheckOutForm() {
        contentArea.getChildren().clear();

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        formBox.setPrefWidth(500);

        Label titleLabel = new Label("Guest Check-out");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label guestLabel = new Label("Guest Name:");
        TextField guestField = new TextField();
        guestField.setPromptText("Enter Guest Name");

        Label roomLabel = new Label("Room Number:");
        ComboBox<String> roomCombo = new ComboBox<>();
        roomCombo.getItems().addAll("101", "102", "104", "106");

        Label stayDaysLabel = new Label("Number of Days:");
        Spinner<Integer> daysSpinner = new Spinner<>(1, 30, 1);

        Label totalLabel = new Label("Total Amount Due: $0");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        totalLabel.setTextFill(Color.web("#d32f2f"));

        Button checkOutBtn = new Button("Complete Check-out");
        checkOutBtn.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: #ff9800; -fx-text-fill: white;");

        Label successLabel = new Label();
        successLabel.setTextFill(Color.GREEN);

        checkOutBtn.setOnAction(e -> {
            if (!guestField.getText().isEmpty() && roomCombo.getValue() != null) {
                successLabel.setText("✓ Check-out completed for " + guestField.getText());
                guestField.clear();
            }
        });

        formBox.getChildren().addAll(
                titleLabel,
                guestLabel, guestField,
                roomLabel, roomCombo,
                stayDaysLabel, daysSpinner,
                totalLabel,
                checkOutBtn,
                successLabel
        );

        contentArea.getChildren().add(formBox);
    }

    private void showReservations() {
        contentArea.getChildren().clear();

        VBox resBox = new VBox(15);
        resBox.setPadding(new Insets(20));

        Label titleLabel = new Label("Reservations");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TableView<ReservationRecord> table = new TableView<>();

        TableColumn<ReservationRecord, String> resIdCol = new TableColumn<>("Reservation ID");
        resIdCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().resId));
        resIdCol.setPrefWidth(120);

        TableColumn<ReservationRecord, String> guestCol = new TableColumn<>("Guest Name");
        guestCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().guestName));
        guestCol.setPrefWidth(150);

        TableColumn<ReservationRecord, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().room));
        roomCol.setPrefWidth(80);

        TableColumn<ReservationRecord, String> dateCol = new TableColumn<>("Check-in");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().checkIn));
        dateCol.setPrefWidth(120);

        TableColumn<ReservationRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().status));
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(resIdCol, guestCol, roomCol, dateCol, statusCol);
        table.setPrefHeight(400);

        table.getItems().addAll(
                new ReservationRecord("RES001", "John Doe", "101", "2025-12-21", "CHECKED_IN"),
                new ReservationRecord("RES002", "Jane Smith", "102", "2025-12-22", "PENDING"),
                new ReservationRecord("RES003", "Bob Wilson", "103", "2025-12-23", "PENDING")
        );

        resBox.getChildren().addAll(titleLabel, table);
        contentArea.getChildren().add(resBox);
    }

    private void showAvailableRooms() {
        contentArea.getChildren().clear();

        VBox roomBox = new VBox(15);
        roomBox.setPadding(new Insets(20));

        Label titleLabel = new Label("Available Rooms");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TableView<RoomRecord> table = new TableView<>();

        TableColumn<RoomRecord, String> roomNoCol = new TableColumn<>("Room No.");
        roomNoCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().roomNo));
        roomNoCol.setPrefWidth(100);

        TableColumn<RoomRecord, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().type));
        typeCol.setPrefWidth(100);

        TableColumn<RoomRecord, String> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().capacity));
        capacityCol.setPrefWidth(100);

        TableColumn<RoomRecord, String> priceCol = new TableColumn<>("Price/Night");
        priceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().price));
        priceCol.setPrefWidth(120);

        table.getColumns().addAll(roomNoCol, typeCol, capacityCol, priceCol);
        table.setPrefHeight(400);

        table.getItems().addAll(
                new RoomRecord("101", "Single", "1", "$80"),
                new RoomRecord("103", "Double", "2", "$120"),
                new RoomRecord("105", "Suite", "3", "$180"),
                new RoomRecord("107", "Single", "1", "$80"),
                new RoomRecord("109", "Double", "2", "$120")
        );

        roomBox.getChildren().addAll(titleLabel, table);
        contentArea.getChildren().add(roomBox);
    }

    private void logout() {
        Stage loginStage = new Stage();
        LoginWindow loginWindow = new LoginWindow();
        try {
            loginWindow.start(loginStage);
        } catch (Exception e) {
            e.printStackTrace();
        }
        stage.close();
    }

    public static class RoomRecord {
        public String roomNo, type, capacity, price;

        public RoomRecord(String roomNo, String type, String capacity, String price) {
            this.roomNo = roomNo;
            this.type = type;
            this.capacity = capacity;
            this.price = price;
        }
    }

    public static class ReservationRecord {
        public String resId, guestName, room, checkIn, status;

        public ReservationRecord(String resId, String guestName, String room, String checkIn, String status) {
            this.resId = resId;
            this.guestName = guestName;
            this.room = room;
            this.checkIn = checkIn;
            this.status = status;
        }
    }
}
