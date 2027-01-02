from fastapi import FastAPI, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel
from typing import Optional
import csv
import io


app = FastAPI(title="Academic Reports API")


# Datos del estudiante
class Student(BaseModel):
    id: int
    name: str


# Datos de cada matrícula
class ReportRecord(BaseModel):
    name: str
    academic_year: str
    study_hours: float
    score: Optional[float] = None


# Estructura completa del informe
class ReportData(BaseModel):
    student: Student
    records: list[ReportRecord]


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/reports/{format}")
def generate_report(format: str, data: ReportData):

    report_format = format.strip().upper()

    if report_format == "JSON":
        return Response(
            content=data.model_dump_json(),
            media_type="application/json"
        )

    if report_format == "CSV":
        output = io.StringIO()

        writer = csv.writer(output)

        writer.writerow([
            "student_id",
            "student_name",
            "subject",
            "academic_year",
            "study_hours",
            "grade"
        ])

        for record in data.records:
            writer.writerow([
                data.student.id,
                data.student.name,
                record.name,
                record.academic_year,
                record.study_hours,
                "" if record.score is None else record.score
            ])

        return Response(
            content=output.getvalue(),
            media_type="text/csv"
        )

    raise HTTPException(
        status_code=400,
        detail="Unsupported report format"
    )