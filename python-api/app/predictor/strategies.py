from abc import ABC, abstractmethod

# Contrato común para todas las estrategias de predicción.
class PredictionStrategy(ABC):

    @abstractmethod
    def calculate(
        self,
        study_hours: float,
        difficulty: str,
        historical_grades: list
    ) -> float:
        pass


# Limita cualquier predicción a la escala de 0 a 10.
def limit_grade(grade: float) -> float:
    return max(0.0, min(10.0, grade))


# Estrategia 1: utiliza únicamente las horas de estudio.
class BasicPredictionStrategy(PredictionStrategy):

    def calculate(self, study_hours, difficulty, historical_grades):
        predicted_grade = study_hours * 0.15
        return limit_grade(predicted_grade)


# Estrategia 2: utiliza las horas y la dificultad.
class DifficultyPredictionStrategy(PredictionStrategy):

    def calculate(self, study_hours, difficulty, historical_grades):

        coefficients = {
            "FACIL": 1.2,
            "MEDIA": 1.0,
            "DIFICIL": 0.8
        }

        coefficient = coefficients[difficulty]

        predicted_grade = study_hours * 0.15 * coefficient

        return limit_grade(predicted_grade)


# Estrategia 3: utiliza las horas, la dificultad y las notas anteriores.
class HistoricalPredictionStrategy(PredictionStrategy):

    def calculate(self, study_hours, difficulty, historical_grades):

        # Primero calculamos la predicción ajustada por dificultad.
        difficulty_strategy = DifficultyPredictionStrategy()

        difficulty_grade = difficulty_strategy.calculate(
            study_hours,
            difficulty,
            historical_grades
        )

        # Ignoramos las calificaciones nulas.
        valid_grades = [
            grade for grade in historical_grades
            if grade is not None
        ]

        # Si no hay historial, utilizamos la predicción por dificultad.
        if not valid_grades:
            return difficulty_grade

        average_grade = sum(valid_grades) / len(valid_grades)

        # Combinamos la predicción actual con la media histórica.
        predicted_grade = (
            difficulty_grade * 0.7
            + average_grade * 0.3
        )

        return limit_grade(predicted_grade)
