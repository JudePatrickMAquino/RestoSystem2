package resto;

import javafx.scene.image.Image;

public class Product {
    public final String name;
    public double price;
    public final Image image;
    public Product(String name, double price, Image image) {
        this.name = name;
        this.price = price;
        this.image = image;
    }
}