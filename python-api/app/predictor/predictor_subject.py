def calculate_predicted_grade(study_hours: float, coefficient: float = 1.0) -> float:
    """Calcula una nota ficticia para demostrar la separación de servicios."""
    # Calculamos la nota base
    base_grade = study_hours * 0.15
    # Aplicamos el coeficiente de dificultad
    predicted_grade = base_grade * coefficient
    # Limitamos la nota a la escala de 0 a 10
    return max(0.0, min(10.0, predicted_grade))
