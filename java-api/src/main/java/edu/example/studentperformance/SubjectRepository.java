package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mantiene las asignaturas en memoria y concentra las operaciones de almacenamiento.
 */
public class SubjectRepository {
    private final Map<Integer, Subject> subjects;
    private int nextId;

    public SubjectRepository() {
        subjects = new HashMap<Integer, Subject>();
        nextId = 1;
    }

    /**
     * Devuelve una lista nueva para no exponer directamente la colección interna.
    */
    
    // Devuelve todas las asignaturas
    public List<Subject> findAll() {
        return new ArrayList<Subject>(subjects.values());
    }

    // Busca una asignatura por su identificador
    public Subject findById(int id) {
        return subjects.get(id);
    }

    // Evitar registro de asignaturas duplicadas
    public Subject findByName(String name){
        for (Subject subject : subjects.values()){
            if (subject.getName().trim().equalsIgnoreCase(name.trim())){
                return subject;
            }
        }
        return null;
    }

    // Asigna un ID automáticamente y guarda la asignatura
    public Subject create(Subject subject) {
        // El repositorio asigna el identificador porque es responsable del almacenamiento.
        subject.setId(nextId);
        nextId = nextId + 1;
        subjects.put(subject.getId(), subject);
        return subject;
    }

    // Actualiza una asignatura
    public Subject update(int id, Subject subject) {
        // Comprobación de que la asignatura existe antes de actualizarla
        if (!subjects.containsKey(id)){
            return null;
        }
        // El identificador de la URL prevalece sobre cualquier valor recibido en el JSON.
        subject.setId(id);
        subjects.put(id, subject);
        return subject;
    }

    // Da de baja una asignatura sin eliminarla del repositorio
    public boolean delete(int id) {
        Subject subject = subjects.get(id);

        if (subject == null || !subject.isActive()) {
            return false;
        }

        subject.setActive(false);
        return true;
    }
}
