package resto;

import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarketplaceService {
    private static final List<MarketplaceItem> items = new ArrayList<>();
    private static final Map<String, Double> pending = new HashMap<>();
    private static final Map<String, List<MarketplaceItem>> drafts = new HashMap<>();
    private static final Map<String, List<String>> purchaseHistory = new HashMap<>();
    private static final Map<String, List<String>> sellingHistory = new HashMap<>();

    public static MarketplaceItem addDraft(String seller, String name, double price, Image image) {
        MarketplaceItem it = new MarketplaceItem(seller, name, price, image, 1);
        drafts.computeIfAbsent(seller.toLowerCase(), k -> new ArrayList<>()).add(it);
        return it;
    }

    public static void register(String seller, MarketplaceItem it) {
        String key = seller.toLowerCase();
        List<MarketplaceItem> ds = drafts.getOrDefault(key, Collections.emptyList());
        ds.remove(it);
        it.registered = true;
        items.add(it);
    }

    public static List<MarketplaceItem> listForBuy(String buyer) {
        List<MarketplaceItem> out = new ArrayList<>();
        for (MarketplaceItem it : items) {
            if (it.quantity > 0 && it.registered && !it.sold) out.add(it);
        }
        return out;
    }

    public static List<MarketplaceItem> listForSeller(String seller) {
        List<MarketplaceItem> out = new ArrayList<>();
        for (MarketplaceItem it : drafts.getOrDefault(seller.toLowerCase(), Collections.emptyList())) { out.add(it); }
        for (MarketplaceItem it : items) { if (it.seller.equalsIgnoreCase(seller)) out.add(it); }
        return out;
    }

    public static void sell(String buyer, List<CartItem> cart) {
        for (CartItem c : cart) {
            int remaining = c.quantity;
            for (MarketplaceItem it : items) {
                if (remaining == 0) break;
                if (it.quantity > 0 && it.registered && !it.sold && it.name.equals(c.name)) {
                    it.quantity -= 1;
                    remaining -= 1;
                    if (it.quantity == 0) it.sold = true;
                    double cur = pending.getOrDefault(it.seller, 0.0);
                    pending.put(it.seller, cur + it.price);
                    String sdesc = it.name + " x1 • ₱" + String.format("%.2f", it.price) + " → buyer " + buyer;
                    sellingHistory.computeIfAbsent(it.seller.toLowerCase(), k -> new ArrayList<>()).add(sdesc);
                    String pdesc = it.name + " x1 • ₱" + String.format("%.2f", it.price) + " from " + it.seller;
                    purchaseHistory.computeIfAbsent(buyer.toLowerCase(), k -> new ArrayList<>()).add(pdesc);
                }
            }
        }
    }

    public static double collect(String seller) {
        double amt = pending.getOrDefault(seller, 0.0);
        if (amt > 0) {
            pending.put(seller, 0.0);
            UserService.creditWallet(seller, amt);
            items.removeIf(it -> it.seller.equalsIgnoreCase(seller) && it.sold);
        }
        return amt;
    }

    public static List<String> getPurchaseHistory(String user) {
        return new ArrayList<>(purchaseHistory.getOrDefault(user.toLowerCase(), Collections.emptyList()));
    }

    public static List<String> getSellingHistory(String user) {
        return new ArrayList<>(sellingHistory.getOrDefault(user.toLowerCase(), Collections.emptyList()));
    }
}