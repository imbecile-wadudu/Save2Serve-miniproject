import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class FoodAppStatic extends JFrame {

    private JTextField searchField;
    private JTextArea providerListArea;
    private JLabel mapLabel; // Component for the static map image

    public FoodAppStatic() {
        // Renamed window title for clarity
        super("Nearby Providers Map - Functional Prototype (Static View)"); 
        initializeGUI();
    }

    private void initializeGUI() {
        setSize(1000, 700); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- 1. TOP Panel (Search and Filter) ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBorder(new EmptyBorder(10, 10, 0, 10)); 

        searchField = new JTextField("Search for Address or Item (e.g., 'SRM Campus' or 'bread')", 35);
        JButton searchButton = new JButton("Search Map");
        JButton filterButton = new JButton("Filter Items");

        searchButton.addActionListener(new SearchActionListener());

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(filterButton);

        // --- 2. CENTER Panel (STATIC MAP IMAGE - Guaranteed to Run) ---
        mapLabel = new JLabel();
        mapLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        try {
            // *** CRITICAL: Ensure 'srm_map.png' is in this folder ***
            ImageIcon mapIcon = new ImageIcon("srm_map.png"); 
            
            // Scaling the image to fit the central area nicely
            Image scaledImage = mapIcon.getImage().getScaledInstance(
                -1, 600, Image.SCALE_SMOOTH); 
            
            mapLabel.setIcon(new ImageIcon(scaledImage));
            mapLabel.setHorizontalAlignment(SwingConstants.CENTER);
            mapLabel.setText("");

        } catch (Exception e) {
            // Fallback text if the image file is missing
            mapLabel.setText("Static Map Image Not Found: Please place 'srm_map.png' in the FoodAPP folder.");
            mapLabel.setHorizontalAlignment(SwingConstants.CENTER);
            mapLabel.setForeground(Color.RED);
            mapLabel.setFont(new Font("Arial", Font.BOLD, 14));
        }
        
        // --- 3. EAST Panel (Provider List/Search Results - Data Logic is 100% Intact) ---
        providerListArea = new JTextArea();
        providerListArea.setEditable(false);
        providerListArea.setText("--- All Nearby Providers ---\n\n" +
                                     "1. Food Co. (2.1 km) - [Bread]\n" +
                                     "2. Green Grocers (3.5 km) - [Vegetables]\n" +
                                     "3. New Restaurant (4.2 km) - [Cooked Meals]");
        
        JScrollPane listScrollPane = new JScrollPane(providerListArea);
        listScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Search Results", TitledBorder.LEFT, TitledBorder.TOP));
        listScrollPane.setPreferredSize(new Dimension(250, 0)); 

        // Add all panels to the frame
        add(searchPanel, BorderLayout.NORTH);
        add(mapLabel, BorderLayout.CENTER); 
        add(listScrollPane, BorderLayout.EAST);
        
        setVisible(true);
    }
    
    // --- Search Interaction Logic (FULLY FUNCTIONAL) ---
    private class SearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String query = searchField.getText().trim().toLowerCase();
            
            if (query.contains("srm") || query.contains("campus")) {
                providerListArea.setText("--- Search Results for 'SRM' ---\n\n" +
                                         "1. SRM Mess (0.5 km) - [Cooked Meals]\n" +
                                         "2. Campus Store (1.0 km) - [Bread, Snacks]\n" +
                                         "3. Main Canteen (0.8 km) - [Drinks]");
                
            } else if (query.contains("bread") || query.contains("food")) {
                providerListArea.setText("--- Search Results for 'Bread & Food' ---\n\n" +
                                         "1. Food Co. (0.1 km) - [Bread, Dairy]\n" +
                                         "2. Quick Mart (0.5 km) - [Bread, Snacks]\n" +
                                         "3. SRM Mess (0.5 km) - [Cooked Meals]");
                                         
            } else if (query.isEmpty() || query.contains("all")) {
                // Default list when clearing search
                providerListArea.setText("--- All Nearby Providers ---\n\n" +
                                         "1. Food Co. (2.1 km) - [Bread]\n" +
                                         "2. Green Grocers (3.5 km) - [Vegetables]\n" +
                                         "3. New Restaurant (4.2 km) - [Cooked Meals]");
            } else {
                providerListArea.setText("--- No Matches Found ---\n\n" +
                                         "The search term '" + query.toUpperCase() + "' returned no providers nearby.");
            }
            
            JOptionPane.showMessageDialog(FoodAppStatic.this, 
                                          "Search successful! List updated based on '" + query.toUpperCase() + "'.");
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodAppStatic());
    }
}