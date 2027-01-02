package edu.example.studentperformance;

// Observador que guarda los acontecimientoas académicos como notificaciones.
public class NotificationObserver implements AcademicEventObserver {

    private final NotificationRepository notificationRepository;

    public NotificationObserver(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        notificationRepository.create(event);
    }
}
