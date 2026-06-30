public class StripePayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        System.out.println("Processing international card...");
    }
}