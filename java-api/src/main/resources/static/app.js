
/* ============================================================
   STUDENT PERFORMANCE PREDICTOR
   Frontend: app.js

   Este archivo contiene el código JavaScript del navegador.

   Sus principales responsabilidades son:
   1. Recoger los datos introducidos por el usuario.
   2. Enviar peticiones HTTP a la API Java.
   3. Recibir las respuestas del servidor en formato JSON.
   4. Actualizar la interfaz HTML con los resultados.

   IMPORTANTE:
   El navegador solo se comunica con la API Java (puerto 8080).
   Nunca accede directamente al HashMap ni al servicio Python.
   ============================================================ */


// ============================================================
// 1. OBTENER LOS ELEMENTOS DE LA PÁGINA HTML
// ============================================================

// document.getElementById() busca un elemento del HTML
// utilizando su atributo id.
//
// Por ejemplo, document.getElementById("student-form")
// obtiene el elemento <form id="student-form">.

const form = document.getElementById("student-form");
const studentIdInput = document.getElementById("student-id");
const nameInput = document.getElementById("student-name");
const studyHoursInput = document.getElementById("study-hours");
const formTitle = document.getElementById("form-title");
const cancelEditButton = document.getElementById("cancel-edit");
const studentList = document.getElementById("student-list");
const message = document.getElementById("message");
// Permitirá generar las casillas de asignaturas y sus campos de horas dentro del formulario
const enrollmentList = document.getElementById("enrollment-list");
const enrollmentCourse = document.getElementById("enrollment-course");
// Elementos del formulario de asignaturas
const subjectForm = document.getElementById("subject-form");
const subjectNameInput = document.getElementById("subject-name");
const subjectDifficultyInput = document.getElementById("subject-difficulty");
const saveSubjectButton = document.getElementById("save-subject");
const subjectList = document.getElementById("subject-list");
const subjectMessage = document.getElementById("subject-message");
// Elementos del formulario de cursos
const courseForm = document.getElementById("course-form");
const courseIdInput = document.getElementById("course-id");
const courseNameInput = document.getElementById("course-name");
const courseStartDateInput = document.getElementById("course-start-date");
const courseEndDateInput = document.getElementById("course-end-date");
const courseFormTitle = document.getElementById("course-form-title");
const cancelCourseEditButton = document.getElementById("cancel-course-edit");
const courseList = document.getElementById("course-list");
const courseMessage = document.getElementById("course-message");
// Elementos del historial académico
const historyStudent = document.getElementById("history-student");
const predictionStrategy = document.getElementById("prediction-strategy");
const historyList = document.getElementById("history-list");
const historyMessage = document.getElementById("history-message");
// Elementos de descarga de informes académicos
const reportStudent = document.getElementById("report-student");
const downloadCsvButton = document.getElementById("download-csv");
const downloadJsonButton = document.getElementById("download-json");
const reportMessage = document.getElementById("report-message");
// Elementos de las notificaciones académicas
const notificationList = document.getElementById("notification-list");
const notificationMessage = document.getElementById("notification-message");
const refreshNotificationsButton = document.getElementById("refresh-notifications");

// Lista de asignaturas obtenidas del servidor
let currentSubjects = [];
// Lista de cursos obtenidos del servidor
let currentCourses = [];
// Matrículas del estudiante que estamos editando.
let currentEditingEnrollments = [];

// Array que contiene los estudiantes obtenidos del servidor.
//
// IMPORTANTE: Este array es una copia temporal en el navegador.
// Los datos originales están almacenados en el HashMap de Java.
let currentStudents = [];


// ============================================================
// 2. ASOCIAR EVENTOS A LOS ELEMENTOS HTML
// ============================================================

// addEventListener() permite ejecutar una función cuando
// ocurre un determinado evento sobre un elemento HTML.
//

console.log("form:", form);
console.log("subjectForm:", subjectForm);
console.log("cancelEditButton:", cancelEditButton);
console.log("courseForm:", courseForm);
console.log("cancelCourseEditButton:", cancelCourseEditButton);

// Cuando el usuario envía el formulario, llamamos a saveStudent.
form.addEventListener("submit", saveStudent);
// Cuando se envía el formulario de asignaturas
subjectForm.addEventListener("submit", saveSubject);

// Cuando pulsa el botón de cancelar, restauramos el formulario.
cancelEditButton.addEventListener("click", resetForm);

console.log("form:", form);
console.log("subjectForm:", subjectForm);
console.log("cancelEditButton:", cancelEditButton);
console.log("courseForm:", courseForm);
console.log("cancelCourseEditButton:", cancelCourseEditButton);

// Eventos del formulario de cursos
courseForm.addEventListener("submit", saveCourse);
cancelCourseEditButton.addEventListener("click", resetCourseForm);

// Evento del selector de curso para las matrículas
enrollmentCourse.addEventListener("change", loadEnrollmentSubjects);
historyStudent.addEventListener("change", loadStudentHistory);

downloadCsvButton.addEventListener("click", () => {
    downloadAcademicReport("CSV");
});

downloadJsonButton.addEventListener("click", () => {
    downloadAcademicReport("JSON");
});
// Evento para actualizar las notificaciones
refreshNotificationsButton.addEventListener("click", loadNotifications);

// Al cargar la página, obtenemos los datos necesarios.
async function initializePage() {
    await loadSubjects();
    await loadCourses();
    await loadStudents();
    await loadNotifications();
}

initializePage();

// ============================================================
// CONSULTAR CURSOS: GET /courses
// ============================================================

async function loadCourses() {
    try {
        const response = await fetch("/courses");

        if (!response.ok) {
            throw new Error("Could not load courses");
        }

        const courses = await response.json();

        // Guardamos los cursos recibidos del servidor.
        currentCourses = courses;

        // Cargamos los cursos en el selector de matrículas.
        enrollmentCourse.replaceChildren(
            new Option("Select a course", "")
        );

        for (const course of courses) {
            enrollmentCourse.appendChild(
                new Option(course.name, course.id)
            );
        }

        // Mostramos los cursos en la página.
        await renderCourses(courses);

    } catch (error) {
        showCourseMessage("Could not load courses.", true);
    }
}
// ============================================================
// 3. CONSULTAR ESTUDIANTES: GET /students
// ============================================================

