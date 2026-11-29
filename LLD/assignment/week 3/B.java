import java.util.HashMap;
import java.util.List;
import java.util.Map;

class InventoryService   {
    boolean reserve(String itemId, int qty) {
        System.out.printf("reserving %s: %d%n", itemId, qty);
        return true;
    }
    void release(String itemId, int qty) {
        System.out.println("releasing " + itemId + " : " + qty);
    } 
}

class PaymentService { 

    String charge(String userId, double amount) {
        System.out.printf("%s charged: %.2f\n", userId, amount);
        return "randomTxnId";
    }
}
class DeliveryService    { 
    String assignRider(String orderId, String address) {
        System.out.println("assigning rider for " + orderId + ", for address: " + address);
        return "rider-1";
    } 
}
class NotificationService{ 
    void send(String userId, String message) {
        System.out.println("sending message to " + userId + " : " + message);
    } 
}

class CheckoutFacade {
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private DeliveryService deliveryService;
    private NotificationService notificationService;

    public CheckoutFacade() {
        inventoryService = new InventoryService();
        paymentService = new PaymentService();
        deliveryService = new DeliveryService();
        notificationService = new NotificationService();
    }

    static record OrderResult(String orderId, double amount) {}

    public OrderResult placeOrder(String userId, Map<String, Integer> cart, String address) {
        // reserve
        for(var item: cart.entrySet()) inventoryService.reserve(item.getKey(), item.getValue());
        double amt = 0;
        for(var item: cart.values()) amt += item * 10;
        paymentService.charge(userId, amt);
        
        String orderId = String.format("%s-order-1", userId);
        deliveryService.assignRider(orderId, address);
        notificationService.send(userId, "order is on the way..");
        return new OrderResult(orderId, amt);

    }
}


public class B {
    public static void main(String[] args) {
        CheckoutFacade checkout = new CheckoutFacade();
        checkout.placeOrder("user-1", Map.of("apple", 1, "mango", 2), "India, Earth, Milky way galaxy..");
        
    }
}
