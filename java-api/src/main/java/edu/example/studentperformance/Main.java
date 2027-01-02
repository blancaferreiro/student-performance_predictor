package edu.example.studentperformance;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * Punto de entrada que crea los objetos de la aplicación y arranca el servidor HTTP.
 */
public class Main {
    public static void main(String[] args) throws IOException {

        // Las dependencias se conectan de forma explícita para mostrar la relación entre capas.
        StudentRepository repository = new StudentRepository();
        SubjectRepository subjectRepository = new SubjectRepository();
        EnrollmentRepository enrollmentRepository = new EnrollmentRepository();
        CourseRepository courseRepository = new CourseRepository();
        CourseSubjectRepository courseSubjectRepository = new CourseSubjectRepository();
        
        // Creamos el cliente del microservicio Python
        PredictionClient predictionClient = new PredictionClient();
        // Creamos los servicios compartiendo el repositorio de matrículas
        StudentService studentService = new StudentService(repository, enrollmentRepository, predictionClient, subjectRepository);
        SubjectService subjectService = new SubjectService(subjectRepository, enrollmentRepository);
        EnrollmentService enrollmentService = new EnrollmentService(enrollmentRepository, repository, subjectRepository, courseRepository, courseSubjectRepository);
        CourseService courseService = new CourseService(courseRepository);
        // Cliente y adaptador del microservicio Python de informes
        PythonReportClient pythonReportClient = new PythonReportClient();
        ReportGenerator reportGenerator = new PythonReportAdapter(pythonReportClient);

        // Fachada que coordina la generación de informes académicos
        AcademicReportFacade academicReportFacade = new AcademicReportFacade(repository, enrollmentRepository, subjectRepository, reportGenerator
        );
        // Creamos los controladores
        StudentController studentController = new StudentController(studentService);
        SubjectController subjectController = new SubjectController(subjectService);
        EnrollmentController enrollmentController = new EnrollmentController(enrollmentService);
        CourseSubjectService courseSubjectService = new CourseSubjectService(courseSubjectRepository, courseRepository, subjectRepository);
        CourseSubjectController courseSubjectController = new CourseSubjectController(courseSubjectService);
        CourseController courseController = new CourseController(courseService, courseSubjectController);
        ReportController reportController = new ReportController(academicReportFacade);

        // Creación del servidor HTTP
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        // Registramos los contextos
        server.createContext("/students", studentController);
        server.createContext("/subjects", subjectController);
        server.createContext("/enrollments", enrollmentController);
        server.createContext("/courses", courseController);
        server.createContext("/reports", reportController);
        server.createContext("/", new StaticFileHandler());

        // Arrancamos el servidor
        server.start();

        System.out.println("Student Performance Predictor is running at http://localhost:8080");
    }
}
