public class EmailNotification implements NotificationService {
    @Override
    public void notify(Student student, Course course) {
        System.out.println("Sending welcome email...");
    }
}