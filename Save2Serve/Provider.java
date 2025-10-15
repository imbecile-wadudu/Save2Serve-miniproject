import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator; 

public class Provider extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String providerId;
    private List<WastedItem> wastedItems = new ArrayList<>();

    public Provider(String username, String password, String name, String providerId) {
        super(username, password, name);
        this.providerId = providerId;
    }

    public String getId() { return providerId; }

    public void addWastedItem(WastedItem item) {
        wastedItems.add(item);
        System.out.println("STUB: " + item + " added to Provider " + getName());
    }
    
    public List<WastedItem> getWastedItems() {
        return wastedItems;
    }
    
    // *** NEW/MODIFIED METHOD ***
    public boolean removeItemById(int itemId) {
        Iterator<WastedItem> iterator = wastedItems.iterator();
        while (iterator.hasNext()) {
            WastedItem item = iterator.next();
            if (item.getId() == itemId) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
    
    public String getWastedItemsAsString() {
        if (wastedItems.isEmpty()) {
            return "No wasted items currently listed.";
        }
        StringBuilder sb = new StringBuilder();
        for (WastedItem item : wastedItems) {
            sb.append(item.toString()).append("\n");
        }
        return sb.toString();
    }
}