public class InstallmentPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        System.out.println("Processing installment payment...");
    }
}