/*
 * Obtiene la lista de estudiantes desde la API Java.
 *
 * Flujo:
 * Navegador -> StudentController -> StudentService
 *           -> StudentRepository -> HashMap
 *
 * La respuesta vuelve siguiendo el camino inverso.
 *
 * async indica que la función puede ejecutar operaciones
 * asíncronas mediante await.
 */
async function loadStudents() {

    // try permite controlar posibles errores.
    try {

        // fetch() realiza una petición HTTP al servidor.
        //
        // Al no indicar el método, utiliza GET.
        //
        // La URL es relativa al servidor de nuestra página:
        // http://localhost:8080/students
        //
        // await espera el resultado de la operación asíncrona
        // sin bloquear el navegador.
        const response = await fetch("/students");

        // response.json() lee el cuerpo de la respuesta HTTP
        // e interpreta su contenido JSON.
        //
        // En este caso obtenemos un array de estudiantes.
        const students = await response.json();

        // Guardamos la lista recibida del servidor.
        currentStudents = students;

        // Actualizamos los selectores de estudiantes.
        loadHistoryStudents();
        loadReportStudents();

        // Mostramos los estudiantes en la página.
        await renderStudents(students);

    } catch (error) {

        // Si ocurre un error de comunicación o de procesamiento,
        // informamos al usuario.
        showMessage("Could not load students.", true);
    }
}



// ============================================================
// 4. CREAR O ACTUALIZAR ESTUDIANTES: POST / PUT
// ============================================================

/*
 * Recoge los datos del formulario y los envía a la API Java.
 *
 * Si estamos creando un estudiante:
 *   POST /students
 *
 * Si estamos modificando uno existente:
 *   PUT /students/{id}
 *
 * Además, permite añadir matrículas nuevas tanto al crear
 * un estudiante como al editar uno existente.
 */
async function saveStudent(event) {

    // Evitamos que el formulario recargue la página.
    event.preventDefault();

    // Obtenemos el ID del estudiante.
    // Si está vacío, estamos creando un estudiante nuevo.
    const id = studentIdInput.value;

    // Recogemos las matrículas seleccionadas en el formulario.
    const selectedEnrollments = getSelectedEnrollments();

    // Comprobamos que las horas introducidas sean válidas.
    if (selectedEnrollments === null) {
        showMessage(
            "Enter valid study hours for each selected subject.",
            true
        );
        return;
    }

    // Al crear un estudiante, exigimos al menos una matrícula.
    // Al editarlo, se permite guardar sin añadir matrículas.
    if (id === "" && selectedEnrollments.length === 0) {
        showMessage("Select at least one subject.", true);
        return;
    }

    // Construimos el objeto con los datos del estudiante.
    const student = {
        name: nameInput.value.trim(),
        studyHours: Number(studyHoursInput.value)
    };

    // Decidimos qué petición HTTP debemos realizar.
    let url;
    let method;

    if (id === "") {
        url = "/students";
        method = "POST";
    } else {
        url = "/students/" + id;
        method = "PUT";
    }

    try {

        // Enviamos los datos del estudiante a la API Java.
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(student)
        });

        // Comprobamos si el servidor ha devuelto un error.
        if (!response.ok) {
            await showApiError(response);
            return;
        }

        // Recuperamos el ID del estudiante.
        // Si es nuevo, lo obtenemos de la respuesta del servidor.
        let studentId = id;

        if (id === "") {
            const savedStudent = await response.json();
            studentId = savedStudent.id;
        }

        // Indicará si alguna matrícula no se ha podido guardar.
        let enrollmentErrors = false;

        // Si hay nuevas matrículas seleccionadas, las guardamos.
        if (selectedEnrollments.length > 0) {

            // Buscamos el curso académico seleccionado.
            const course = currentCourses.find(
                course => String(course.id) === enrollmentCourse.value
            );

            if (course === undefined) {
                showMessage("Select an academic year.", true);
                return;
            }

            // Creamos cada matrícula mediante la API Java.
            for (const enrollment of selectedEnrollments) {

                const enrollmentResponse = await fetch("/enrollments", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        studentId: Number(studentId),
                        subjectId: enrollment.subjectId,
                        academicYear: course.name,
                        studyHours: enrollment.studyHours
                    })
                });

                if (!enrollmentResponse.ok) {
                    enrollmentErrors = true;
                }
            }
        }

        // Restauramos el formulario después de guardar.
        resetForm();

        // Mostramos el resultado de la operación.
        if (enrollmentErrors) {

            showMessage(
                "Student saved, but some enrollments could not be created.",
                true
            );

        } else if (id === "") {

            showMessage("Student and enrollments saved.", false);

        } else if (selectedEnrollments.length > 0) {

            showMessage(
                "Student updated and new enrollments saved.",
                false
            );

        } else {

            showMessage("Student updated.", false);
        }

        // Actualizamos la lista de estudiantes.
        await loadStudents();

    } catch (error) {

        // Error de comunicación o procesamiento.
        console.error(error);
        showMessage("Could not save the student.", true);
    }
}


// ============================================================
// CONSULTAR ASIGNATURAS: GET /subjects
// ============================================================

async function loadSubjects() {

    try {

        // Solicitamos las asignaturas a la API Java.
        const response = await fetch("/subjects");

        if (!response.ok) {
            throw new Error("Could not load subjects");
        }

        // Convertimos la respuesta JSON en un array.
        const subjects = await response.json();

        // Guardamos las asignaturas recibidas.
        currentSubjects = subjects;

        // Mostramos únicamente las asignaturas activas.
        const activeSubjects = subjects.filter(
            subject => subject.active
        );

        renderSubjects(activeSubjects);
    } catch (error) {

        showSubjectMessage("Could not load subjects.", true);
    }
}

// ============================================================
// MOSTRAR ASIGNATURAS PARA MATRICULAR A UN ESTUDIANTE
// ============================================================

