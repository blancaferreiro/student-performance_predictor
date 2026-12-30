from fastapi import FastAPI
from pydantic import BaseModel, Field
from enum import Enum

from .predictor import calculate_predicted_grade


app = FastAPI(title="Student Prediction Service")

class Difficulty(str, Enum):
    FACIL = "FACIL"
    MEDIA = "MEDIA"
    DIFICIL = "DIFICIL"

class PredictionRequest(BaseModel):
    study_hours: float = Field(ge=0)
    difficulty: Difficulty = Difficulty.MEDIA


class PredictionResponse(BaseModel):
    predicted_grade: float


@app.post("/predict", response_model=PredictionResponse)
def predict_grade(request: PredictionRequest) -> PredictionResponse:
    """Calcula la nota aplicando la dificultad de la asignatura."""
    coefficients = {
        Difficulty.FACIL: 1.2,
        Difficulty.MEDIA: 1.0,
        Difficulty.DIFICIL: 0.8
    }
    coefficient = coefficients[request.difficulty]
    predicted_grade = calculate_predicted_grade(request.study_hours, coefficient)
    return PredictionResponse(predicted_grade=predicted_grade)
