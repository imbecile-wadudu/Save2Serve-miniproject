import java.util.HashMap;
import java.io.Serializable;

public class UserAuthenticationSystem implements Serializable {
    private DataStore dataStore;

    public UserAuthenticationSystem(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public boolean addUser(User user) {
        HashMap<String, User> userDatabase = dataStore.getUserDatabase();
        if (userDatabase.containsKey(user.getUsername())) {
            return false;
        }
        userDatabase.put(user.getUsername(), user);
        return true;
    }

    public User authenticate(String username, String password, String role) {
        HashMap<String, User> userDatabase = dataStore.getUserDatabase();
        User user = userDatabase.get(username);
        if (user != null && user.getPassword().equals(password)) {
            if (role.equals("collector") && user instanceof Collector) {
                return user;
            }
            if (role.equals("provider") && user instanceof Provider) {
                return user;
            }
        }
        return null;
    }
}