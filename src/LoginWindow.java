import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginWindow extends Application {

    private static Stage primaryStage;
    private User loggedInUser;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        showLoginScene();
        stage.setTitle("Hotel Management System");
        stage.setWidth(600);
        stage.setHeight(500);
        stage.show();
    }

    private void showLoginScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f0f0f0;");

        // Header
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #1e3a5f; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        Label titleLabel = new Label("HOTEL MANAGEMENT SYSTEM");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        header.getChildren().add(titleLabel);

        // Login Form
        VBox loginForm = createLoginForm();

        // Center with padding
        VBox centerBox = new VBox(20);
        centerBox.setPadding(new Insets(40));
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getChildren().add(loginForm);

        root.setTop(header);
        root.setCenter(centerBox);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
    }

    private VBox createLoginForm() {
        VBox formBox = new VBox(15);
        formBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 30; -fx-background-color: white;");
        formBox.setPrefWidth(350);
        formBox.setAlignment(Pos.TOP_CENTER);

        // Username
        Label userLabel = new Label("Username:");
        userLabel.setFont(Font.font("Arial", 12));
        TextField usernameField = new TextField();
        usernameField.setPrefHeight(40);
        usernameField.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        usernameField.setPromptText("Enter your username");

        // Password
        Label passLabel = new Label("Password:");
        passLabel.setFont(Font.font("Arial", 12));
        PasswordField passwordField = new PasswordField();
        passwordField.setPrefHeight(40);
        passwordField.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        passwordField.setPromptText("Enter your password");

        // Login Button
        Button loginButton = new Button("LOGIN");
        loginButton.setPrefWidth(150);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #1e3a5f; -fx-text-fill: white;");
        loginButton.setCursor(javafx.scene.Cursor.HAND);
        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #0f1f2f; -fx-text-fill: white;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #1e3a5f; -fx-text-fill: white;"));

        // Error Label
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setStyle("-fx-font-size: 11;");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                return;
            }

            loggedInUser = authenticateUser(username, password);
            if (loggedInUser != null) {
                showDashboard(loggedInUser);
            } else {
                errorLabel.setText("Invalid username or password.");
                passwordField.clear();
            }
        });

        formBox.getChildren().addAll(
                userLabel, usernameField,
                passLabel, passwordField,
                errorLabel,
                loginButton
        );

        return formBox;
    }

    private User authenticateUser(String username, String password) {
        // Demo authentication - in real system, query from User.allUsers
        if (username.equals("admin") && password.equals("admin123")) {
            return new User(1, "Admin User", "admin@hotel.com", "1234567890", "admin", "admin123", UserRole.Admin) {
                @Override
                public void displayInfo() {
                    System.out.println("Admin: " + this.name);
                }
            };
        } else if (username.equals("receptionist") && password.equals("rec123")) {
            return new Receptionist(2, "John Receptionist", "john@hotel.com", "9876543210", "receptionist", "rec123");
        } else if (username.equals("guest") && password.equals("guest123")) {
            return new Guest(3, "Guest User", "guest@hotel.com", "5555555555", "guest", "guest123");
        }
        return null;
    }

    private void showDashboard(User user) {
        if (user.getRole() == UserRole.Admin) new AdminDashboard().show(primaryStage);
        else if (user.getRole() == UserRole.Receptionist) {
            new ReceptionistDashboard().show(primaryStage);
        } else if (user.getRole() == UserRole.Guest) {
            new GuestDashboard().show(primaryStage);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
