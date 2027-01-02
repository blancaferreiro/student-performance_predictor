package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

// Prepara los datos necesarios para generar informes académicos.
public class ReportService {
    
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubjectRepository subjectRepository;

    public ReportService(
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            SubjectRepository subjectRepository) {

        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.subjectRepository = subjectRepository;
    }

    /**
     * Crea un informe académico del estudiante en el formato solicitado.
     */
    public AcademicReport createReport(int studentId, String format) {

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

        return ReportFactory.createReport(
                format,
                student.getId(),
                student.getName(),
                reportEnrollments
        );
    }
}
