package resto;

import javafx.scene.image.Image;

public class CartItem {
    public final String name;
    public final double price;
    public final Image image;
    public int quantity;
    public CartItem(String name, double price, Image image, int quantity) {
        this.name = name;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
    }
    public double total() { return price * quantity; }
}