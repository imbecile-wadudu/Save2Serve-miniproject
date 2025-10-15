import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ImageIcon;
import javax.swing.BoxLayout;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.io.File;

public class StaticMap extends JFrame {

    private static final String IMAGE_PATH = "srm_map.png"; 

    public StaticMap() {
        super("Nearby Providers Map - SRM Map Simulation (Stable)");
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 650); 
        setLayout(new BorderLayout());

        // 1. Top Panel for Search
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JTextField searchField = new JTextField("Search for Address or Item (e.g., 'SRM Campus' or 'bread')");
        JButton searchButton = new JButton("Search Map");
        JButton filterButton = new JButton("Filter Items");
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(searchButton);
        buttonPanel.add(filterButton);
        searchPanel.add(buttonPanel, BorderLayout.EAST);
        add(searchPanel, BorderLayout.NORTH);

        // 2. Create the Provider List Panel (EAST)
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Provider Search Results ---"));
        infoPanel.setPreferredSize(new Dimension(250, 600)); 

        infoPanel.add(new JLabel("1. Food Co. (2.1 km) - [Bread]"));
        infoPanel.add(new JLabel("2. Green Grocers (3.5 km) - [Vegetables]"));
        infoPanel.add(new JLabel("3. New Restaurant (4.2 km) - [Cooked Meals]"));
        infoPanel.add(new JLabel("4. Bakery Shop (1.5 km) - [Pastries]"));

        // 3. Load the Image onto the Custom Panel (CENTER)
        Image mapImage = null;
        try {
            mapImage = new ImageIcon(IMAGE_PATH).getImage();
            if (mapImage.getWidth(null) == -1) {
                mapImage = null; 
            }
        } catch (Exception e) {
            System.err.println("Map image loading error: " + e.getMessage());
        }

        final Image finalMapImage = mapImage; 
        
        // Custom Panel to Draw and Scale Image using "Zoom-to-Fill" (Max Scale)
        JPanel mapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (finalMapImage != null) {
                    int panelWidth = getWidth();
                    int panelHeight = getHeight();
                    int imageWidth = finalMapImage.getWidth(this);
                    int imageHeight = finalMapImage.getHeight(this);

                    if (imageWidth > 0 && imageHeight > 0) {
                        // Calculate scaling factor
                        double scaleX = (double) panelWidth / imageWidth;
                        double scaleY = (double) panelHeight / imageHeight;
                        
                        // *** KEY CHANGE: Use the LARGER scale factor (Zoom-to-Fill/Cover) ***
                        double scale = Math.max(scaleX, scaleY);

                        int newWidth = (int) (imageWidth * scale);
                        int newHeight = (int) (imageHeight * scale);
                        
                        // Center the image (it will be clipped by the borders)
                        int x = (panelWidth - newWidth) / 2;
                        int y = (panelHeight - newHeight) / 2;

                        // Draw the scaled image
                        g.drawImage(finalMapImage, x, y, newWidth, newHeight, this);
                    }
                } else {
                    g.setColor(Color.RED);
                    g.drawString("ERROR: Image 'srm_map.png' not found or failed to load.", 50, 50);
                }
            }
        };
        mapPanel.setBackground(Color.WHITE); 

        // 4. Assemble the Frame
        add(mapPanel, BorderLayout.CENTER); 
        add(new JScrollPane(infoPanel), BorderLayout.EAST); 
        
        setLocationRelativeTo(null); 
        setVisible(true);
    }
    
    public static void main(String[] args) {
        new StaticMap();
    }
}