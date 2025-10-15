import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class WastedItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int nextId = 1000;
    private int id;
    private String itemName;
    private BigDecimal quantity;
    private String unit;
    private LocalDate dateAdded;

    public WastedItem(String itemName, BigDecimal quantity, String unit, LocalDate dateAdded) {
        this.id = nextId++; 
        this.itemName = itemName;
        this.quantity = quantity;
        this.unit = unit;
        this.dateAdded = dateAdded;
    }
    
    // *** NEW/MODIFIED METHOD ***
    public static void reInitializeNextId(List<Provider> providers) {
        int maxId = 999;
        for (Provider provider : providers) {
            for (WastedItem item : provider.getWastedItems()) {
                if (item.getId() > maxId) {
                    maxId = item.getId();
                }
            }
            // Check for max ID in existing orders to be extra safe, though it should be handled by provider items
        }
        nextId = maxId + 1;
        System.out.println("STUB: WastedItem.nextId reset to: " + nextId);
    }

    public int getId() { return id; }
    public String getItemName() { return itemName; }
    public BigDecimal getQuantity() { return quantity; }
    public String getUnit() { return unit; }

    @Override
    public String toString() {
        return "[" + id + "] " + itemName + " (" + quantity + " " + unit + ") on " + dateAdded;
    }
}