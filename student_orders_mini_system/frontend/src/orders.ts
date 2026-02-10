import { fetchAllStudents, fetchOrdersByStudent, createOrder } from './api.js';
import { Student, Order } from './types.js';

let allStudentsCache: Student[] = [];

// --- Logic ---

async function loadStudentsForSearch() {
  try {
    allStudentsCache = await fetchAllStudents();
  } catch (err) {
    console.error("Autocomplete failed to load students", err);
  }
}

function setupAutocomplete() {
  const input = document.getElementById('studentSearch') as HTMLInputElement;
  const resultsDiv = document.getElementById('autocompleteResults') as HTMLDivElement;
  const hiddenIdInput = document.getElementById('selectedStudentId') as HTMLInputElement;

  const renderList = (items: Student[]) => {
    resultsDiv.innerHTML = '';
    
    if (items.length === 0) {
      const noRes = document.createElement('div');
      noRes.className = 'dropdown-item';
      noRes.textContent = 'No matches found';
      noRes.style.cursor = 'default';
      noRes.style.fontStyle = 'italic';
      resultsDiv.appendChild(noRes);
    } else {
      items.forEach(student => {
        const item = document.createElement('div');
        item.className = 'dropdown-item'; 
        item.innerHTML = `<strong>${student.name}</strong>&nbsp;(ID: ${student.id})`;
        
        item.addEventListener('mousedown', (e) => {
          e.preventDefault(); 
          input.value = student.name;
          hiddenIdInput.value = student.id.toString();
          closeList();
          loadOrdersForSelectedStudent();
        });

        resultsDiv.appendChild(item);
      });
    }
    openList();
  };

  const openList = () => {
    resultsDiv.classList.add('show');
    input.classList.add('open'); 
  };

  const closeList = () => {
    resultsDiv.classList.remove('show');
    input.classList.remove('open');
  };

  // Event 1: Focus -> Show All
  input.addEventListener('focus', async () => {
    await loadStudentsForSearch(); 
    const val = input.value.toLowerCase().trim();
    if (!val) renderList(allStudentsCache);
    else filterAndRender(val);
  });

  // Event 2: Typing -> Filter
  input.addEventListener('input', () => {
    const val = input.value.toLowerCase();
    hiddenIdInput.value = ''; 
    resetOrdersView(); 
    
    if (!val) {
        renderList(allStudentsCache);
        return;
    }
    filterAndRender(val);
  });

  function filterAndRender(val: string) {
      const matches = allStudentsCache.filter(s => 
        s.name.toLowerCase().startsWith(val) || 
        s.id.toString().startsWith(val)
      );
      renderList(matches);
  }

  // Event 3: Close on click away
  document.addEventListener('click', (e) => {
    if (e.target !== input && e.target !== resultsDiv) {
      closeList();
    }
  });
}

function resetOrdersView() {
    const ordersHeaderDiv = document.getElementById('ordersHeader')!;
    const ordersListDiv = document.getElementById('ordersList')!;
    ordersHeaderDiv.innerHTML = 'Select a student to view orders.';
    ordersListDiv.innerHTML = '';
}

async function loadOrdersForSelectedStudent() {
  const hiddenIdInput = document.getElementById('selectedStudentId') as HTMLInputElement;
  const id = Number(hiddenIdInput.value);
  const el = document.getElementById('ordersList')!;
  const ordersHeaderDiv = document.getElementById('ordersHeader')!;
  const studentSearchInput = document.getElementById('studentSearch') as HTMLInputElement;

  if (!id) { 
    ordersHeaderDiv.innerHTML = `Select a student to view orders.`;
    return; 
  }

  el.textContent = 'Loading...';
  const studentName = studentSearchInput.value || 'Selected Student';
  ordersHeaderDiv.innerHTML = `Orders for student <strong>${studentName}</strong> (Student ID: ${id})`;

  try {
    const data = await fetchOrdersByStudent(id);
    renderOrders(data);
  } catch (err: any) {
    el.innerHTML = `<div class="error">${err.message}</div>`;
  }
}

function renderOrders(orders: Order[]) {
  const el = document.getElementById('ordersList')!;
  if (orders.length === 0) {
    el.innerHTML = '<i>No orders for this student</i>';
    return;
  }

  const html = `
    <table class="orders-table">
      <thead>
        <tr>
          <th>Order ID</th>
          <th>Total</th>
          <th>Status</th>
          <th>Ordered On</th>
        </tr>
      </thead>
      <tbody>
        ${orders.map(o => `
          <tr>
            <td>${o.id}</td>
            <td>$${o.total.toFixed(2)}</td>
            <td>${o.status}</td>
            <td>${formatOrderDate(o.created_at)}</td>
          </tr>
        `).join('')}
      </tbody>
    </table>
  `;
  el.innerHTML = html;
}

// --- Initialization ---

document.addEventListener('DOMContentLoaded', () => {
  
  loadStudentsForSearch().then(() => {
      setupAutocomplete();
  });

  
  const form = document.getElementById('addOrderForm') as HTMLFormElement;
  const savedDetails = document.getElementById('orderSaved') as HTMLInputElement;
  const msg = document.getElementById('orderFormMsg')!;

  form.onsubmit = async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    
    const hiddenIdInput = document.getElementById('selectedStudentId') as HTMLInputElement;
    const studentId = Number(hiddenIdInput.value);
    const inputName = (document.getElementById('studentSearch') as HTMLInputElement).value;

    if (!studentId) { alert('Please search and select a student first'); return; }
    
    const total = Number((fd.get('total') as string).trim());
    const status = (fd.get('status') as string).trim();
    
    msg.textContent = 'Saving...';
    try {
      const res = await createOrder({ studentId, total, status });
      
      form.reset();
      // Keep the student selected, just refresh the list
      await loadOrdersForSelectedStudent();
      
      msg.textContent = 'Saved';
      savedDetails.innerHTML = `Order for <strong>${inputName}</strong> created with ID: <span class="highlight-id">${res.id}</span>.`;
      
      setTimeout(() => msg.textContent = '', 1200);
      setTimeout(() => savedDetails.textContent = '', 3000);
    } catch (err: any) {
      msg.textContent = '';
      alert('Error: ' + err.message);
    }
  };
});




function formatOrderDate(datetimeStr: string): string {
  let date = new Date(datetimeStr);
  const offsetMs = 7 * 60 * 60 * 1000; 
  date = new Date(date.getTime() + offsetMs);

  const months = [
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
  ];

  const day = date.getDate();
  const year = date.getFullYear();
  const month = months[date.getMonth()];

  const ordinal = (n: number) => {
    if (n > 3 && n < 21) return 'th';
    switch (n % 10) {
      case 1: return 'st';
      case 2: return 'nd';
      case 3: return 'rd';
      default: return 'th';
    }
  };

  let hours = date.getHours();
  const minutes = date.getMinutes().toString().padStart(2, '0');
  const ampm = hours >= 12 ? 'PM' : 'AM';
  hours = hours % 12;
  hours = hours ? hours : 12; 

  return `${month} ${day}${ordinal(day)} ${year} at ${hours}:${minutes} ${ampm}`;
}