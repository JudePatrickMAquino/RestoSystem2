package resto;

import javafx.application.Application;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class RestoApp extends Application {

    private AnchorPane leftPane;
    private AnchorPane registerForm;
    private AnchorPane loginForm;

    private Button btnCreate;
    private Button btnAlready;
    private Button btnLogin;
    private Button btnSignUp;

    private TextField regUser;
    private PasswordField regPass;
    private ComboBox<String> regQues;
    private TextField regAns;

    private TextField loginUser;
    private PasswordField loginPass;
    private Hyperlink forgotPass;

    private boolean isLoginShowing = false;

    private final String[] questionList = {
        "What is your favorite food?",
        "What is your favorite color?",
        "What is your favorite pet?"
    };

    @Override
    public void start(Stage stage) {
        registerForm = new AnchorPane();
        registerForm.setPrefSize(300, 415);

        regUser = new TextField();
        regUser.setLayoutX(25); regUser.setLayoutY(129);
        regUser.setPromptText("Username");

        regPass = new PasswordField();
        regPass.setLayoutX(25); regPass.setLayoutY(165);
        regPass.setPromptText("Password");

        regQues = new ComboBox<>();
        regQues.setLayoutX(25); regQues.setLayoutY(204);
        regQues.setPromptText("Questions");
        regQues.setItems(FXCollections.observableArrayList(questionList));

        regAns = new TextField();
        regAns.setLayoutX(25); regAns.setLayoutY(237);
        regAns.setPromptText("Answer");

        btnSignUp = new Button("Sign Up");
        btnSignUp.setLayoutX(33); btnSignUp.setLayoutY(306);
        btnSignUp.setPrefSize(220, 40);

        registerForm.getChildren().addAll(regUser, regPass, regQues, regAns, btnSignUp);

        loginForm = new AnchorPane();
        loginForm.setPrefSize(600, 415);

        loginUser = new TextField();
        loginUser.setLayoutX(340); loginUser.setLayoutY(164);
        loginUser.setPromptText("Username");

        loginPass = new PasswordField();
        loginPass.setLayoutX(340); loginPass.setLayoutY(200);
        loginPass.setPromptText("Password");

        forgotPass = new Hyperlink("Forgot Password?");
        forgotPass.setLayoutX(340); forgotPass.setLayoutY(235);

        btnLogin = new Button("Login");
        btnLogin.setLayoutX(340); btnLogin.setLayoutY(292);
        btnLogin.setPrefSize(220, 40);

        loginForm.getChildren().addAll(loginUser, loginPass, forgotPass, btnLogin);

        leftPane = new AnchorPane();
        leftPane.setPrefSize(300, 415);

        btnCreate = new Button("Create new Account");
        btnCreate.setLayoutX(25); btnCreate.setLayoutY(302);
        btnCreate.setPrefSize(220, 40);

        btnAlready = new Button("Already have an Account");
        btnAlready.setLayoutX(25); btnAlready.setLayoutY(302);
        btnAlready.setPrefSize(220, 40);
        btnAlready.setVisible(false);

        leftPane.getChildren().addAll(btnCreate, btnAlready);

        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(loginForm, registerForm, leftPane);

        btnCreate.setOnAction(e -> slideToLogin());
        btnAlready.setOnAction(e -> slideToRegister());

        Scene scene = new Scene(root, 600, 415);
        stage.setScene(scene);
        stage.setTitle("Resto Login/Register");
        stage.show();
    }

    private void clearAllFields() {
        loginUser.clear();
        loginPass.clear();
        regUser.clear();
        regPass.clear();
        regAns.clear();
        regQues.getSelectionModel().clearSelection();
    }

    private void slideToLogin() {
        if (isLoginShowing) return;
        clearAllFields();
        btnCreate.setVisible(false);
        btnAlready.setVisible(true);

        TranslateTransition slide = new TranslateTransition(Duration.millis(500), leftPane);
        slide.setToX(300);
        slide.play();

        isLoginShowing = true;
    }

    private void slideToRegister() {
        if (!isLoginShowing) return;
        clearAllFields();
        btnAlready.setVisible(false);
        btnCreate.setVisible(true);

        TranslateTransition slide = new TranslateTransition(Duration.millis(500), leftPane);
        slide.setToX(0);
        slide.play();

        isLoginShowing = false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}