function renderEnrollmentOptions(subjects) {

    // Limpiamos las opciones anteriores.
    enrollmentList.replaceChildren();

    // Comprobamos si hay asignaturas disponibles.
    if (subjects.length === 0) {

        const emptyMessage = document.createElement("p");
        emptyMessage.textContent = "No active subjects available.";

        enrollmentList.appendChild(emptyMessage);
        return;
    }

    // Recorremos las asignaturas activas.
    for (const subject of subjects) {

        // Creamos un contenedor para cada asignatura.
        const container = document.createElement("div");
        container.className = "enrollment-option";

        // Creamos la casilla de selección.
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.value = subject.id;
        checkbox.id = "subject-" + subject.id;

        // Creamos la etiqueta con el nombre.
        const label = document.createElement("label");
        label.htmlFor = checkbox.id;
        label.textContent = subject.name;

        // Creamos el campo para introducir las horas.
        const hoursInput = document.createElement("input");
        hoursInput.type = "number";
        hoursInput.min = "0";
        hoursInput.step = "0.5";
        hoursInput.placeholder = "Study hours";
        hoursInput.disabled = true;

        // La casilla activa o desactiva el campo de horas.
        checkbox.addEventListener("change", function () {

            hoursInput.disabled = !checkbox.checked;
            hoursInput.required = checkbox.checked;

            if (!checkbox.checked) {
                hoursInput.value = "";
            }
        });

        // Añadimos los elementos al contenedor.
        container.appendChild(checkbox);
        container.appendChild(label);
        container.appendChild(hoursInput);

        enrollmentList.appendChild(container);
    }
}

function getSelectedEnrollments() {

    const selectedEnrollments = [];

    const checkboxes = enrollmentList.querySelectorAll(
        'input[type="checkbox"]:checked'
    );

    for (const checkbox of checkboxes) {

        const hoursInput = checkbox.nextElementSibling.nextElementSibling;

        const hours = Number(hoursInput.value);

        // Comprobamos que las horas sean válidas.
        if (
            hoursInput.value.trim() === "" ||
            !Number.isFinite(hours) ||
            hours < 0
        ) {
            return null;
        }

        selectedEnrollments.push({
            subjectId: Number(checkbox.value),
            studyHours: hours
        });
    }

    return selectedEnrollments;
}

// ============================================================
// OBTENER EL CURSO ACADÉMICO ACTUAL
// ============================================================

function getCurrentAcademicYear() {

    const currentDate = new Date();
    const currentMonth = currentDate.getMonth();

    // Septiembre (8) marca el inicio del curso académico.
    const startYear = currentMonth >= 8
        ? currentDate.getFullYear()
        : currentDate.getFullYear() - 1;

    return startYear + "-" + (startYear + 1);
}

// ============================================================
// MOSTRAR ASIGNATURAS EN LA PÁGINA HTML
// ============================================================

function renderSubjects(subjects) {

    // Eliminamos las tarjetas anteriores.
    subjectList.replaceChildren();

    // Comprobamos si no hay asignaturas.
    if (subjects.length === 0) {

        const emptyMessage = document.createElement("p");
        emptyMessage.textContent = "No subjects yet.";

        subjectList.appendChild(emptyMessage);
        return;
    }

    // Recorremos todas las asignaturas.
    for (let index = 0; index < subjects.length; index++) {

        const subject = subjects[index];

        // Creamos una tarjeta para la asignatura.
        const card = document.createElement("article");
        card.className = "student-card";

        // Mostramos el nombre.
        const name = document.createElement("strong");
        name.textContent = subject.name;

        // Convertimos el valor del enum a una etiqueta legible.
        const difficulty = document.createElement("p");

        if (subject.difficulty === "FACIL") {
            difficulty.textContent = "Difficulty: Easy";
        } else if (subject.difficulty === "MEDIA") {
            difficulty.textContent = "Difficulty: Medium";
        } else {
            difficulty.textContent = "Difficulty: Hard";
        }

        // Añadimos los elementos a la tarjeta.
        card.appendChild(name);
        card.appendChild(difficulty);

        // Añadimos la tarjeta al listado.
        subjectList.appendChild(card);
    }
}

// ============================================================
// REGISTRAR ASIGNATURAS: POST /subjects
// ============================================================

// ============================================================
// REGISTRAR ASIGNATURAS: POST /subjects
// ============================================================

async function saveSubject(event) {

    // Evitamos que el formulario recargue la página.
    event.preventDefault();

    // Obtenemos los datos del formulario.
    const name = subjectNameInput.value.trim();
    const difficulty = subjectDifficultyInput.value;

    // Comprobamos que el nombre no esté vacío.
    if (name === "") {
        showSubjectMessage("Please enter a subject name.", true);
        subjectNameInput.focus();
        return;
    }

    // Comprobamos que se haya seleccionado una dificultad.
    if (difficulty === "") {
        showSubjectMessage("Please select a difficulty.", true);
        subjectDifficultyInput.focus();
        return;
    }
    // Evitamos que se envíe el formulario varias veces
    saveSubjectButton.disabled = true;
    try {

        // Enviamos la asignatura a la API Java.
        const response = await fetch("/subjects", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                name: name,
                difficulty: difficulty
            })
        });

        // Si el servidor devuelve un error, mostramos su mensaje.
        if (!response.ok) {
            const errorData = await response.json();
            showSubjectMessage(errorData.error || "Could not save subject.", true);
            return;
        }

        // Limpiamos el formulario.
        subjectForm.reset();

        // Mostramos un mensaje de confirmación.
        showSubjectMessage("Subject saved successfully.", false);

        // Actualizamos el listado de asignaturas.
        await loadSubjects();

    } catch (error) {

        showSubjectMessage("Could not save the subject.", true);
    } finally {
        saveSubjectButton.disabled = false;
    }
}

// ============================================================
// MOSTRAR MENSAJES DE ASIGNATURAS
// ============================================================

function showSubjectMessage(text, isError) {

    subjectMessage.textContent = text;

    if (isError) {
        subjectMessage.classList.add("error");
    } else {
        subjectMessage.classList.remove("error");
    }
}

// ============================================================
// 5. MOSTRAR LOS ESTUDIANTES EN LA PÁGINA HTML
// ============================================================

/*
 * Recibe un array de estudiantes y genera los elementos HTML
 * necesarios para mostrarlos en pantalla.
 *
 * Esta función NO se comunica con Java.
 * Solo modifica el contenido de la página web.
 *
 * Esto se conoce como manipulación del DOM.
 */
