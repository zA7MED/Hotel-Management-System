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

public class GuestDashboard {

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
        topBar.setStyle("-fx-background-color: #4a235a; -fx-padding: 15;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Guest Dashboard");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);

        topBar.getChildren().add(titleLabel);
        return topBar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setStyle("-fx-background-color: #6a3a7a; -fx-padding: 20;");
        sidebar.setPrefWidth(200);

        Label menuLabel = new Label("MENU");
        menuLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        menuLabel.setTextFill(Color.WHITE);

        Button dashboardBtn = createSidebarButton("Dashboard");
        Button bookBtn = createSidebarButton("Book Room");
        Button reservationsBtn = createSidebarButton("My Reservations");
        Button servicesBtn = createSidebarButton("Request Service");
        Button profileBtn = createSidebarButton("My Profile");
        Button logoutBtn = createSidebarButton("Logout");
        logoutBtn.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #c23030; -fx-text-fill: white; -fx-cursor: hand;");

        dashboardBtn.setOnAction(e -> showDashboardContent());
        bookBtn.setOnAction(e -> showBookingForm());
        reservationsBtn.setOnAction(e -> showMyReservations());
        servicesBtn.setOnAction(e -> showServiceRequest());
        profileBtn.setOnAction(e -> showProfile());
        logoutBtn.setOnAction(e -> logout());

        sidebar.getChildren().addAll(
                menuLabel,
                new Separator(),
                dashboardBtn,
                bookBtn,
                reservationsBtn,
                servicesBtn,
                profileBtn,
                new Separator(),
                logoutBtn
        );

        return sidebar;
    }

    private Button createSidebarButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(160);
        button.setPrefHeight(40);
        button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #8a5a9a; -fx-text-fill: white; -fx-cursor: hand;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #9a6aaa; -fx-text-fill: white; -fx-cursor: hand;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-padding: 10; -fx-font-size: 12; -fx-background-color: #8a5a9a; -fx-text-fill: white; -fx-cursor: hand;"));
        return button;
    }

    private void showDashboardContent() {
        contentArea.getChildren().clear();

        VBox dashboardBox = new VBox(20);
        dashboardBox.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Welcome, Guest User!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        HBox infoBox = new HBox(20);
        infoBox.getChildren().addAll(
                createInfoCard("Current Reservation", "Room 101", "#2196F3"),
                createInfoCard("Check-out Date", "Dec 25, 2025", "#FF9800"),
                createInfoCard("Days Remaining", "4 days", "#4CAF50")
        );

        Label recentActivityLabel = new Label("Recent Activity");
        recentActivityLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        VBox activityBox = new VBox(10);
        activityBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 15; -fx-background-color: white;");
        activityBox.getChildren().addAll(
                createActivityItem("Checked-in to Room 101 on Dec 21, 2025"),
                createActivityItem("Ordered room service on Dec 21, 2025"),
                createActivityItem("Reservation created on Dec 15, 2025")
        );

        dashboardBox.getChildren().addAll(welcomeLabel, infoBox, recentActivityLabel, activityBox);
        contentArea.getChildren().add(dashboardBox);
    }

    private VBox createInfoCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: " + color + "; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        card.setPrefWidth(250);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", 12));
        titleLabel.setTextFill(Color.web("#666666"));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        valueLabel.setTextFill(Color.web(color));

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private HBox createActivityItem(String text) {
        HBox item = new HBox(10);
        item.setPadding(new Insets(10));
        item.setStyle("-fx-border-color: #eeeeee; -fx-border-radius: 3;");
        item.setAlignment(Pos.CENTER_LEFT);

        Label dotLabel = new Label("●");
        dotLabel.setFont(Font.font("Arial", 12));
        dotLabel.setTextFill(Color.web("#2196F3"));

        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("Arial", 11));

        item.getChildren().addAll(dotLabel, textLabel);
        return item;
    }

    private void showBookingForm() {
        contentArea.getChildren().clear();

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        formBox.setPrefWidth(600);

        Label titleLabel = new Label("Book a Room");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label checkInLabel = new Label("Check-in Date:");
        DatePicker checkInDate = new DatePicker();

        Label checkOutLabel = new Label("Check-out Date:");
        DatePicker checkOutDate = new DatePicker();

        Label roomTypeLabel = new Label("Room Type:");
        ComboBox<String> roomTypeCombo = new ComboBox<>();
        roomTypeCombo.getItems().addAll("Single Room", "Double Room", "Suite", "Deluxe Suite");

        Label guestsLabel = new Label("Number of Guests:");
        Spinner<Integer> guestsSpinner = new Spinner<>(1, 6, 1);

        Label priceLabel = new Label("Total Price: $0");
        priceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        priceLabel.setTextFill(Color.web("#4CAF50"));

        Button bookBtn = new Button("Book Now");
        bookBtn.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: #4CAF50; -fx-text-fill: white;");

        Label successLabel = new Label();
        successLabel.setTextFill(Color.GREEN);
        successLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        bookBtn.setOnAction(e -> {
            if (checkInDate.getValue() != null && checkOutDate.getValue() != null && roomTypeCombo.getValue() != null) {
                successLabel.setText("✓ Booking successful! Confirmation has been sent to your email.");
            }
        });

        formBox.getChildren().addAll(
                titleLabel,
                checkInLabel, checkInDate,
                checkOutLabel, checkOutDate,
                roomTypeLabel, roomTypeCombo,
                guestsLabel, guestsSpinner,
                priceLabel,
                bookBtn,
                successLabel
        );

        contentArea.getChildren().add(formBox);
    }

    private void showMyReservations() {
        contentArea.getChildren().clear();

        VBox resBox = new VBox(15);
        resBox.setPadding(new Insets(20));

        Label titleLabel = new Label("My Reservations");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TableView<MyReservationRecord> table = new TableView<>();

        TableColumn<MyReservationRecord, String> resIdCol = new TableColumn<>("Reservation ID");
        resIdCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().resId));
        resIdCol.setPrefWidth(120);

        TableColumn<MyReservationRecord, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().room));
        roomCol.setPrefWidth(100);

        TableColumn<MyReservationRecord, String> checkInCol = new TableColumn<>("Check-in");
        checkInCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().checkIn));
        checkInCol.setPrefWidth(120);

        TableColumn<MyReservationRecord, String> checkOutCol = new TableColumn<>("Check-out");
        checkOutCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().checkOut));
        checkOutCol.setPrefWidth(120);

        TableColumn<MyReservationRecord, String> priceCol = new TableColumn<>("Total Price");
        priceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().price));
        priceCol.setPrefWidth(100);

        TableColumn<MyReservationRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().status));
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(resIdCol, roomCol, checkInCol, checkOutCol, priceCol, statusCol);
        table.setPrefHeight(400);

        table.getItems().addAll(
                new MyReservationRecord("RES001", "101", "2025-12-21", "2025-12-25", "$480", "CHECKED_IN")
        );

        resBox.getChildren().addAll(titleLabel, table);
        contentArea.getChildren().add(resBox);
    }

    private void showServiceRequest() {
        contentArea.getChildren().clear();

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        formBox.setPrefWidth(500);

        Label titleLabel = new Label("Request Additional Service");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label serviceLabel = new Label("Service Type:");
        ComboBox<String> serviceCombo = new ComboBox<>();
        serviceCombo.getItems().addAll("Room Service", "Laundry", "Spa", "Concierge", "Transportation");

        Label detailsLabel = new Label("Details:");
        TextArea detailsArea = new TextArea();
        detailsArea.setPrefRowCount(5);
        detailsArea.setWrapText(true);
        detailsArea.setPromptText("Enter service details or special requests");

        Button requestBtn = new Button("Submit Request");
        requestBtn.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: #2196F3; -fx-text-fill: white;");

        Label successLabel = new Label();
        successLabel.setTextFill(Color.GREEN);
        successLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        requestBtn.setOnAction(e -> {
            if (serviceCombo.getValue() != null && !detailsArea.getText().isEmpty()) {
                successLabel.setText("✓ Service request submitted. Staff will contact you shortly.");
                detailsArea.clear();
            }
        });

        formBox.getChildren().addAll(
                titleLabel,
                serviceLabel, serviceCombo,
                detailsLabel, detailsArea,
                requestBtn,
                successLabel
        );

        contentArea.getChildren().add(formBox);
    }

    private void showProfile() {
        contentArea.getChildren().clear();

        VBox profileBox = new VBox(15);
        profileBox.setPadding(new Insets(20));
        profileBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        profileBox.setPrefWidth(600);

        Label titleLabel = new Label("My Profile");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label nameLabel = new Label("Full Name:");
        TextField nameField = new TextField("Guest User");
        nameField.setEditable(false);

        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField("guest@hotel.com");
        emailField.setEditable(false);

        Label phoneLabel = new Label("Phone:");
        TextField phoneField = new TextField("5555555555");
        phoneField.setEditable(false);

        Label memberSinceLabel = new Label("Member Since:");
        TextField memberSinceField = new TextField("Dec 15, 2024");
        memberSinceField.setEditable(false);

        Label loyaltyLabel = new Label("Loyalty Points:");
        TextField loyaltyField = new TextField("2,450");
        loyaltyField.setEditable(false);

        Button editBtn = new Button("Edit Profile");
        editBtn.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: #FF9800; -fx-text-fill: white;");

        profileBox.getChildren().addAll(
                titleLabel,
                nameLabel, nameField,
                emailLabel, emailField,
                phoneLabel, phoneField,
                memberSinceLabel, memberSinceField,
                loyaltyLabel, loyaltyField,
                editBtn
        );

        contentArea.getChildren().add(profileBox);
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

    public static class MyReservationRecord {
        public String resId, room, checkIn, checkOut, price, status;

        public MyReservationRecord(String resId, String room, String checkIn, String checkOut, String price, String status) {
            this.resId = resId;
            this.room = room;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.price = price;
            this.status = status;
        }
    }
}
