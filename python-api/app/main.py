
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from enum import Enum

from .predictor.strategy_selector import get_strategy




app = FastAPI(title="Student Prediction Service")

class Difficulty(str, Enum):
    FACIL = "FACIL"
    MEDIA = "MEDIA"
    DIFICIL = "DIFICIL"

class PredictionRequest(BaseModel):
    study_hours: float = Field(ge=0)
    difficulty: Difficulty = Difficulty.MEDIA
    historical_grades: list[float | None] = Field(default_factory=list)
    strategy: str = "DIFFICULTY"


class PredictionResponse(BaseModel):
    predicted_grade: float
    strategy: str


@app.post("/predict", response_model=PredictionResponse)
def predict_grade(request: PredictionRequest) -> PredictionResponse:
    """Calcula una predicción utilizando la estrategia solicitada."""

    try:
        strategy = get_strategy(request.strategy)

    except ValueError as error:
        raise HTTPException(
            status_code=400,
            detail=str(error)
        )

    predicted_grade = strategy.calculate(
        request.study_hours,
        request.difficulty.value,
        request.historical_grades
    )

    return PredictionResponse(
        predicted_grade=predicted_grade,
        strategy=request.strategy.upper()
    )
