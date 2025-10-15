import java.util.List;
import java.io.Serializable;

public class CollectorPortal implements Serializable {
    private OrderManagementSystem orderSystem;
    private List<Provider> allProviders;

    public CollectorPortal(OrderManagementSystem orderSystem, List<Provider> providers) {
        this.orderSystem = orderSystem;
        this.allProviders = providers;
    }

    public List<Provider> getProviders() {
        return allProviders;
    }

    public boolean requestItem(String providerId, int itemId, Collector collector) {
        Provider targetProvider = null;
        for (Provider p : allProviders) {
            if (p.getId().equals(providerId)) {
                targetProvider = p;
                break;
            }
        }
        
        if (targetProvider != null) {
            Order newOrder = new Order(targetProvider, collector, itemId); 
            orderSystem.addOrder(newOrder); 
            return true; 
        }
        return false;
    }
}