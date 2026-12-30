package edu.example.studentperformance;

public class Subject {
    private int id;
    private String name;
    private Difficulty difficulty;
    private boolean active = true;

    // Constructor vacío para facilitar la deserialización con Gson.
    public Subject() {
    }

    /* Creo constructor sin ID. Cuando registro una nueva asignatura todavía
    no conoces su ID. Ya que SubjectRepository es quien lo genera mediante setId()*/ 
    public Subject(String name, Difficulty difficulty) {
        this.name = name;
        this.difficulty = difficulty;
    }

    public Subject(int id, String name, Difficulty difficulty) {
        this.id = id;
        this.name = name;
        this.difficulty = difficulty;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public boolean isActive() {
        return active;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
