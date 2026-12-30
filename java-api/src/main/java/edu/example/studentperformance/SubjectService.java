package edu.example.studentperformance;

import java.util.List;

/**
 * Contiene las reglas de negocio y coordina las operaciones con el repositorio.
 */
public class SubjectService {
    private final SubjectRepository repository;
    private final EnrollmentRepository enrollmentRepository;

    public SubjectService(SubjectRepository repository, EnrollmentRepository enrollmentRepository) {
        this.repository = repository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Subject> getAllSubjects() {
        return repository.findAll();
    }

    public Subject getSubject(int id) {
        return repository.findById(id);
    }

    public Subject createSubject(Subject subject) {
        // La validación pertenece al servicio porque es una regla de la aplicación.
        if (!isValid(subject)) {
            return null;
        }
        // Eliminamos espacios al incio y al final 
        subject.setName(subject.getName().trim());
        //Comprobamos que no exista otra asignatura con el mismo nombre
        if (repository.findByName(subject.getName()) != null){
            return null;
        }
        return repository.create(subject);
    }

    public Subject updateSubject(int id, Subject subject) {
        // La validación pertenece al servicio porque es una regla de la aplicación.
        if (!isValid(subject)) {
            return null;
        }
        Subject currentSubject = repository.findById(id);
        if (currentSubject == null || !currentSubject.isActive()){
            return null;
        }
        // Eliminamos espacios al inicio y al final
        subject.setName(subject.getName().trim());
        //Comprobamos que no exista otra asignatura con el mismo nombre
        Subject existingSubject = repository.findByName(subject.getName());
        if (existingSubject != null && existingSubject.getId() != id){
            return null;
        }
        return repository.update(id, subject);
    }

    // Da de baja la asignatura y todas sus matrículas
    public boolean deleteSubject(int id) {
        Subject subject = repository.findById(id);
        if (subject == null || !subject.isActive()){
            return false;
        }
        enrollmentRepository.deactivateBySubjectId(id);
        return repository.delete(id);
    }

    // Comprueba que los datos de la asignatura sean válidos
    private boolean isValid(Subject subject) {
        if (subject == null) {
            return false;
        }
        if (subject.getName() == null) {
            return false;
        }
        if (subject.getName().trim().isEmpty()){
            return false;
        }
        if (subject.getDifficulty() == null) {
            return false;
        }
        return true;
    }
}
