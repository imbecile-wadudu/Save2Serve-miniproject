import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class OrderManagementSystem implements Serializable {
    private DataStore dataStore;
    
    public OrderManagementSystem(DataStore dataStore) {
        this.dataStore = dataStore;
    }
    
    public void addOrder(Order order) {
        dataStore.getAllOrders().add(order);
    }
    
    public List<Order> getOrdersForCollector(Collector collector) {
        List<Order> collectorOrders = new ArrayList<>();
        for (Order order : dataStore.getAllOrders()) {
            if (order.getCollector().getUsername().equals(collector.getUsername())) {
                collectorOrders.add(order);
            }
        }
        return collectorOrders;
    }
    
    public List<Order> getOrdersForProvider(Provider provider) {
        List<Order> providerOrders = new ArrayList<>();
        for (Order order : dataStore.getAllOrders()) {
            if (order.getTargetProvider().getUsername().equals(provider.getUsername())) {
                providerOrders.add(order);
            }
        }
        return providerOrders;
    }

    public List<Order> getPendingRequestsForProvider(Provider provider) {
        List<Order> providerRequests = new ArrayList<>();
        for (Order order : dataStore.getAllOrders()) {
            if (order.getTargetProvider().getUsername().equals(provider.getUsername()) && order.getStatus().equals("Pending")) {
                providerRequests.add(order);
            }
        }
        return providerRequests;
    }

    public Order getPendingOrderByIndex(Provider provider, int index) {
        List<Order> pending = getPendingRequestsForProvider(provider);
        if (index >= 0 && index < pending.size()) {
            return pending.get(index);
        }
        return null;
    }
}