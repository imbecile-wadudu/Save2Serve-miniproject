import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.io.Serializable;
import java.util.List;

public class ProviderPortal implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static List<Provider> allProviders; 

    public static void setAllProviders(List<Provider> providers) {
        allProviders = providers;
    }

    public void showAllWastedItemsPopup() {
        if (allProviders == null || allProviders.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No provider data available.");
            return;
        }

        JFrame itemsFrame = new JFrame("Available Wasted Items (All Providers)");
        itemsFrame.setSize(500, 400);
        
        JTextArea itemsArea = new JTextArea();
        itemsArea.setEditable(false);
        itemsArea.append("--- Items from All Providers ---\n\n");

        for (Provider provider : allProviders) {
            itemsArea.append("PROVIDER: " + provider.getName() + " (ID: " + provider.getId() + ")\n");
            itemsArea.append(provider.getWastedItemsAsString() + "\n");
        }
        
        itemsFrame.add(new JScrollPane(itemsArea));
        itemsFrame.setVisible(true);
    }
    
    public static void showProviderItems(Provider provider) {
        JFrame itemsFrame = new JFrame("Wasted Items - " + provider.getName());
        itemsFrame.setSize(500, 400);
        
        JTextArea itemsArea = new JTextArea(provider.getWastedItemsAsString());
        itemsArea.setEditable(false);
        
        itemsFrame.add(new JScrollPane(itemsArea));
        itemsFrame.setVisible(true);
    }
}