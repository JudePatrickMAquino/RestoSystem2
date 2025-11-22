package resto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {
    @FXML private Label title;
    @FXML private TilePane productGrid;
    @FXML private TilePane marketGrid;
    @FXML private ListView<CartItem> cart;
    @FXML private Button addImageBtn;
    @FXML private Button removeSelectedBtn;
    @FXML private Button placeOrderBtn;
    @FXML private Button logoutBtn;
    @FXML private Button walletBtn;
    @FXML private Button registerViewBtn;
    @FXML private Button buyViewBtn;
    @FXML private Button collectBtn;
    @FXML private Button purchaseHistoryBtn;
    @FXML private Button sellingHistoryBtn;
    @FXML private Label totalLabel;
    @FXML private Label emptyCartLabel;
    @FXML private javafx.scene.control.TextField searchField;
    @FXML private javafx.scene.control.ScrollPane registerScroll;
    @FXML private javafx.scene.control.ScrollPane buyScroll;
    @FXML private javafx.scene.control.ScrollPane cartPane;

    private boolean admin;
    private String username;
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final List<StackPane> productCards = new ArrayList<>();
    private final List<StackPane> marketCards = new ArrayList<>();

    public void init(boolean admin, String username) {
        this.admin = admin;
        this.username = username;
        title.setText(admin ? "Admin Dashboard" : "Welcome, " + username);
        addImageBtn.setVisible(admin);
        removeSelectedBtn.setVisible(admin);
        cart.setItems(cartItems);
        cart.setCellFactory(lv -> new CartCell());
        updateEmptyCartUI();
        refreshRegister();
        refreshMarket();
        showRegisterView();
    }

    @FXML
    private void addImage() {
        if (!admin) return;
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(productGrid.getScene().getWindow());
        if (f != null) {
            Image image = new Image(f.toURI().toString(), 220, 140, true, true);
            String name = f.getName();
            double price = 99.0;
            MarketplaceService.addDraft(username, name, price, image);
            refreshRegister();
        }
    }

    private StackPane createRegisterCard(MarketplaceItem it) {
        ImageView iv = new ImageView(it.image);
        iv.getStyleClass().add("menu-image");
        Label title = new Label(it.name);
        title.getStyleClass().add("product-title");
        Label price = new Label(String.format("₱%.2f", it.price));
        price.getStyleClass().add("product-price");
        Button changePrice = new Button("Change Price");
        changePrice.getStyleClass().addAll("btn","btn-outline-dark");
        javafx.scene.control.CheckBox sel = new javafx.scene.control.CheckBox("Select");
        Button registerBtn = new Button("Register");
        registerBtn.getStyleClass().addAll("btn","btn-primary");
        Label status = new Label();
        VBox box;
        if (!it.registered) {
            box = new VBox(8, iv, title, price, new HBox(8, sel, changePrice, registerBtn));
        } else if (it.sold) {
            status.setText("Sold");
            box = new VBox(8, iv, title, price, status);
        } else {
            status.setText("Registered");
            box = new VBox(8, iv, title, price, status);
        }
        box.getStyleClass().add("product-card");
        StackPane wrap = new StackPane(box);
        wrap.getStyleClass().add("card-shadow");
        sel.selectedProperty().addListener((obs, oldV, newV) -> { wrap.setUserData(newV); updateSelectionEnabled(); });
        changePrice.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog(String.format("%.2f", it.price));
            d.setHeaderText("Set new price for " + it.name);
            d.setContentText("Price (₱):");
            d.showAndWait().ifPresent(s -> {
                try {
                    double np = Double.parseDouble(s);
                    if (np >= 0) {
                        it.price = np;
                        price.setText(String.format("₱%.2f", it.price));
                    }
                } catch (NumberFormatException ignored) { }
            });
        });
        registerBtn.setOnAction(e -> { MarketplaceService.register(username, it); refreshRegister(); refreshMarket(); });
        return wrap;
    }

    private StackPane createMarketCard(MarketplaceItem it) {
        ImageView iv = new ImageView(it.image);
        iv.getStyleClass().add("menu-image");
        Label title = new Label(it.name);
        title.getStyleClass().add("product-title");
        Label price = new Label(String.format("₱%.2f", it.price));
        price.getStyleClass().add("product-price");
        Button add = new Button("Add to Cart");
        add.getStyleClass().addAll("btn","btn-primary");
        VBox box = new VBox(8, iv, title, price, new HBox(8, add));
        box.getStyleClass().add("product-card");
        StackPane wrap = new StackPane(box);
        wrap.getStyleClass().add("card-shadow");
        add.setOnAction(e -> addToCart(new Product(it.name, it.price, it.image)));
        return wrap;
    }

    @FXML
    private void removeSelected() {
        if (!admin) return;
        List<StackPane> toRemove = new ArrayList<>();
        for (StackPane sp : productCards) {
            Object ud = sp.getUserData();
            if (ud instanceof Boolean && (Boolean) ud) {
                toRemove.add(sp);
            }
        }
        productCards.removeAll(toRemove);
        productGrid.getChildren().removeAll(toRemove);
        updateSelectionEnabled();
    }

    @FXML
    private void placeOrder() {
        if (!cartItems.isEmpty()) {
            double total = 0.0;
            for (CartItem it : cartItems) total += it.total();
            double bal = UserService.getWallet(username);
            if (bal < total) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                a.setHeaderText("Insufficient funds");
                a.setContentText("Wallet: ₱" + String.format("%.2f", bal) + "\nTotal: ₱" + String.format("%.2f", total));
                a.showAndWait();
                return;
            }
            UserService.debitWallet(username, total);
            MarketplaceService.sell(username, new ArrayList<>(cartItems));
            cartItems.clear();
            updateTotal();
            updateEmptyCartUI();
            refreshMarket();
            refreshRegister();
            updateWalletTitle();
        }
    }

    @FXML
    private void logout() {
        Navigator.showLogin(productGrid.getScene().getWindow());
    }

    @FXML
    private void searchProducts() { }

    private void addToCart(Product p) {
        CartItem item = new CartItem(p.name, p.price, p.image, 1);
        cartItems.add(item);
        updateTotal();
        updateEmptyCartUI();
    }

    private void updateEmptyCartUI() {
        emptyCartLabel.setVisible(cartItems.isEmpty());
    }

    private void updateTotal() {
        double total = 0.0;
        for (CartItem it : cartItems) total += it.total();
        totalLabel.setText(String.format("₱%.2f", total));
    }

    private void updateSelectionEnabled() {
        boolean anySelected = false;
        for (StackPane sp : productCards) {
            Object ud = sp.getUserData();
            if (ud instanceof Boolean && (Boolean) ud) { anySelected = true; break; }
        }
        removeSelectedBtn.setDisable(!anySelected);
    }

    @FXML
    private void showRegisterView() {
        registerScroll.setVisible(true);
        buyScroll.setVisible(false);
        cartPane.setVisible(false);
        addImageBtn.setVisible(true);
        removeSelectedBtn.setVisible(true);
        collectBtn.setVisible(true);
        refreshRegister();
    }

    @FXML
    private void showBuyView() {
        registerScroll.setVisible(false);
        buyScroll.setVisible(true);
        cartPane.setVisible(true);
        addImageBtn.setVisible(false);
        removeSelectedBtn.setVisible(false);
        collectBtn.setVisible(false);
    }

    @FXML
    private void collectEarnings() {
        double amt = MarketplaceService.collect(username);
        updateWalletTitle();
        refreshRegister();
    }

    @FXML
    private void showWallet() {
        double bal = UserService.getWallet(username);
        javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        a.setHeaderText("Wallet Balance");
        a.setContentText(String.format("₱%.2f", bal));
        a.showAndWait();
    }

    @FXML
    private void showPurchaseHistory() {
        java.util.List<String> list = MarketplaceService.getPurchaseHistory(username);
        StringBuilder sb = new StringBuilder();
        for (String s : list) { sb.append("• ").append(s).append("\n"); }
        javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        a.setHeaderText("Purchase History");
        a.setContentText(sb.length() == 0 ? "No purchases yet." : sb.toString());
        a.showAndWait();
    }

    @FXML
    private void showSellingHistory() {
        java.util.List<String> list = MarketplaceService.getSellingHistory(username);
        StringBuilder sb = new StringBuilder();
        for (String s : list) { sb.append("• ").append(s).append("\n"); }
        javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        a.setHeaderText("Selling History");
        a.setContentText(sb.length() == 0 ? "No sales yet." : sb.toString());
        a.showAndWait();
    }

    private void refreshMarket() {
        marketCards.clear();
        marketGrid.getChildren().clear();
        for (MarketplaceItem it : MarketplaceService.listForBuy(username)) {
            StackPane card = createMarketCard(it);
            marketCards.add(card);
            marketGrid.getChildren().add(card);
        }
    }

    private void refreshRegister() {
        productCards.clear();
        productGrid.getChildren().clear();
        for (MarketplaceItem it : MarketplaceService.listForSeller(username)) {
            StackPane card = createRegisterCard(it);
            productCards.add(card);
            productGrid.getChildren().add(card);
        }
        updateSelectionEnabled();
    }

    private void updateWalletTitle() {
        title.setText(admin ? "Admin Dashboard" : "Welcome, " + username + " • ₱" + String.format("%.2f", UserService.getWallet(username)));
    }

    private class CartCell extends ListCell<CartItem> {
        private final ImageView iv = new ImageView();
        private final Label name = new Label();
        private final Label price = new Label();
        private final Spinner<Integer> qty = new Spinner<>();
        private final Button remove = new Button("Cancel");
        private final HBox box = new HBox(8, iv, new VBox(2, name, price), qty, remove);
        CartCell() {
            qty.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));
            remove.getStyleClass().addAll("btn","btn-danger");
            box.getStyleClass().add("cart-row");
            iv.setFitWidth(40);
            iv.setFitHeight(40);
            qty.valueProperty().addListener((o, a, b) -> {
                CartItem it = getItem();
                if (it != null) { it.quantity = b; updateTotal(); }
            });
            remove.setOnAction(e -> {
                CartItem it = getItem();
                if (it != null) { cartItems.remove(it); updateTotal(); updateEmptyCartUI(); }
            });
        }
        @Override protected void updateItem(CartItem it, boolean empty) {
            super.updateItem(it, empty);
            if (empty || it == null) { setGraphic(null); }
            else {
                iv.setImage(it.image);
                name.setText(it.name);
                price.setText(String.format("₱%.2f", it.price));
                qty.getValueFactory().setValue(it.quantity);
                setGraphic(box);
            }
        }
    }
}