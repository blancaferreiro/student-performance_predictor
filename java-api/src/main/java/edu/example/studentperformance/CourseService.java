package edu.example.studentperformance;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    // Obtiene los cursos académicos
    public List<Course> getAllCourses(){
        return repository.findAll();
    }

    // Busca un curso por su identificador
    public Course getCourse(int id){
        if (id <= 0){
            return null;
        }
        return repository.findById(id);
    }

    // Registra un nuevo curso académico
    public Course createCourse(Course course){
        if (!isValid(course)){
            return null;
        }
        course.setName(course.getName().trim());
        // Comprobamos que no exista otro curso con el mismo nombre
        if (repository.findByName(course.getName()) != null){
            throw new IllegalStateException("Course name already exists");
        }
        return repository.create(course);
    }

    // Modifica un curso académico existente
    public Course updateCourse(int id, Course course){
        if (id <= 0 || !isValid(course)){
            return null;
        }
        Course existingCourse = repository.findById(id);
        if (existingCourse == null){
            return null;
        }

        course.setName(course.getName().trim());
        // Comprobamos que el nombre no pertenezca a otro curso 
        Course courseWithSameName = repository.findByName(course.getName());
        if (courseWithSameName != null && courseWithSameName.getId() != id){
            throw new IllegalStateException("Course name already exists");
        }
        return repository.update(id, course);
    }

    // Elimina un curso académico. MySQL impedirá eliminarlo si tiene matrícula asociadas
    public boolean deleteCourse(int id){
        if (id <= 0){
            return false;
        }
        Course existingCourse = repository.findById(id);
        if (existingCourse == null){
            return false;
        }
        return repository.delete(id);
    }

    // Comprueba que los datos del curso sean válidos
    private boolean isValid(Course course){
        if (course == null){
            return false;
        }
        // Impide registrar cursos sin nombre o con espacios en blanco
        if (course.getName() == null || course.getName().isBlank()){
            return false;
        }
        if (course.getStartDate() == null || course.getEndDate() == null){
            return false;
        }
        try {
            // LocalDate sirve para comparar fechas
            LocalDate startDate = LocalDate.parse(course.getStartDate());
            LocalDate endDate = LocalDate.parse(course.getEndDate());
            return endDate.isAfter(startDate);
        } catch (DateTimeParseException e){
            return false;
        }
    }
    
}