async function renderStudents(students) {

    // Eliminamos los elementos anteriores de la lista.
    studentList.replaceChildren();

    // Comprobamos si el array está vacío.
    if (students.length === 0) {

        const emptyMessage = document.createElement("p");
        emptyMessage.textContent = "No students yet.";

        studentList.appendChild(emptyMessage);
        return;
    }

    // Recorremos todos los estudiantes.
    for (let index = 0; index < students.length; index++) {

        const student = students[index];

        // Creamos la tarjeta del estudiante.
        const card = document.createElement("article");
        card.className = "student-card";

        // Mostramos el nombre.
        const name = document.createElement("strong");
        name.textContent = student.name;

        // Mostramos las horas generales.
        const hours = document.createElement("p");
        hours.textContent = "Study hours: " + student.studyHours;

        // Consultamos las matrículas del estudiante.
        const enrollmentTitle = document.createElement("p");
        enrollmentTitle.textContent = "Enrolled subjects:";

        card.appendChild(name);
        card.appendChild(hours);
        card.appendChild(enrollmentTitle);

        try {

            const response = await fetch("/enrollments/" + student.id);

            if (response.ok) {

                const enrollments = await response.json();

                if (enrollments.length === 0) {

                    const noEnrollments = document.createElement("p");
                    noEnrollments.textContent = "No enrolled subjects.";
                    card.appendChild(noEnrollments);

                } else {

                    // Recorremos las matrículas del estudiante.
                    for (const enrollment of enrollments) {

                        // Buscamos el nombre de la asignatura.
                        const subject = currentSubjects.find(
                            subject => Number(subject.id) === Number(enrollment.subjectId)
                        );

                        const enrollmentInfo = document.createElement("p");

                        const subjectName = subject
                            ? subject.name
                            : "Subject " + enrollment.subjectId;

                        enrollmentInfo.textContent =
                            subjectName + ": " + enrollment.studyHours + " study hours";

                        card.appendChild(enrollmentInfo);
                    }
                }

            } else {

                const errorMessage = document.createElement("p");
                errorMessage.textContent = "Could not load enrolled subjects.";
                card.appendChild(errorMessage);
            }

        } catch (error) {

            const errorMessage = document.createElement("p");
            errorMessage.textContent = "Could not load enrolled subjects.";
            card.appendChild(errorMessage);
        }

        // Creamos la predicción.
        const prediction = document.createElement("p");
        prediction.className = "prediction";
        prediction.id = "prediction-" + student.id;

        // Creamos el contenedor de botones.
        const actions = document.createElement("div");
        actions.className = "student-actions";

        const editButton = createButton("Edit", student.id, startEdit);
        const deleteButton = createButton("Delete", student.id, deleteStudent);
        const predictionButton = createButton(
            "Predict grade",
            student.id,
            requestPrediction
        );

        actions.appendChild(editButton);
        actions.appendChild(deleteButton);
        actions.appendChild(predictionButton);

        // Terminamos de construir la tarjeta.
        card.appendChild(prediction);
        card.appendChild(actions);

        studentList.appendChild(card);
    }
}


// ============================================================
// 6. CREAR UN BOTÓN HTML
// ============================================================

/*
 * Función auxiliar que crea un botón.
 *
 * Parámetros:
 * label        -> texto del botón.
 * studentId    -> identificador del estudiante.
 * clickHandler -> función que se ejecutará al pulsarlo.
 */
function createButton(label, studentId, clickHandler) {

    // Creamos un elemento <button>.
    const button = document.createElement("button");

    // Evitamos que el botón envíe un formulario HTML.
    button.type = "button";

    // Establecemos el texto visible.
    button.textContent = label;

    // dataset permite almacenar información adicional
    // dentro de un elemento HTML mediante atributos data-*.
    //
    // Por ejemplo, para studentId = 3:
    // <button data-student-id="3">Edit</button>
    //
    // Posteriormente podremos recuperar este identificador
    // cuando el usuario pulse el botón.
    button.dataset.studentId = String(studentId);

    // Asociamos el evento click con la función recibida.
    //
    // Por ejemplo, startEdit, deleteStudent o requestPrediction.
    button.addEventListener("click", clickHandler);

    // Devolvemos el botón creado.
    return button;
}


// ============================================================
// 7. BUSCAR UN ESTUDIANTE EN EL ARRAY LOCAL
// ============================================================

/*
 * Busca un estudiante por su identificador dentro
 * del array currentStudents.
 *
 * IMPORTANTE:
 * Esta función NO consulta la API Java.
 * Busca únicamente en los datos que ya tenemos en el navegador.
 */
function findStudentById(studentId) {

    // Recorremos los estudiantes almacenados localmente.
    for (let index = 0; index < currentStudents.length; index++) {

        const student = currentStudents[index];

        // Convertimos el ID a texto para compararlo
        // con el identificador obtenido del botón HTML.
        if (String(student.id) === studentId) {

            // Devolvemos el estudiante encontrado.
            return student;
        }
    }

    // Si no encontramos ningún estudiante, devolvemos null.
    return null;
}


// ============================================================
// 8. EDITAR UN ESTUDIANTE
// ============================================================

/*
 * Prepara el formulario para modificar un estudiante.
 *
 * Esta función NO realiza todavía ninguna petición HTTP.
 *
 * Simplemente introduce los datos actuales del estudiante
 * en el formulario para que el usuario pueda modificarlos.
 */
async function startEdit(event) {
    const studentId = event.currentTarget.dataset.studentId;
    const student = findStudentById(studentId);

    if (student === null) {
        showMessage("Student not found.", true);
        return;
    }

    studentIdInput.value = student.id;
    nameInput.value = student.name;
    studyHoursInput.value = student.studyHours;

    // Cargamos el historial de matrículas del estudiante.
    try {
        const response = await fetch("/enrollments/" + student.id + "/history");

        if (!response.ok) {
            throw new Error("Could not load enrollment history.");
        }

        currentEditingEnrollments = await response.json();

    } catch (error) {
        showMessage("Could not load student enrollments.", true);
        return;
    }

    // Mostramos las opciones para añadir nuevas matrículas.
    enrollmentList.classList.remove("hidden");
    enrollmentCourse.classList.remove("hidden");
    enrollmentCourse.disabled = false;
    enrollmentCourse.required = false;

    formTitle.textContent = "Edit student";
    cancelEditButton.classList.remove("hidden");

    nameInput.focus();
}


