package resto;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navigator {
    public static void showDashboard(javafx.stage.Window win, boolean admin, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("Dashboard.fxml"));
            Parent root = loader.load();
            DashboardController c = loader.getController();
            c.init(admin, username);
            Stage s = (Stage) win;
            s.setScene(new Scene(root, 900, 600));
        } catch (Exception ignored) { }
    }

    public static void showLogin(javafx.stage.Window win) {
        try {
            Parent root = FXMLLoader.load(Navigator.class.getResource("Resto.fxml"));
            Stage s = (Stage) win;
            s.setScene(new Scene(root, 800, 415));
        } catch (Exception ignored) { }
    }
}