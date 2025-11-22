package resto;

import javafx.scene.image.Image;

public class MarketplaceItem {
    public final String seller;
    public final String name;
    public double price;
    public final Image image;
    public int quantity;
    public boolean registered;
    public boolean sold;
    public MarketplaceItem(String seller, String name, double price, Image image, int quantity) {
        this.seller = seller;
        this.name = name;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
        this.registered = false;
        this.sold = false;
    }
}