public class EnrollmentService {

    private DiscountStrategy discountStrategy;
    private PaymentMethod paymentMethod;
    private NotificationService notificationService;

    public EnrollmentService(DiscountStrategy discountStrategy,
                             PaymentMethod paymentMethod,
                             NotificationService notificationService) {
        this.discountStrategy = discountStrategy;
        this.paymentMethod = paymentMethod;
        this.notificationService = notificationService;
    }

    public Enrollment enroll(Student student, Course course) {

        double fee = discountStrategy.apply(course.getPrice());

        paymentMethod.pay(fee);

        student.addAccess(course.getId());

        notificationService.notify(student, course);

        return new Enrollment(student, course, fee);
    }
}