// ============================================================
// 9. ELIMINAR UN ESTUDIANTE: DELETE /students/{id}
// ============================================================

/*
 * Solicita a la API Java que elimine un estudiante.
 *
 * Ejemplo:
 * DELETE http://localhost:8080/students/1
 */
async function deleteStudent(event) {

    // Recuperamos el ID del estudiante asociado al botón.
    const studentId = event.currentTarget.dataset.studentId;

    try {

        // Enviamos una petición HTTP DELETE a Java.
        const response = await fetch(
            "/students/" + studentId,
            {
                method: "DELETE"
            }
        );

        // Comprobamos si la operación tuvo éxito.
        if (!response.ok) {
            await showApiError(response);
            return;
        }

        // Informamos al usuario.
        showMessage("Student deleted.", false);

        // Actualizamos la lista de estudiantes.
        await loadStudents();

    } catch (error) {

        // Mostramos un error si falla la comunicación.
        showMessage("Could not delete the student.", true);
    }
}


// ============================================================
// 10. SOLICITAR UNA PREDICCIÓN
// ============================================================

/*
 * Solicita la predicción de nota para un estudiante.
 *
 * Petición del navegador:
 * GET /students/{id}/prediction
 *
 * FLUJO COMPLETO:
 *
 * 1. JavaScript solicita la predicción a la API Java.
 * 2. StudentController recibe la petición.
 * 3. StudentService busca los datos del estudiante.
 * 4. PredictionClient realiza una petición POST a Python.
 * 5. Python calcula la nota mediante la fórmula ficticia.
 * 6. Python devuelve el resultado a Java.
 * 7. Java devuelve una respuesta JSON al navegador.
 * 8. JavaScript muestra la nota en el HTML.
 *
 * IMPORTANTE:
 * El navegador no conoce ni necesita conocer
 * cómo está implementado el servicio Python.
 */
async function requestPrediction(event) {

    // Recuperamos el identificador del estudiante.
    const studentId = event.currentTarget.dataset.studentId;

    // Localizamos el elemento HTML donde mostraremos
    // el resultado de la predicción.
    const result = document.getElementById(
        "prediction-" + studentId
    );

    // Mostramos un mensaje temporal mientras se calcula.
    result.textContent = "Requesting prediction...";

    try {

        // Solicitamos la predicción al backend Java.
        //
        // Aunque Python calcule la nota, el navegador
        // únicamente se comunica con Java.
        const response = await fetch(
            "/students/" + studentId + "/prediction"
        );

        // Comprobamos si Java ha devuelto un error HTTP.
        //
        // Por ejemplo:
        // 404 -> estudiante inexistente.
        // 503 -> servicio Python no disponible.
        if (!response.ok) {

            // Interpretamos el JSON con el mensaje de error.
            const errorData = await response.json();

            // Mostramos el mensaje recibido.
            result.textContent = errorData.error;
            return;
        }

        // Convertimos el JSON de respuesta a un objeto JavaScript.
        //
        // Por ejemplo:
        // {"predictedGrade":7.5}
        const prediction = await response.json();

        // Mostramos la nota estimada en la página.
        result.textContent =
            "Predicted grade: " + prediction.predictedGrade;

    } catch (error) {

        // Error de comunicación o procesamiento de la respuesta.
        result.textContent = "Could not request a prediction.";
    }
}



// ============================================================
// 11. RESTAURAR EL FORMULARIO
// ============================================================

/*
 * Devuelve el formulario a su estado inicial,
 * preparado para registrar un nuevo estudiante.
 */
function resetForm() {

    // Restauramos los valores iniciales de los campos.
    form.reset();

    // Eliminamos el identificador del estudiante.
    // Esto permite que saveStudent() vuelva a utilizar POST.
    studentIdInput.value = "";

    // Restauramos el título del formulario.
    formTitle.textContent = "Add student";

    // Ocultamos el botón de cancelar edición.
    cancelEditButton.classList.add("hidden");

    // Restauramos las opciones de matrícula.
    enrollmentList.classList.remove("hidden");
    enrollmentCourse.classList.remove("hidden");
    enrollmentCourse.disabled = false;
    enrollmentCourse.required = true;

    // Eliminamos las opciones de matrícula anteriores.
    enrollmentList.replaceChildren();

    // Limpiamos el historial del estudiante que se estaba editando.
    currentEditingEnrollments = [];
}


// ============================================================
// 12. MOSTRAR ERRORES DEVUELTOS POR LA API
// ============================================================

/*
 * Recibe una respuesta HTTP de error y muestra
 * el mensaje proporcionado por el backend Java.
 *
 * Ejemplo de respuesta:
 *
 * HTTP/1.1 400 Bad Request
 *
 * {
 *   "error": "Invalid study hours"
 * }
 */
async function showApiError(response) {

    // Extraemos el objeto JSON que contiene el error.
    const errorData = await response.json();

    // Mostramos el mensaje recibido del servidor.
    showMessage(errorData.error, true);
}


// ============================================================
// 13. MOSTRAR MENSAJES EN LA INTERFAZ
// ============================================================

/*
 * Muestra un mensaje informativo o de error.
 *
 * Parámetros:
 * text    -> contenido del mensaje.
 * isError -> true si es un error; false en caso contrario.
 */
function showMessage(text, isError) {

    // Modificamos el texto del elemento HTML correspondiente.
    message.textContent = text;

    if (isError) {

        // Añadimos la clase CSS "error".
        // Esta clase permite aplicar un estilo visual diferente.
        message.classList.add("error");

    } else {

        // Eliminamos la clase CSS de error.
        message.classList.remove("error");
    }
}

// ============================================================
// CREAR BOTONES PARA LOS CURSOS
// ============================================================

function createCourseButton(label, courseId, clickHandler) {

    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    button.dataset.courseId = String(courseId);

    button.addEventListener("click", clickHandler);

    return button;
}

// ============================================================
// MOSTRAR CURSOS Y SUS ASIGNATURAS
// ============================================================

