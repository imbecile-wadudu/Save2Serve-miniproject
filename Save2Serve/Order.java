import java.io.Serializable;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private Provider targetProvider;
    private Collector collector;
    private String status;
    private int requestedItemId;

    public Order(Provider targetProvider, Collector collector, int requestedItemId) {
        this.targetProvider = targetProvider;
        this.collector = collector;
        this.status = "Pending";
        this.requestedItemId = requestedItemId;
    }
    
    public Provider getTargetProvider() { return targetProvider; }
    public Collector getCollector() { return collector; }
    public String getStatus() { return status; }
    public int getRequestedItemId() { return requestedItemId; }

    public void setStatus(String newStatus) {
        this.status = newStatus;
    }
    
    @Override
    public String toString() {
        return "Request to " + targetProvider.getName() + 
               " from " + collector.getName() + 
               " [Item ID: " + requestedItemId + "]" + 
               " - Status: " + status;
    }
}