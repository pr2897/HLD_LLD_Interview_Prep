class PaymentService {
    private IPaymentStrategy paymentStrategy;

    public void setPaymentStrategy(IPaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public void checkout(double amount) {
        System.out.println("Checking out");
        System.out.println("Selecting payment staragey");
        paymentStrategy.pay(amount);
    }
}

interface IPaymentStrategy {
    void pay(double amount);
}

class UPIStrategy implements IPaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("paying via UPI: " + amount);    
    }
}

class CashStrategy implements IPaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("paying via CASH: " + amount);    
    }
    
}

public class Code {
    public static void main(String[] args) {
        PaymentService paymentService = new PaymentService();
        paymentService.setPaymentStrategy(new CashStrategy());

        paymentService.checkout(200);
    }
    
}