async function renderCourses(courses) {

    // Limpiamos el listado anterior.
    courseList.replaceChildren();

    // Comprobamos si no hay cursos.
    if (courses.length === 0) {
        const emptyMessage = document.createElement("p");
        emptyMessage.textContent = "No courses yet.";
        courseList.appendChild(emptyMessage);
        return;
    }

    // Recorremos los cursos recibidos del servidor.
    for (const course of courses) {

        const card = document.createElement("article");
        card.className = "student-card";

        const name = document.createElement("strong");
        name.textContent = course.name;

        const dates = document.createElement("p");
        dates.textContent =
            "From " + course.startDate + " to " + course.endDate;

        // Creamos el apartado de asignaturas.
        const subjectsTitle = document.createElement("h3");
        subjectsTitle.textContent = "Subjects";

        const subjectsList = document.createElement("ul");
        let relations = [];

        // Consultamos las asignaturas asociadas a este curso.
        try {
            const response = await fetch(
                "/courses/" + course.id + "/subjects"
            );

            if (!response.ok) {
                throw new Error("Could not load course subjects");
            }

            relations = await response.json();

            if (relations.length === 0) {
                const emptySubject = document.createElement("li");
                emptySubject.textContent = "No subjects assigned.";
                subjectsList.appendChild(emptySubject);
            } else {
                for (const relation of relations) {

                    const subject = currentSubjects.find(
                        subject => Number(subject.id) === Number(relation.subjectId)
                    );

                    const item = document.createElement("li");

                    const subjectName = document.createElement("span");
                    subjectName.textContent = subject
                        ? subject.name
                        : "Subject " + relation.subjectId;

                    const removeButton = document.createElement("button");
                    removeButton.type = "button";
                    removeButton.textContent = "Remove";
                    removeButton.dataset.courseId = course.id;
                    removeButton.dataset.subjectId = relation.subjectId;
                    removeButton.addEventListener("click", removeSubjectFromCourse);

                    item.appendChild(subjectName);
                    item.appendChild(removeButton);

                    subjectsList.appendChild(item);
                }
            }

        } catch (error) {
            const errorItem = document.createElement("li");
            errorItem.textContent = "Could not load subjects.";
            subjectsList.appendChild(errorItem);
        }

        // Botones para editar y eliminar.
        const actions = document.createElement("div");
        actions.className = "student-actions";

        const editButton = createCourseButton(
            "Edit",
            course.id,
            startCourseEdit
        );

        const deleteButton = createCourseButton(
            "Delete",
            course.id,
            deleteCourse
        );

        actions.appendChild(editButton);
        actions.appendChild(deleteButton);

        // Añadimos todos los elementos a la tarjeta.
        card.appendChild(name);
        card.appendChild(dates);
        card.appendChild(subjectsTitle);
        card.appendChild(subjectsList);
        // Selector para añadir asignaturas al curso.
        const subjectSelect = document.createElement("select");

        const defaultOption = document.createElement("option");
        defaultOption.value = "";
        defaultOption.textContent = "Select a subject";
        subjectSelect.appendChild(defaultOption);

        // Obtenemos las asignaturas que todavía no pertenecen al curso.
        const assignedIds = relations.map(relation => relation.subjectId);

        const availableSubjects = currentSubjects.filter(subject =>
            subject.active && !assignedIds.includes(subject.id)
        );

        for (const subject of availableSubjects) {
            const option = document.createElement("option");
            option.value = subject.id;
            option.textContent = subject.name;
            subjectSelect.appendChild(option);
        }

        // Botón para añadir la asignatura.
        const addSubjectButton = document.createElement("button");
        addSubjectButton.type = "button";
        addSubjectButton.textContent = "Add subject";
        addSubjectButton.dataset.courseId = course.id;
        addSubjectButton.addEventListener("click", addSubjectToCourse);

        card.appendChild(subjectSelect);
        card.appendChild(addSubjectButton);
                card.appendChild(actions);

        courseList.appendChild(card);
    }
}

// ============================================================
// MOSTRAR MENSAJES DE CURSOS
// ============================================================

function showCourseMessage(text, isError) {

    courseMessage.textContent = text;

    if (isError) {
        courseMessage.classList.add("error");
    } else {
        courseMessage.classList.remove("error");
    }
}

// ============================================================
// CREAR O ACTUALIZAR CURSOS: POST / PUT
// ============================================================

async function saveCourse(event) {

    console.log("Se ha ejecutado saveCourse");
    // Evitamos que el formulario recargue la página.
    event.preventDefault();

    // Obtenemos los datos del formulario.
    const id = courseIdInput.value;
    const name = courseNameInput.value.trim();
    const startDate = courseStartDateInput.value;
    const endDate = courseEndDateInput.value;

    // Comprobamos que la fecha final sea posterior a la inicial.
    if (endDate <= startDate) {
        showCourseMessage("End date must be after start date.", true);
        return;
    }

    // Construimos el objeto que enviaremos a Java.
    const course = {
        name: name,
        startDate: startDate,
        endDate: endDate
    };

    // Decidimos si creamos o actualizamos.
    const url = id === "" ? "/courses" : "/courses/" + id;
    const method = id === "" ? "POST" : "PUT";

    const saveButton = document.getElementById("save-course");
    saveButton.disabled = true;

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(course)
        });

        if (!response.ok) {
            const errorData = await response.json();
            showCourseMessage(
                errorData.error || "Could not save course.",
                true
            );
            return;
        }

        // Restauramos el formulario.
        resetCourseForm();

        if (id === "") {
            showCourseMessage("Course created successfully.", false);
        } else {
            showCourseMessage("Course updated successfully.", false);
        }

        // Actualizamos la lista de cursos.
        await loadCourses();

    } catch (error) {
        showCourseMessage("Could not save the course.", true);
    } finally {
        saveButton.disabled = false;
    }
}

// ============================================================
// PREPARAR LA EDICIÓN DE UN CURSO
// ============================================================

function startCourseEdit(event) {

    const courseId = event.currentTarget.dataset.courseId;

    // Buscamos el curso en la lista local.
    const course = currentCourses.find(
        course => String(course.id) === courseId
    );

    if (!course) {
        showCourseMessage("Course not found.", true);
        return;
    }

    // Rellenamos el formulario con sus datos.
    courseIdInput.value = course.id;
    courseNameInput.value = course.name;
    courseStartDateInput.value = course.startDate;
    courseEndDateInput.value = course.endDate;

    courseFormTitle.textContent = "Edit course";
    cancelCourseEditButton.classList.remove("hidden");

    courseNameInput.focus();
}


