import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DataStore {
    private static final String DATA_FILE = "data.ser";

    private HashMap<String, User> userDatabase = new HashMap<>();
    private List<Provider> allProviders = new ArrayList<>();
    private List<Order> allOrders = new ArrayList<>();

    public DataStore() {
        loadAllData();
    }

    public HashMap<String, User> getUserDatabase() { return userDatabase; }
    public List<Provider> getAllProviders() { return allProviders; }
    public List<Order> getAllOrders() { return allOrders; }

    public void saveAllData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(userDatabase);
            oos.writeObject(allProviders);
            oos.writeObject(allOrders);
            System.out.println("STUB: Data successfully saved to " + DATA_FILE);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadAllData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
                userDatabase = (HashMap<String, User>) ois.readObject();
                allProviders = (List<Provider>) ois.readObject();
                allOrders = (List<Order>) ois.readObject();
                
                // *** NEW/MODIFIED CALL ***
                WastedItem.reInitializeNextId(allProviders);

                System.out.println("STUB: Data loaded successfully from " + DATA_FILE);
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading data. Initializing new data: " + e.getMessage());
                initializeNewData();
            }
        } else {
            System.out.println("STUB: Data file not found. Initializing new data.");
            initializeNewData();
        }
    }

    private void initializeNewData() {
        Collector collector1 = new Collector("collector1", "pass", "John Doe");
        Provider provider1 = new Provider("provider1", "pass", "Food Co.", "P001");
        Provider provider2 = new Provider("provider2", "pass", "Green Grocers", "P002");

        userDatabase.put(collector1.getUsername(), collector1);
        userDatabase.put(provider1.getUsername(), provider1);
        userDatabase.put(provider2.getUsername(), provider2);

        allProviders.add(provider1);
        allProviders.add(provider2);
    }
}