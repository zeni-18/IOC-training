
const addStudentBtn = document.getElementById("addStudentBtn");
const studentModal = document.getElementById("studentModal");
const cancelBtn = document.getElementById("cancelBtn");
const studentForm = document.getElementById("studentForm");

const studentTableBody = document.getElementById("studentTableBody");
const searchInput = document.getElementById("searchInput");
const departmentFilter = document.getElementById("departmentFilter");

// Basic authentication
const username = "admin";
const password = "admin123";

const authHeader = "Basic " + btoa(username + ":" + password);

let students = [];

// Fetch students from backend
async function loadStudents() {
    try {
        const response = await fetch("/students", {
            headers: {
                "Authorization": authHeader
            }
        });

        if (!response.ok) {
            throw new Error("Failed to fetch students");
        }

        students = await response.json();

        displayStudents(students);
        updateStats();
        updateDepartmentFilter();

    } catch (error) {
        console.error(error);

        studentTableBody.innerHTML =
            `<tr><td colspan="5">Failed to load students</td></tr>`;
    }
}

// Display students in table
function displayStudents(data) {
    studentTableBody.innerHTML = "";

    if (data.length === 0) {
        studentTableBody.innerHTML =
            `<tr><td colspan="5">No students found</td></tr>`;
        return;
    }

    data.forEach(student => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${student.id ?? ""}</td>
            <td>${student.name ?? ""}</td>
            <td>${student.department ?? ""}</td>
            <td>${student.age ?? ""}</td>
            <td>
                <button class="edit-btn" data-id="${student.id}">Edit</button>
                <button class="delete-btn" data-id="${student.id}">Delete</button>
            </td>
        `;

        studentTableBody.appendChild(row);
    });
}

// Update dashboard statistics
function updateStats() {
    document.getElementById("totalStudents").textContent = students.length;

    const departments = [...new Set(students.map(s => s.department))];

    document.getElementById("totalDepartments").textContent =
        departments.length;

    const averageAge = students.length
        ? (students.reduce((total, s) => total + Number(s.age), 0)
            / students.length).toFixed(1)
        : 0;

    document.getElementById("averageAge").textContent = averageAge;
}

// Update department dropdown
function updateDepartmentFilter() {
    const departments = [...new Set(students.map(s => s.department))];

    departmentFilter.innerHTML =
        `<option value="">All Departments</option>`;

    departments.forEach(department => {
        departmentFilter.innerHTML += `
            <option value="${department}">${department}</option>
        `;
    });
}

// Search and department filtering
function filterStudents() {
    const searchText = searchInput.value.toLowerCase();
    const selectedDepartment = departmentFilter.value;

    const filteredStudents = students.filter(student => {
        const matchesName = student.name.toLowerCase().includes(searchText);

        const matchesDepartment = selectedDepartment === ""
            || student.department === selectedDepartment;

        return matchesName && matchesDepartment;
    });

    displayStudents(filteredStudents);
}

// Search event
searchInput.addEventListener("input", filterStudents);

// Department filter event
departmentFilter.addEventListener("change", filterStudents);

// Open Add Student modal
addStudentBtn.addEventListener("click", function () {
    studentForm.reset();

    document.getElementById("studentId").value = "";
    document.getElementById("modalTitle").textContent = "Add Student";

    studentModal.style.display = "flex";
});

// Edit Student
studentTableBody.addEventListener("click", async function (event) {

    // EDIT
    const editButton = event.target.closest(".edit-btn");

    if (editButton) {
        const studentId = editButton.dataset.id;

        const student = students.find(s => s.id === studentId);

        if (!student) {
            alert("Student not found!");
            return;
        }

        document.getElementById("studentId").value = student.id;
        document.getElementById("name").value = student.name;
        document.getElementById("department").value = student.department;
        document.getElementById("age").value = student.age;

        document.getElementById("modalTitle").textContent = "Edit Student";

        studentModal.style.display = "flex";
        return;
    }

    // DELETE
    const deleteButton = event.target.closest(".delete-btn");

    if (deleteButton) {
        const studentId = deleteButton.dataset.id;

        const confirmDelete = confirm(
            "Are you sure you want to delete this student?"
        );

        if (!confirmDelete) {
            return;
        }

        try {
            const response = await fetch(`/students/${studentId}`, {
                method: "DELETE",
                headers: {
                    "Authorization": authHeader
                }
            });

            if (!response.ok) {
                throw new Error("Failed to delete student");
            }

            alert("Student deleted successfully!");

            await loadStudents();

        } catch (error) {
            console.error(error);
            alert("Failed to delete student!");
        }
    }
});

// Close modal
cancelBtn.addEventListener("click", function () {
    studentModal.style.display = "none";
});

// Close modal when clicking outside
studentModal.addEventListener("click", function (event) {
    if (event.target === studentModal) {
        studentModal.style.display = "none";
    }
});

// Add or Update Student
studentForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const studentId = document.getElementById("studentId").value;

    const student = {
        name: document.getElementById("name").value.trim(),
        department: document.getElementById("department").value.trim(),
        age: Number(document.getElementById("age").value)
    };

    try {
        let response;

        if (studentId) {
            // UPDATE - PUT
            response = await fetch(`/students/${studentId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": authHeader
                },
                body: JSON.stringify(student)
            });
        } else {
            // CREATE - POST
            response = await fetch("/students", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": authHeader
                },
                body: JSON.stringify(student)
            });
        }

        if (!response.ok) {
            throw new Error("Failed to save student");
        }

        alert(studentId
            ? "Student updated successfully!"
            : "Student added successfully!");

        studentModal.style.display = "none";
        studentForm.reset();

        await loadStudents();

    } catch (error) {
        console.error(error);
        alert("Failed to save student!");
    }
});

// Load students when page opens
loadStudents();
