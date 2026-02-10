import { fetchAllStudents, createStudent } from './api.js';
import { Student } from './types.js';

// --- View Logic ---

async function loadStudents() {
  const el = document.getElementById('studentsList')!;
  el.textContent = 'Loading...';
  
  try {
    const data = await fetchAllStudents();
    renderStudents(data);
  } catch (err: any) {
    el.innerHTML = `<div class="error">${err.message}</div>`;
  }
}

function renderStudents(students: Student[]) {
  const el = document.getElementById('studentsList')!;
  
  if (students.length === 0) {
    el.innerHTML = '<i>No students found</i>';
    return;
  }

  const html = `
    <table class="students-table">
      <thead>
        <tr>
          <th>Name</th>
          <th>Grade</th>
          <th>School</th>
          <th>Student ID</th>
        </tr>
      </thead>
      <tbody>
        ${students.map(s => `
          <tr>
            <td>${escapeHtml(s.name)}</td>
            <td>${escapeHtml(s.grade)}</td>
            <td>${escapeHtml(s.school)}</td>
            <td>${s.id}</td>
          </tr>
        `).join('')}
      </tbody>
    </table>
  `;

  el.innerHTML = html;
}

function escapeHtml(s: string) {
  return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}



document.addEventListener('DOMContentLoaded', () => {
  
  loadStudents();

  
  const form = document.getElementById('addStudentForm') as HTMLFormElement;
  const errorDiv = document.getElementById("formError") as HTMLDivElement;
  const savedDetails = document.getElementById("savedDetails") as HTMLDivElement;
  const msg = document.getElementById('studentFormMsg')!;

  form.onsubmit = async (e) => {
    e.preventDefault();
    errorDiv.textContent = "";
    
    const fd = new FormData(form);
    const name = (fd.get('name') as string).trim();
    const grade = (fd.get('grade') as string).trim();
    const school = (fd.get('school') as string).trim();

    // -- Error Handling --
    const nameRegex = /^[A-Z][a-z]*(?: [A-Z][a-z]*)*$/;
    const gradeRegex = /^(K|k|[1-9]|1[0-2])$/;
    const schoolRegex = /^[A-Za-z][A-Za-z0-9 .'\-]{1,}$/;

    let errorMessage = "";
    if (!nameRegex.test(name)) errorMessage += "Invalid name format (Capitalized letters only).\n";
    if (!gradeRegex.test(grade)) errorMessage += "Grade must be K or 1-12.\n";
    if (!schoolRegex.test(school)) errorMessage += "Invalid school name.\n";

    if (errorMessage) {
      errorDiv.textContent = "Cannot add student: " + errorMessage;
      return;
    }
    

    msg.textContent = 'Saving...';
    try {
      const newStudent = await createStudent({ name, grade, school });
      
      form.reset();
      await loadStudents(); // Refresh table
      
      msg.textContent = 'Saved';
      savedDetails.innerHTML = `Student <strong>${newStudent.name}</strong> created with ID: <span class="highlight-id">${newStudent.id}</span>.`;
      
      setTimeout(() => msg.textContent = '', 1200);
      setTimeout(() => savedDetails.textContent = '', 4000);
      
    } catch (err: any) {
      msg.textContent = '';
      alert('Error: ' + err.message);
    }
  };
});