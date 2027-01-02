package edu.example.studentperformance;

import java.io.IOException;
import java.util.List;
import com.google.gson.JsonObject;

/**
 * Contiene las reglas de negocio y coordina el repositorio con el servicio de predicción.
 */
public class StudentService {
    private final StudentRepository repository;
    private final EnrollmentRepository enrollmentRepository;
    private final PredictionClient predictionClient;
    private final SubjectRepository subjectRepository;
    

    public StudentService(StudentRepository repository, EnrollmentRepository enrollmentRepository,
            PredictionClient predictionClient, SubjectRepository subjectRepository) {
        this.repository = repository;
        this.enrollmentRepository = enrollmentRepository;
        this.predictionClient = predictionClient;
        this.subjectRepository = subjectRepository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudent(int id) {
        return repository.findById(id);
    }

    public Student createStudent(Student student) {
        // La validación pertenece al servicio porque es una regla de la aplicación.
        if (!isValid(student)) {
            return null;
        }
        return repository.create(student);
    }

    public Student updateStudent(int id, Student student) {
        Student existingStudent = repository.findById(id);

        if (existingStudent == null || !existingStudent.isActive()) {
            return null;
        }
        if (!isValid(student)) {
            return null;
        }
        return repository.update(id, student);
    }

    // Da de baja al estudiante y todas sus matrículas
    public boolean deleteStudent(int id) {
        Student student = repository.findById(id);

        if (student == null || !student.isActive()) {
            return false;
        }

        enrollmentRepository.deactivateByStudentId(id);
        return repository.delete(id);
    }

    public double predictGrade(int id) throws IOException, InterruptedException {
        Student student = repository.findById(id);
        if (student == null || !student.isActive()) {
            return -1;
        }

        JsonObject prediction = predictionClient.requestPrediction(
                student.getStudyHours(),
                Difficulty.MEDIA,
                "DIFFICULTY",
                List.of()
        );

        return prediction.get("predicted_grade").getAsDouble();
    }

    // Método de predicción por asignatura
    public JsonObject predictGradeForEnrollment(
        int studentId, int subjectId, String academicYear, String strategy)
        throws IOException, InterruptedException {

        // Comprobamos que el estudiante existe y está activo.
        Student student = repository.findById(studentId);

        if (student == null || !student.isActive()) {
            return null;
        }

        // Buscamos la matrícula del estudiante en esa asignatura y curso.
        Enrollment enrollment = enrollmentRepository.findByStudentAndSubjectAndYear(studentId, subjectId, academicYear);

        // Comprobamos que la matrícula existe y está activa.
        if (enrollment == null || !enrollment.isActive()) {
            return null;
        }

        // Buscamos la asignatura.
        Subject subject = subjectRepository.findById(subjectId);

        // Comprobamos que existe y está activa.
        if (subject == null || !subject.isActive()) {
            return null;
        }

        // Recuperamos las notas anteriores del estudiante en esa asignatura.
        List<Double> historicalGrades = enrollmentRepository.findHistoricalGrades(
                studentId, subjectId, academicYear
        );

        // Enviamos a Python las horas, dificultad, estrategia e historial.
        JsonObject prediction = predictionClient.requestPrediction(
                enrollment.getStudyHours(),
                subject.getDifficulty(),
                strategy,
                historicalGrades
        );

        return prediction;
    }

    /**
     * Aplica las reglas mínimas compartidas por la creación y la actualización.
     */
    private boolean isValid(Student student) {
        if (student == null) {
            return false;
        }
        if (student.getName() == null) {
            return false;
        }
        if (student.getName().trim().isEmpty()) {
            return false;
        }
        return student.getStudyHours() >= 0;
    }
}
