package resto;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

public class RestoController {
    @FXML private javafx.scene.layout.HBox mainBox;
    @FXML private AnchorPane si_loginForm;
    @FXML private AnchorPane si_leftRegister;

    @FXML private Button regAlreadyBtn;
    @FXML private Button loginDontBtn;

    @FXML private TextField si_username;
    @FXML private PasswordField si_password;
    @FXML private Button si_loginBtn;
    @FXML private Hyperlink si_forgotPass;

    @FXML private TextField si_leftUser;
    @FXML private PasswordField si_leftPass;
    @FXML private ComboBox<String> si_leftQues;
    @FXML private TextField si_leftAns;
    @FXML private Button si_leftSign;

    private final String[] questionList = new String[]{
            "What is your favorite food?",
            "What is your favorite color?",
            "What is your favorite pet?"
    };

    private boolean isLoginShowing = false;

    @FXML
    private void initialize() {
        reqQuestionList();
        loginDontBtn.setOnAction(e -> swapToRegisterLeft());
        regAlreadyBtn.setOnAction(e -> swapToLoginLeft());
        si_loginBtn.setOnAction(e -> handleLogin());
        si_leftSign.setOnAction(e -> handleRegister());
    }

    private void reqQuestionList() {
        ObservableList<String> listData = FXCollections.observableArrayList(questionList);
        si_leftQues.setItems(listData);
    }

    private void clearAllFields() {
        si_username.clear();
        si_password.clear();
        si_leftUser.clear();
        si_leftPass.clear();
        si_leftAns.clear();
        if (si_leftQues.getSelectionModel() != null) {
            si_leftQues.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void swapToLoginLeft() {
        if (isLoginShowing) return;
        clearAllFields();
        double w = mainBox.getWidth() / 2.0;
        TranslateTransition tLogin = new TranslateTransition(Duration.millis(700), si_loginForm);
        TranslateTransition tReg = new TranslateTransition(Duration.millis(700), si_leftRegister);
        tLogin.setInterpolator(Interpolator.EASE_BOTH);
        tReg.setInterpolator(Interpolator.EASE_BOTH);
        tLogin.setToX(-w);
        tReg.setToX(w);
        tReg.setOnFinished(e -> {
            si_loginForm.setTranslateX(0);
            si_leftRegister.setTranslateX(0);
            mainBox.getChildren().setAll(si_loginForm, si_leftRegister);
            isLoginShowing = true;
        });
        tLogin.play();
        tReg.play();
    }

    @FXML
    private void swapToRegisterLeft() {
        if (!isLoginShowing) return;
        clearAllFields();
        double w = mainBox.getWidth() / 2.0;
        TranslateTransition tLogin = new TranslateTransition(Duration.millis(700), si_loginForm);
        TranslateTransition tReg = new TranslateTransition(Duration.millis(700), si_leftRegister);
        tLogin.setInterpolator(Interpolator.EASE_BOTH);
        tReg.setInterpolator(Interpolator.EASE_BOTH);
        tLogin.setToX(w);
        tReg.setToX(-w);
        tReg.setOnFinished(e -> {
            si_loginForm.setTranslateX(0);
            si_leftRegister.setTranslateX(0);
            mainBox.getChildren().setAll(si_leftRegister, si_loginForm);
            isLoginShowing = false;
        });
        tLogin.play();
        tReg.play();
    }

    private void handleLogin() {
        UserService.AuthResult res = UserService.login(si_username.getText(), si_password.getText());
        if (res.success) {
            Navigator.showDashboard(si_loginForm.getScene().getWindow(), res.admin, res.username);
        }
    }

    private void handleRegister() {
        boolean ok = UserService.register(si_leftUser.getText(), si_leftPass.getText());
        if (ok) {
            Navigator.showDashboard(si_leftRegister.getScene().getWindow(), false, si_leftUser.getText());
        }
    }
}