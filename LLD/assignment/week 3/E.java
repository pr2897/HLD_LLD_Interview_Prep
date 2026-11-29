import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

enum OrderStatus { PLACED, PREPARING, OUT_FOR_DELIVERY, DELIVERED }

interface OrderObserver {
    void onStatusChange(String orderId, OrderStatus oldStatus, OrderStatus newStatus);
}

class OrderTracker {
    private Map<String, OrderStatus> orderStatuses;
    private List<OrderObserver> observers;

    public OrderTracker() {
        this.orderStatuses = new HashMap<>();
        this.observers = new ArrayList<>();
    }

    public void subscribe(OrderObserver observer) {
        this.observers.add(observer);
    }
    public void unsubscribe(OrderObserver observer) {
        this.observers.remove(observer);
    }
    public void updateStatus(String orderId, OrderStatus newStatus) {
        
        OrderStatus previousStatus = orderStatuses.get(orderId);
        if(previousStatus == newStatus) return;

        for(OrderObserver observer: observers) {
            try {
                observer.onStatusChange(orderId, previousStatus, newStatus);    
            } catch (Exception e) {
                System.out.println("failed to update: " + observer);
            }
            
        }
        orderStatuses.put(orderId, newStatus);
    }
}

class CustomerApp implements OrderObserver {
    @Override
    public void onStatusChange(String orderId, OrderStatus oldStatus, OrderStatus newStatus) {
        throw new RuntimeException("APP breaking");
        // System.out.println("[APP] status changed: " + oldStatus + " -> " + newStatus);
    }
}
class RestaurantDashboard implements OrderObserver {
    @Override
    public void onStatusChange(String orderId, OrderStatus oldStatus, OrderStatus newStatus) {
        System.out.println("[DASHBOARD] status changed: " + oldStatus + " -> " + newStatus);
    }
}
class AnalyticsService implements OrderObserver {
    @Override
    public void onStatusChange(String orderId, OrderStatus oldStatus, OrderStatus newStatus) {
        System.out.println("[ANALYTICS] status changed: " + oldStatus + " -> " + newStatus);
    }
}

public class E {
    public static void main(String[] args) {
        OrderTracker tracker = new OrderTracker();
        tracker.subscribe(new AnalyticsService());
        tracker.subscribe(new CustomerApp());
        tracker.subscribe(new RestaurantDashboard());


        tracker.updateStatus("test1", OrderStatus.PLACED);
        tracker.updateStatus("test1", OrderStatus.PREPARING);
        tracker.updateStatus("test1", OrderStatus.PREPARING);
        tracker.updateStatus("test1", OrderStatus.OUT_FOR_DELIVERY);
        tracker.updateStatus("test1", OrderStatus.DELIVERED);
    }
}