// ============================================================
// RESTAURAR EL FORMULARIO DE CURSOS
// ============================================================

function resetCourseForm() {

    courseForm.reset();

    courseIdInput.value = "";
    courseFormTitle.textContent = "Add course";

    cancelCourseEditButton.classList.add("hidden");
}

// ============================================================
// ELIMINAR UN CURSO: DELETE /courses/{id}
// ============================================================

async function deleteCourse(event) {

    const courseId = event.currentTarget.dataset.courseId;

    // Pedimos confirmación antes de eliminar.
    if (!confirm("Are you sure you want to delete this course?")) {
        return;
    }

    try {
        const response = await fetch("/courses/" + courseId, {
            method: "DELETE"
        });

        if (!response.ok) {
            const errorData = await response.json();

            showCourseMessage(
                errorData.error || "Could not delete course.",
                true
            );
            return;
        }

        showCourseMessage("Course deleted successfully.", false);

        // Actualizamos la lista.
        await loadCourses();

    } catch (error) {
        showCourseMessage("Could not delete the course.", true);
    }
}

// ============================================================
// AÑADIR UNA ASIGNATURA A UN CURSO
// ============================================================

async function addSubjectToCourse(event) {

    const courseId = event.currentTarget.dataset.courseId;

    // Obtenemos el selector de asignaturas de esta tarjeta.
    const card = event.currentTarget.closest(".student-card");
    const subjectSelect = card.querySelector("select");

    const subjectId = subjectSelect.value;

    if (subjectId === "") {
        showCourseMessage("Select a subject first.", true);
        return;
    }

    try {
        const response = await fetch(
            "/courses/" + courseId + "/subjects",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    subjectId: Number(subjectId)
                })
            }
        );

        if (!response.ok) {
            const errorData = await response.json();

            showCourseMessage(
                errorData.error || "Could not add subject.",
                true
            );
            return;
        }

        showCourseMessage("Subject added successfully.", false);

        // Recargamos los cursos para actualizar las asignaturas.
        await loadCourses();

    } catch (error) {
        showCourseMessage("Could not add subject to course.", true);
    }
}

// ============================================================
// QUITAR UNA ASIGNATURA DE UN CURSO
// ============================================================

async function removeSubjectFromCourse(event) {

    const courseId = event.currentTarget.dataset.courseId;
    const subjectId = event.currentTarget.dataset.subjectId;

    // Pedimos confirmación antes de quitar la asignatura.
    if (!confirm("Are you sure you want to remove this subject from the course?")) {
        return;
    }

    try {
        const response = await fetch(
            "/courses/" + courseId + "/subjects/" + subjectId,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            const errorData = await response.json();

            showCourseMessage(
                errorData.error || "Could not remove subject.",
                true
            );
            return;
        }

        showCourseMessage("Subject removed successfully.", false);

        // Actualizamos los cursos y sus asignaturas.
        await loadCourses();

    } catch (error) {
        showCourseMessage("Could not remove subject from course.", true);
    }
}

// Carga las asignaturas asociadas al curso seleccionado.
async function loadEnrollmentSubjects() {
    const courseId = enrollmentCourse.value;
    enrollmentList.replaceChildren();

    if (courseId === "") {
        return;
    }

    try {
        const response = await fetch("/courses/" + courseId + "/subjects");

        if (!response.ok) {
            throw new Error("Could not load course subjects.");
        }

        const relations = await response.json();

        let subjects = currentSubjects.filter(subject =>
            subject.active &&
            relations.some(relation =>
                Number(relation.subjectId) === Number(subject.id)
            )
        );

        // Al editar, excluimos las asignaturas ya matriculadas
        // en el curso académico seleccionado.
        if (studentIdInput.value !== "") {
            const course = currentCourses.find(
                course => String(course.id) === courseId
            );

            if (course !== undefined) {
                subjects = subjects.filter(subject =>
                    !currentEditingEnrollments.some(enrollment =>
                        Number(enrollment.subjectId) === Number(subject.id) &&
                        enrollment.academicYear === course.name
                    )
                );
            }
        }

        renderEnrollmentOptions(subjects);

    } catch (error) {
        showMessage("Could not load course subjects.", true);
    }
}

// ============================================================
// CARGAR ESTUDIANTES EN EL SELECTOR DEL HISTORIAL
// ============================================================

function loadHistoryStudents() {

    historyStudent.replaceChildren(
        new Option("Select a student", "")
    );

    for (const student of currentStudents) {
        historyStudent.appendChild(
            new Option(student.name, student.id)
        );
    }
}

function loadReportStudents() {
    reportStudent.replaceChildren(
        new Option("Select a student", "")
    );

    for (const student of currentStudents) {
        reportStudent.appendChild(
            new Option(student.name, student.id)
        );
    }
}

// ============================================================
// CARGAR HISTORIAL ACADÉMICO DE UN ESTUDIANTE
// ============================================================

async function loadStudentHistory() {

    const studentId = historyStudent.value;

    historyList.replaceChildren();
    historyMessage.textContent = "";

    if (!studentId) {
        return;
    }

    try {
        const response = await fetch(
            `/enrollments/${studentId}/history`
        );

        if (!response.ok) {
            throw new Error("Could not load academic history");
        }

        const enrollments = await response.json();

        if (enrollments.length === 0) {
            historyMessage.textContent = "No academic history found.";
            return;
        }

        // Agrupar matrículas por curso académico
        const enrollmentsByCourse = {};

        for (const enrollment of enrollments) {

            const course = enrollment.academicYear;

            if (!enrollmentsByCourse[course]) {
                enrollmentsByCourse[course] = [];
            }

            enrollmentsByCourse[course].push(enrollment);
        }

        // Mostrar cada curso y sus matrículas
        for (const course of Object.keys(enrollmentsByCourse)) {

            const courseTitle = document.createElement("h3");
            courseTitle.textContent = course;
            historyList.appendChild(courseTitle);

            for (const enrollment of enrollmentsByCourse[course]) {

                const subject = currentSubjects.find(
                    subject => subject.id === enrollment.subjectId
                );

                const subjectName = subject
                    ? subject.name
                    : `Subject ${enrollment.subjectId}`;

                const item = document.createElement("p");

                const gradeText = enrollment.grade === null
                    || enrollment.grade === undefined
                    ? "Sin calificar"
                    : enrollment.grade;

                item.textContent =
                    `${subjectName} - ${enrollment.studyHours} hours - Grade: ${gradeText}`;

                historyList.appendChild(item);
                const gradeButton = document.createElement("button");

                gradeButton.textContent =
                    enrollment.grade === null || enrollment.grade === undefined
                        ? "Add grade"
                        : "Edit grade";

                gradeButton.addEventListener("click", () => {
                    editEnrollmentGrade(enrollment);
                });

                historyList.appendChild(gradeButton);
                const predictionButton = document.createElement("button");
                predictionButton.textContent = "Predict grade";

                const predictionResult = document.createElement("p");

                predictionButton.addEventListener("click", () => {
                    requestEnrollmentPrediction(enrollment, predictionResult);
                });

                historyList.appendChild(predictionButton);
                historyList.appendChild(predictionResult);
            }
        }

    } catch (error) {
        historyMessage.textContent =
            "Error loading academic history.";
        console.error(error);
    }
}

