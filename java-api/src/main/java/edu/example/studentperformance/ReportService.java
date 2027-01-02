package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

// Prepara los datos académicos y solicita la generación del informe.
public class ReportService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubjectRepository subjectRepository;
    private final ReportGenerator reportGenerator;

    public ReportService(
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            SubjectRepository subjectRepository,
            ReportGenerator reportGenerator) {

        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.subjectRepository = subjectRepository;
        this.reportGenerator = reportGenerator;
    }

    // Genera un informe académico utilizando el servicio Python.
    public String createReport(int studentId, String format) {

        Student student = studentRepository.findById(studentId);

        if (student == null) {
            return null;
        }

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(studentId);

        List<ReportEnrollment> reportEnrollments = new ArrayList<>();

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

        AcademicReport report = ReportFactory.createReport(
                format,
                student.getId(),
                student.getName(),
                reportEnrollments
        );

        return reportGenerator.generateReport(report);
    }
}