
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
// Elementos del formulario de asignaturas
const subjectForm = document.getElementById("subject-form");
const subjectNameInput = document.getElementById("subject-name");
const subjectDifficultyInput = document.getElementById("subject-difficulty");
const saveSubjectButton = document.getElementById("save-subject");
const subjectList = document.getElementById("subject-list");
const subjectMessage = document.getElementById("subject-message");

// Lista de asignaturas obtenidas del servidor
let currentSubjects = [];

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
// Cuando el usuario envía el formulario, llamamos a saveStudent.
form.addEventListener("submit", saveStudent);
// Cuando se envía el formulario de asignaturas
subjectForm.addEventListener("submit", saveSubject);

// Cuando pulsa el botón de cancelar, restauramos el formulario.
cancelEditButton.addEventListener("click", resetForm);

// Al cargar la página, primero obtenemos las asignaturas
// y después los estudiantes con sus respectivas matrículas.
async function initializePage() {
    await loadSubjects();
    await loadStudents();
}

initializePage();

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

        // Guardamos la lista recibida en una variable local.
        currentStudents = students;

        // Llamamos a la función encargada de mostrar
        // los estudiantes en el HTML.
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
 */
async function saveStudent(event) {

    // Cuando enviamos un formulario HTML, el navegador
    // normalmente recarga la página.
    //
    // preventDefault() evita ese comportamiento para que
    // podamos gestionar el envío desde JavaScript.
    event.preventDefault();

    // Obtenemos el ID del estudiante.
    // Si está vacío, estamos creando uno nuevo.
    const id = studentIdInput.value;

    // Las matrículas solo se gestionan al crear un estudiante.
    let selectedEnrollments = [];

    if (id === "") {

        selectedEnrollments = getSelectedEnrollments();

        if (selectedEnrollments === null) {
            showMessage("Enter valid study hours for each selected subject.", true);
            return;
        }

        if (selectedEnrollments.length === 0) {
            showMessage("Select at least one subject.", true);
            return;
        }
    }


    // Construimos un objeto JavaScript con los datos del formulario.
    const student = {

        // trim() elimina los espacios iniciales y finales.
        name: nameInput.value.trim(),

        // Los campos HTML devuelven texto.
        // Number() convierte ese texto a un número.
        studyHours: Number(studyHoursInput.value)
    };

    // Variables que utilizaremos para construir la petición.
    let url;
    let method;

    // Decidimos qué operación HTTP necesitamos realizar.
    if (id === "") {

        // Crear un nuevo estudiante.
        url = "/students";
        method = "POST";

    } else {

        // Modificar un estudiante existente.
        url = "/students/" + id;
        method = "PUT";
    }

    try {

        // Enviamos una petición HTTP a la API Java.
        const response = await fetch(url, {

            // Método HTTP seleccionado anteriormente.
            method: method,

            // Indicamos que el cuerpo contiene información JSON.
            headers: {
                "Content-Type": "application/json"
            },

            // JSON.stringify() convierte un objeto JavaScript
            // en una cadena de texto JSON.
            //
            // Ejemplo:
            // {"name":"Ana","studyHours":5}
            //
            // Este texto será enviado en el cuerpo de la petición.
            body: JSON.stringify(student)
        });

        // response.ok es true si el servidor devuelve
        // un código HTTP de éxito (entre 200 y 299).
        //
        // Por ejemplo:
        // 201 Created -> estudiante creado correctamente.
        // 400 Bad Request -> los datos no son válidos.
        if (!response.ok) {
    await showApiError(response);
    return;
}

let savedStudent = null;
let enrollmentErrors = false;

// Solo recuperamos el estudiante y creamos matrículas
// cuando registramos un estudiante nuevo.
if (id === "") {

    // Recogemos el estudiante guardado, incluido su ID.
    savedStudent = await response.json();

    // Obtenemos el curso académico actual.
    const academicYear = getCurrentAcademicYear();

    // Creamos las matrículas seleccionadas.
    for (const enrollment of selectedEnrollments) {

        const enrollmentResponse = await fetch("/enrollments", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                studentId: savedStudent.id,
                subjectId: enrollment.subjectId,
                academicYear: academicYear,
                studyHours: enrollment.studyHours
            })
        });

        if (!enrollmentResponse.ok) {
            enrollmentErrors = true;
        }
    }
}

resetForm();

if (id !== "") {

    showMessage("Student updated.", false);

} else if (enrollmentErrors) {

    showMessage(
        "Student saved, but some enrollments could not be created.",
        true
    );

} else {

    showMessage("Student and enrollments saved.", false);
}

await loadStudents();

    } catch (error) {

        // Error de comunicación con el servidor.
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
        renderEnrollmentOptions(activeSubjects);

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
function startEdit(event) {

    // Obtenemos el ID almacenado en el botón pulsado.
    //
    // currentTarget representa el elemento que tiene
    // asociado el evento, en este caso el botón.
    const studentId = event.currentTarget.dataset.studentId;

    // Buscamos el estudiante en el array local.
    const student = findStudentById(studentId);

    // Comprobamos si existe.
    if (student === null) {
        showMessage("Student not found.", true);
        return;
    }

    // Rellenamos el formulario con sus datos.
    studentIdInput.value = student.id;
    nameInput.value = student.name;
    // Ocultamos las opciones de matrícula durante la edición.
    enrollmentList.classList.add("hidden");

    // Cambiamos el título para indicar que estamos editando.
    formTitle.textContent = "Edit student";

    // Mostramos el botón para cancelar la edición.
    cancelEditButton.classList.remove("hidden");

    // Situamos el cursor en el campo del nombre.
    nameInput.focus();

    // Cuando el usuario guarde el formulario,
    // saveStudent() detectará que existe un ID
    // y realizará una petición PUT.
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
    //
    // Esto es importante porque saveStudent() utiliza
    // este valor para decidir entre POST y PUT.
    studentIdInput.value = "";

    // Restauramos el título del formulario.
    formTitle.textContent = "Add student";

    // Ocultamos el botón de cancelar edición.
    cancelEditButton.classList.add("hidden");
    // Volvemos a mostrar las opciones de matrícula.
    enrollmentList.classList.remove("hidden");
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
