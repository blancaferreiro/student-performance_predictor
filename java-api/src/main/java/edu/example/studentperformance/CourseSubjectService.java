package edu.example.studentperformance;

import java.util.List;

public class CourseSubjectService {
    
    private final CourseSubjectRepository repository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public CourseSubjectService(CourseSubjectRepository repository, CourseRepository courseRepository,
            SubjectRepository subjectRepository) {
        this.repository = repository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    // Consulta las asiganturas asociadas a un curso 
    public List<CourseSubject> getSubjectByCourse(int courseId){
        if (courseId <= 0 || courseRepository.findById(courseId) == null) {
            return null;
        }
        return repository.findByCourseId(courseId);
    }

    // Asocia uuna asignatura a un curso
    public CourseSubject addSubjectToCourse(int courseId, int subjectId){
        if (courseId <= 0 || subjectId <= 0) {
            return null;
        }

        // Comprobamos que el curso existe.
        if (courseRepository.findById(courseId) == null) {
            return null;
        }

        // Comprobamos que la asignatura existe y está activa.
        Subject subject = subjectRepository.findById(subjectId);

        if (subject == null || !subject.isActive()) {
            return null;
        }

        // Evitamos asociar dos veces la misma asignatura.
        if (repository.exists(courseId, subjectId)) {
            throw new IllegalStateException("Subject already assigned to course");
        }

        return repository.create(courseId, subjectId);
    }

    // Elimina la asociación entre un curso y una asigantura
    public boolean removeSubjectFromCourse(int courseId, int subjectId){
        if (courseId <= 0 || subjectId <= 0) {
            return false;
        }

        if (courseRepository.findById(courseId) == null) {
            return false;
        }

        return repository.delete(courseId, subjectId);
    }    
}
