public class EarlyBirdDiscount implements DiscountStrategy {
    @Override
    public double apply(double fee) {
        return fee * 0.7;
    }
}