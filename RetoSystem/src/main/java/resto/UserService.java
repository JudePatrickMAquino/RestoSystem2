package resto;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class UserService {
    private static final Map<String, String> users = new HashMap<>();
    private static final Set<String> admins = new HashSet<>();
    private static final Map<String, Double> wallet = new HashMap<>();

    static {
        users.put("admin", "resto321");
        admins.add("admin");
        wallet.put("admin", 0.0);
    }

    public static boolean register(String username, String password) {
        if (username == null || password == null) return false;
        String key = username.trim().toLowerCase();
        if (users.containsKey(key)) return false;
        users.put(key, password);
        wallet.put(key, 0.0);
        return true;
    }

    public static AuthResult login(String username, String password) {
        String key = username == null ? "" : username.trim().toLowerCase();
        String pw = users.get(key);
        if (pw != null && pw.equals(password)) {
            return new AuthResult(true, admins.contains(key), key);
        }
        return new AuthResult(false, false, username);
    }

    public static void creditWallet(String username, double amount) {
        String key = username.trim().toLowerCase();
        wallet.put(key, wallet.getOrDefault(key, 0.0) + amount);
    }

    public static void debitWallet(String username, double amount) {
        String key = username.trim().toLowerCase();
        wallet.put(key, wallet.getOrDefault(key, 0.0) - amount);
    }

    public static double getWallet(String username) {
        String key = username.trim().toLowerCase();
        return wallet.getOrDefault(key, 0.0);
    }

    public static class AuthResult {
        public final boolean success;
        public final boolean admin;
        public final String username;
        public AuthResult(boolean success, boolean admin, String username) {
            this.success = success;
            this.admin = admin;
            this.username = username;
        }
    }
}