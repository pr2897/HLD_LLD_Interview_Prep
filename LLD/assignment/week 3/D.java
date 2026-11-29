import java.util.List;

interface DiscountStrategy{
    double apply(Cart cart);
}

class FlatDiscount implements DiscountStrategy {
    private int discountAmount;
    public FlatDiscount(int amount) {
        this.discountAmount = amount;
    }

    @Override
    public double apply(Cart cart) {
        double total = 0;
        for(Item i : cart.items()) total += i.amount();
        return total - discountAmount;
    }
}

class Flat20PercentDiscount implements DiscountStrategy {
    @Override
    public double apply(Cart cart) {
        double total = 0;
        for(Item i : cart.items()) total += i.amount();
        return total * .80;
    }
}

class BuyTwoGetOneFreeSaleDiscount implements DiscountStrategy {

    @Override
    public double apply(Cart cart) {
        if(cart.items().size() == 0) return 0;

        double total = 0, min = cart.items().get(0).amount();
        for(Item i : cart.items())  { 
            total += i.amount();
            if(i.amount() < min) min = i.amount();
        }

        return total - min;
    }
}



record Item(String item, double amount) {}
record Cart(List<Item> items, String userId) {}

class Checkout {
    public double finalAmount(Cart cart, DiscountStrategy discountStrategy) {
        return discountStrategy.apply(cart);
    }
}

public class D {
    public static void main(String[] args) {
        Item redTshirt = new Item("red-tshirt", 100);
        Item blackTshirt = new Item("black-tshirt", 100);
        Item whiteTshirt = new Item("white-tshirt", 90);

        Cart cart = new Cart(List.of(redTshirt, blackTshirt, whiteTshirt), "piyush");

        Checkout checkout = new Checkout();

        System.out.println(checkout.finalAmount(cart, new BuyTwoGetOneFreeSaleDiscount()));
        System.out.println(checkout.finalAmount(cart, new FlatDiscount(100)));
        System.out.println(checkout.finalAmount(cart, new Flat20PercentDiscount()));
    }   
}
