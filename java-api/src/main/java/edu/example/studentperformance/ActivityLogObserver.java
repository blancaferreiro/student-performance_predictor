package edu.example.studentperformance;

// Observador que registra los acontecimientos académicos en el log.
public class ActivityLogObserver implements AcademicEventObserver {

    @Override
    public void onEvent(AcademicEvent event) {

        System.out.println(
                "[ACADEMIC ACTIVITY] "
                + event.timestamp()
                + " | "
                + event.type()
                + " | Student ID: "
                + event.studentId()
                + " | "
                + event.description()
        );
    }
}