async function requestEnrollmentPrediction(enrollment, result) {

    const strategy = predictionStrategy.value;

    result.textContent = "Calculating prediction...";

    try {
        const response = await fetch(
            `/students/${enrollment.studentId}/prediction/${enrollment.subjectId}/${encodeURIComponent(enrollment.academicYear)}?strategy=${strategy}`
        );

        if (response.status === 404) {
            result.textContent =
                "Cannot calculate prediction: this enrollment is inactive or does not exist.";
            return;
        }

        if (!response.ok) {
            throw new Error("Could not calculate prediction.");
        }

        const prediction = await response.json();

        result.textContent =
            `Predicted grade: ${prediction.predictedGrade} - Strategy: ${prediction.strategy}`;

    } catch (error) {
        result.textContent = "Error calculating prediction.";
        console.error(error);
    }
}

// ============================================================
// AÑADIR O MODIFICAR LA NOTA DE UNA MATRÍCULA
// ============================================================

async function editEnrollmentGrade(enrollment) {

    const currentGrade = enrollment.grade ?? "";

    const input = prompt(
        "Enter a grade between 0 and 10:",
        currentGrade
    );

    // Si el usuario cancela, no hacemos nada
    if (input === null) {
        return;
    }

    const grade = Number(input);

    // Validar la nota
    if (input.trim() === "" || !Number.isFinite(grade)
            || grade < 0 || grade > 10) {
        alert("The grade must be a number between 0 and 10.");
        return;
    }

    try {
        const response = await fetch(
            `/enrollments/${enrollment.studentId}/${enrollment.subjectId}/${encodeURIComponent(enrollment.academicYear)}/grade`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ grade: grade })
            }
        );

        if (!response.ok) {
            throw new Error("Could not save grade");
        }

        alert("Grade saved successfully.");

        // Volver a cargar el historial para mostrar la nota actualizada
        await loadStudentHistory();

    } catch (error) {
        alert("Error saving grade.");
        console.error(error);
    }
}

async function downloadAcademicReport(format) {
    const studentId = reportStudent.value;

    reportMessage.textContent = "";
    reportMessage.classList.remove("error");

    if (!studentId) {
        showReportMessage("Please select a student.", true);
        return;
    }

    const button = format === "CSV"
        ? downloadCsvButton
        : downloadJsonButton;

    button.disabled = true;

    try {
        const response = await fetch(
            `/reports/${studentId}/${format}`
        );

        if (!response.ok) {
            let errorMessage = "Could not generate the report.";

            try {
                const errorData = await response.json();
                errorMessage = errorData.error || errorMessage;
            } catch (error) {
                // La respuesta puede no estar en formato JSON.
            }

            showReportMessage(errorMessage, true);
            return;
        }

        const blob = await response.blob();
        const downloadUrl = window.URL.createObjectURL(blob);

        const link = document.createElement("a");
        link.href = downloadUrl;
        link.download = `academic-report.${format.toLowerCase()}`;

        document.body.appendChild(link);
        link.click();
        link.remove();

        window.URL.revokeObjectURL(downloadUrl);

        showReportMessage(
            `${format} report downloaded successfully.`,
            false
        );

    } catch (error) {
        showReportMessage(
            "Could not connect to the report service.",
            true
        );
    } finally {
        button.disabled = false;
    }
}

function showReportMessage(message, isError) {
    reportMessage.textContent = message;

    if (isError) {
        reportMessage.classList.add("error");
    } else {
        reportMessage.classList.remove("error");
    }
}

// ============================================================
// CONSULTAR NOTIFICACIONES: GET /notifications
// ============================================================

async function loadNotifications() {

    notificationMessage.textContent = "";
    notificationMessage.classList.remove("error");

    try {
        const response = await fetch("/notifications");

        if (!response.ok) {
            throw new Error("Could not load notifications");
        }

        const notifications = await response.json();

        renderNotifications(notifications);

    } catch (error) {
        notificationList.replaceChildren();
        notificationMessage.textContent =
            "Could not load notifications.";
        notificationMessage.classList.add("error");
    }
}


function renderNotifications(notifications) {

    notificationList.replaceChildren();

    if (notifications.length === 0) {
        notificationMessage.textContent =
            "No notifications yet.";
        return;
    }

    for (const notification of notifications) {

        const card = document.createElement("article");
        card.className = "student-card";

        const title = document.createElement("h3");
        title.textContent = notification.type.replaceAll("_", " ");

        const description = document.createElement("p");
        description.textContent = notification.description;

        const details = document.createElement("p");
        details.textContent =
            `Student ID: ${notification.studentId}`;

        if (notification.subjectId !== null) {
            details.textContent +=
                ` | Subject ID: ${notification.subjectId}`;
        }

        if (notification.academicYear) {
            details.textContent +=
                ` | Academic year: ${notification.academicYear}`;
        }

        if (notification.grade != null) details.textContent += ` | Grade: ${notification.grade}`;

        const timestamp = document.createElement("p");
        timestamp.textContent =
            `Date: ${new Date(notification.timestamp).toLocaleString()}`;

        card.append(title, description, details, timestamp);
        notificationList.appendChild(card);
    }
}
