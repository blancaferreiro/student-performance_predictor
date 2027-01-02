package edu.example.studentperformance;

import java.util.List;

// Define las operaciones comunes de acceso a datos.
// T representa el tipo de entidad: Student, Subject, Course o Enrollment.
// ID representa el tipo de identificador utilizado por esa entidad.
public interface Repository<T, ID> {

    T create(T entity);

    T findById(ID id);

    List<T> findAll();

    T update(ID id, T entity);

    boolean delete(ID id);
}
