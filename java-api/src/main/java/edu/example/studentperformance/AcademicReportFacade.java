
package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

// Fachada que coordina las operaciones necesarias para generar un informe académico.
public class AcademicReportFacade {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubjectRepository subjectRepository;
    private final ReportGenerator reportGenerator;

    public AcademicReportFacade(
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            SubjectRepository subjectRepository,
            ReportGenerator reportGenerator) {

        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.subjectRepository = subjectRepository;
        this.reportGenerator = reportGenerator;
    }

    // Genera un informe académico del estudiante en el formato solicitado.
    public String generateReport(int studentId, String format) {

        // 1. Consultamos los datos del estudiante.
        Student student = studentRepository.findById(studentId);

        if (student == null || !student.isActive()) {
            return null;
        }

        // 2. Recuperamos sus matrículas.
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(studentId);

        List<ReportEnrollment> reportEnrollments = new ArrayList<>();

        // 3. Obtenemos las asignaturas y los datos históricos.
        for (Enrollment enrollment : enrollments) {

            Subject subject = subjectRepository.findById(
                    enrollment.getSubjectId()
            );

            if (subject != null) {
                ReportEnrollment reportEnrollment = new ReportEnrollment(
                        subject.getName(),
                        enrollment.getAcademicYear(),
                        enrollment.getStudyHours(),
                        enrollment.getGrade()
                );

                reportEnrollments.add(reportEnrollment);
            }
        }

        // 4. Creamos el objeto correspondiente al formato solicitado.
        AcademicReport report = ReportFactory.createReport(
                format,
                student.getId(),
                student.getName(),
                reportEnrollments
        );

        // 5. Utilizamos el adaptador para generar el informe en Python.
        return reportGenerator.generateReport(report);
    }
}
