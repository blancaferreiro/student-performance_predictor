package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

// Publica acontecimientos académicos y notifica a los observadores registrados.
public class AcademicEventPublisher {
    
    private final List<AcademicEventObserver> observers = new ArrayList<>();

    // Registra un observador.
    public void addObserver(AcademicEventObserver observer) {
        observers.add(observer);
    }

    //Notifica a todos los observadores de un acontecimiento.
    public void notifyObservers(AcademicEvent event) {
        for (AcademicEventObserver observer : observers) {
            try {
                System.out.println("Notifying observer: " + observer.getClass().getSimpleName());
                observer.onEvent(event);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
}
