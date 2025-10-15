import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class newfoodapp {

    private static DataStore dataStore = new DataStore();
    private static UserAuthenticationSystem authSystem = new UserAuthenticationSystem(dataStore);
    private static OrderManagementSystem orderSystem = new OrderManagementSystem(dataStore);
    private static CollectorPortal collectorPortal;
    private static JFrame mainFrame;

    public static void main(String[] args) {
        // Initialize systems with the shared DataStore lists
        collectorPortal = new CollectorPortal(orderSystem, dataStore.getAllProviders());
        ProviderPortal.setAllProviders(dataStore.getAllProviders());

        // Ensure default users exist for testing
        if (authSystem.authenticate("testcollector", "password", "collector") == null) {
            authSystem.addUser(new Collector("testcollector", "password", "Test Collector"));
        }
        if (authSystem.authenticate("testprovider", "password", "provider") == null) {
            authSystem.addUser(new Provider("testprovider", "password", "Test Provider", "P999"));
            dataStore.getAllProviders().add((Provider)authSystem.authenticate("testprovider", "password", "provider"));
        }
        dataStore.saveAllData(); 
        
        // App starts with the Login Form
        showLoginForm();
    }

    public static void showLoginForm() {
        mainFrame = new JFrame("Food Waste Reduction System - Login (Data is Persistent!)");
        
        // Add window listener to save data on exit
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dataStore.saveAllData();
                System.exit(0);
            }
        });
        
        mainFrame.setSize(400, 300);
        mainFrame.setLayout(new GridLayout(6, 2));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();
        JLabel roleLabel = new JLabel("Role:");
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"Collector", "Provider"});

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        loginButton.addActionListener(e -> handleLogin(userField.getText().trim(),
                new String(passField.getPassword()), roleComboBox.getSelectedItem().toString().toLowerCase()));
        registerButton.addActionListener(e -> showRegistrationForm());

        // Add components to the frame
        mainFrame.add(userLabel);
        mainFrame.add(userField);
        mainFrame.add(passLabel);
        mainFrame.add(passField);
        mainFrame.add(roleLabel);
        mainFrame.add(roleComboBox);
        mainFrame.add(new JLabel("")); 
        mainFrame.add(loginButton);
        mainFrame.add(registerButton);
        mainFrame.setVisible(true);
    }

    private static void handleLogin(String username, String password, String role) {
        User user = authSystem.authenticate(username, password, role);
        if (user != null) {
            mainFrame.dispose();
            if (user instanceof Collector) {
                showCollectorMenu((Collector) user);
            } else if (user instanceof Provider) {
                showProviderMenu((Provider) user);
            }
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Login failed. Please try again.");
        }
    }

    private static void showRegistrationForm() {
        JFrame registrationFrame = new JFrame("Register User");
        registrationFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        registrationFrame.setSize(400, 300);
        registrationFrame.setLayout(new GridLayout(7, 2));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();
        JLabel roleLabel = new JLabel("Role:");
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"Collector", "Provider"});
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();
        JButton registerButton = new JButton("Create Account");

        registerButton.addActionListener(e -> handleRegistration(userField.getText().trim(),
                new String(passField.getPassword()), roleComboBox.getSelectedItem().toString().toLowerCase(),
                nameField.getText().trim(), registrationFrame));

        registrationFrame.add(userLabel);
        registrationFrame.add(userField);
        registrationFrame.add(passLabel);
        registrationFrame.add(passField);
        registrationFrame.add(roleLabel);
        registrationFrame.add(roleComboBox);
        registrationFrame.add(nameLabel);
        registrationFrame.add(nameField);
        registrationFrame.add(new JLabel("")); 
        registrationFrame.add(registerButton);

        registrationFrame.setVisible(true);
    }

    private static void handleRegistration(String username, String password, String role, String name,
            JFrame registrationFrame) {
        User newUser = null;
        if (role.equals("collector")) {
            newUser = new Collector(username, password, name);
        } else if (role.equals("provider")) {
            String providerId = JOptionPane.showInputDialog(registrationFrame, "Enter Provider ID (e.g., P003):");
            if (providerId == null || providerId.trim().isEmpty()) {
                JOptionPane.showMessageDialog(registrationFrame, "Provider ID cannot be empty.");
                return;
            }
            newUser = new Provider(username, password, name, providerId.trim());
        }

        if (newUser != null && authSystem.addUser(newUser)) {
            if (newUser instanceof Provider) {
                dataStore.getAllProviders().add((Provider)newUser);
            }
            JOptionPane.showMessageDialog(registrationFrame, "Account created successfully! Log in to continue.");
            registrationFrame.dispose();
            dataStore.saveAllData(); 
        } else {
            JOptionPane.showMessageDialog(registrationFrame, "Failed to create account. Username may already exist.");
        }
    }

    private static void showCollectorMenu(Collector collector) {
        JFrame collectorFrame = new JFrame("Collector Menu: " + collector.getName());
        collectorFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        collectorFrame.setSize(400, 400);
        collectorFrame.setLayout(new GridLayout(5, 1)); 

        JButton viewProvidersButton = new JButton("View Nearby Providers (Map)");
        JButton sendRequestButton = new JButton("Send Food Request");
        JButton viewOrdersButton = new JButton("Check My Orders");
        JButton checkWastedItemsButton = new JButton("Check All Wasted Items"); 
        JButton logoutButton = new JButton("Logout");

        // FIX: Launch the stable StaticMap GUI
        viewProvidersButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new StaticMap());
        });
        
        sendRequestButton.addActionListener(e -> sendFoodRequestGUI(collector));
        viewOrdersButton.addActionListener(e -> viewCollectorOrdersGUI(collector));
        checkWastedItemsButton.addActionListener(e -> {
            ProviderPortal providerPortal = new ProviderPortal(); 
            providerPortal.showAllWastedItemsPopup();
        });

        logoutButton.addActionListener(e -> {
            collectorFrame.dispose(); 
            showLoginForm(); 
        });

        collectorFrame.add(viewProvidersButton);
        collectorFrame.add(viewOrdersButton);
        collectorFrame.add(sendRequestButton);
        collectorFrame.add(checkWastedItemsButton); 
        collectorFrame.add(logoutButton);

        collectorFrame.setVisible(true); 
    }

    private static void showProviderMenu(Provider provider) {
        JFrame providerFrame = new JFrame("Provider Menu: " + provider.getName());
        providerFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        providerFrame.setSize(400, 450);
        providerFrame.setLayout(new GridLayout(6, 1));

        JButton viewItemsButton = new JButton("View Available Inventory");
        viewItemsButton.addActionListener(e -> ProviderPortal.showProviderItems(provider));

        JButton addItemButton = new JButton("Add Wasted Item");
        addItemButton.addActionListener(e -> addWastedItemGUI(provider));

        JButton deleteItemButton = new JButton("Delete/Remove Item"); 
        deleteItemButton.addActionListener(e -> deleteWastedItemGUI(provider));

        JButton viewRequestsButton = new JButton("View Pending Requests");
        viewRequestsButton.addActionListener(e -> viewPendingRequestsGUI(provider));

        JButton viewHistoryButton = new JButton("View All Order History"); 
        viewHistoryButton.addActionListener(e -> viewProviderHistoryGUI(provider));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            providerFrame.dispose();
            showLoginForm();
        });

        providerFrame.add(viewItemsButton);
        providerFrame.add(addItemButton);
        providerFrame.add(deleteItemButton); 
        providerFrame.add(viewRequestsButton);
        providerFrame.add(viewHistoryButton); 
        providerFrame.add(logoutButton);

        providerFrame.setVisible(true);
    }
    
    private static void deleteWastedItemGUI(Provider provider) {
        JFrame deleteFrame = new JFrame("Delete Wasted Item");
        deleteFrame.setSize(400, 300);
        deleteFrame.setLayout(new GridLayout(4, 1));
        
        JTextArea itemsArea = new JTextArea("Available Items:\n" + provider.getWastedItemsAsString());
        itemsArea.setEditable(false);
        
        JTextField idField = new JTextField("Enter Item ID to delete (e.g., 1000)");
        JButton deleteButton = new JButton("Delete Item");

        deleteButton.addActionListener(e -> {
            try {
                int itemId = Integer.parseInt(idField.getText().trim());
                if (provider.removeItemById(itemId)) {
                    JOptionPane.showMessageDialog(deleteFrame, "Item ID " + itemId + " successfully deleted from inventory.");
                    dataStore.saveAllData(); 
                    deleteFrame.dispose();
                } else {
                    JOptionPane.showMessageDialog(deleteFrame, "Item ID " + itemId + " not found or could not be deleted.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(deleteFrame, "Please enter a valid number for the Item ID.");
            }
        });

        deleteFrame.add(new JScrollPane(itemsArea));
        deleteFrame.add(idField);
        deleteFrame.add(deleteButton);
        deleteFrame.setVisible(true);
    }

    private static void sendFoodRequestGUI(Collector collector) {
        JFrame requestFrame = new JFrame("Send Food Request");
        requestFrame.setSize(450, 400); 
        requestFrame.setLayout(new GridLayout(4, 1));

        JTextArea providersArea = new JTextArea();
        providersArea.setEditable(false);
        providersArea.append("1. Check All Wasted Items for Item IDs.\n");
        providersArea.append("2. Enter Provider ID and Item ID below.\n\n");
        for (Provider provider : collectorPortal.getProviders()) {
            providersArea.append("Provider: " + provider.getName() + " (ID: " + provider.getId() + ")\n");
        }

        JTextField providerIdField = new JTextField("Enter Provider ID (e.g., P001)");
        JTextField itemIdField = new JTextField("Enter Item ID (e.g., 1000)"); 
        JButton sendRequestButton = new JButton("Send Request");

        sendRequestButton.addActionListener(e -> {
            try {
                int itemId = Integer.parseInt(itemIdField.getText().trim());
                handleSendRequest(providerIdField.getText().trim(), itemId, collector, requestFrame);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(requestFrame, "Please enter a valid number for the Item ID.");
            }
        });

        requestFrame.add(new JScrollPane(providersArea));
        requestFrame.add(providerIdField);
        requestFrame.add(itemIdField); 
        requestFrame.add(sendRequestButton);

        requestFrame.setVisible(true);
    }

    private static void handleSendRequest(String providerId, int itemId, Collector collector, JFrame requestFrame) {
        boolean success = collectorPortal.requestItem(providerId, itemId, collector); 
        if (success) {
            JOptionPane.showMessageDialog(requestFrame, "Food request sent! Check My Orders for status.");
            dataStore.saveAllData(); 
        } else {
            JOptionPane.showMessageDialog(requestFrame, "Failed to send request. Check Provider/Item ID.");
        }
    }

    private static void viewCollectorOrdersGUI(Collector collector) {
        JFrame ordersFrame = new JFrame("My Orders");
        ordersFrame.setSize(400, 300);

        JTextArea ordersArea = new JTextArea();
        List<Order> orders = orderSystem.getOrdersForCollector(collector);

        if (orders.isEmpty()) {
            ordersArea.append("You have no past or pending orders.");
        } else {
            ordersArea.append("--- Your Orders ---\n");
            for (Order order : orders) {
                ordersArea.append(order.toString() + "\n");
            }
        }
        
        ordersFrame.add(new JScrollPane(ordersArea));
        ordersFrame.setVisible(true);
    }
    
    private static void viewProviderHistoryGUI(Provider provider) {
        JFrame ordersFrame = new JFrame("All Order History for " + provider.getName());
        ordersFrame.setSize(500, 400);

        JTextArea ordersArea = new JTextArea();
        List<Order> orders = orderSystem.getOrdersForProvider(provider);

        if (orders.isEmpty()) {
            ordersArea.append("You have no order history.");
        } else {
            ordersArea.append("--- ALL Orders (Pending, Accepted, Rejected) ---\n");
            for (Order order : orders) {
                ordersArea.append(order.toString() + "\n");
            }
        }
        
        ordersFrame.add(new JScrollPane(ordersArea));
        ordersFrame.setVisible(true);
    }

    private static void addWastedItemGUI(Provider provider) {
        JFrame addItemFrame = new JFrame("Add Wasted Item");
        addItemFrame.setSize(400, 300);
        addItemFrame.setLayout(new GridLayout(5, 2));

        JLabel itemNameLabel = new JLabel("Item Name:");
        JTextField itemNameField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity (number):");
        JTextField quantityField = new JTextField();
        JLabel unitLabel = new JLabel("Unit (e.g., kgs, loaves):");
        JTextField unitField = new JTextField(); 
        JButton addButton = new JButton("Add Wasted Item");

        addButton.addActionListener(e -> {
            try {
                String itemName = itemNameField.getText().trim();
                double quantity = Double.parseDouble(quantityField.getText().trim()); 
                String unit = unitField.getText().trim(); 

                BigDecimal quantityBigDecimal = BigDecimal.valueOf(quantity);

                WastedItem item = new WastedItem(itemName, quantityBigDecimal, unit, LocalDate.now());
                
                provider.addWastedItem(item); 
                JOptionPane.showMessageDialog(addItemFrame, "Wasted item added! ID: " + item.getId());
                addItemFrame.dispose();
                dataStore.saveAllData(); 
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addItemFrame, "Invalid quantity. Please enter a valid number.");
            }
        });

        addItemFrame.add(itemNameLabel);
        addItemFrame.add(itemNameField);
        addItemFrame.add(quantityLabel);
        addItemFrame.add(quantityField);
        addItemFrame.add(unitLabel);
        addItemFrame.add(unitField); 
        addItemFrame.add(new JLabel("")); 
        addItemFrame.add(addButton);

        addItemFrame.setVisible(true);
    }

    private static void viewPendingRequestsGUI(Provider provider) {
        JFrame requestsFrame = new JFrame("Pending Requests");
        requestsFrame.setSize(500, 400);
        requestsFrame.setLayout(new GridLayout(4, 1)); 

        List<Order> requests = orderSystem.getPendingRequestsForProvider(provider);

        JTextArea requestsArea = new JTextArea();
        requestsArea.setEditable(false);
        if (requests.isEmpty()) {
            requestsArea.append("No pending requests.");
        } else {
            requestsArea.append("Requests List (Enter the number [ID] to Accept/Reject):\n\n");
            for (int i = 0; i < requests.size(); i++) {
                requestsArea.append("[" + i + "] " + requests.get(i).toString() + "\n");
            }
        }

        JTextField idField = new JTextField("Enter Request ID [0, 1, ...]");
        JButton acceptButton = new JButton("Accept Selected Request");
        JButton rejectButton = new JButton("Reject Selected Request");

        acceptButton.addActionListener(e -> handleRequestDecision(provider, idField.getText().trim(), "Accepted", requestsFrame));
        rejectButton.addActionListener(e -> handleRequestDecision(provider, idField.getText().trim(), "Rejected", requestsFrame));

        JPanel controlPanel = new JPanel(new GridLayout(1, 2));
        controlPanel.add(acceptButton);
        controlPanel.add(rejectButton);

        requestsFrame.add(new JScrollPane(requestsArea));
        requestsFrame.add(idField);
        requestsFrame.add(controlPanel);

        requestsFrame.setVisible(true);
    }
    
    private static void handleRequestDecision(Provider provider, String idText, String status, JFrame frame) {
        try {
            int index = Integer.parseInt(idText);
            Order order = orderSystem.getPendingOrderByIndex(provider, index);

            if (order != null) {
                if (status.equals("Accepted")) {
                    boolean removed = provider.removeItemById(order.getRequestedItemId());
                    if (removed) {
                        order.setStatus("Accepted (Item Collected)");
                        JOptionPane.showMessageDialog(frame, "Request [" + index + "] Accepted. Item removed from inventory.");
                    } else {
                        JOptionPane.showMessageDialog(frame, "ERROR: Item ID " + order.getRequestedItemId() + " not found in inventory. Cannot Accept.");
                        return;
                    }
                } else { 
                    order.setStatus(status);
                    JOptionPane.showMessageDialog(frame, "Request [" + index + "] successfully set to " + status + ".");
                }

                dataStore.saveAllData(); 
                frame.dispose();
                viewPendingRequestsGUI(provider);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Request ID or request is not pending.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid number for the Request ID.");
        }
    }
}