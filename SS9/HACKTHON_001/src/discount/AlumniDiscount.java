public class AlumniDiscount implements DiscountStrategy {
    @Override
    public double apply(double fee) {
        return fee - 500000;
    }
}