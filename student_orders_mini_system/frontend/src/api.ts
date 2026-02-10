import { Student, Order, StudentPayload, OrderPayload } from './types.js';

const API_URL = 'http://localhost:8080';

// --- Student API ---

export async function fetchAllStudents(): Promise<Student[]> {
  const res = await fetch(`${API_URL}/students`); // GET /students
  if (!res.ok) throw new Error('Failed to load students');
  return res.json();
}

export async function createStudent(student: StudentPayload): Promise<Student> {
  const res = await fetch(`${API_URL}/students`, { // POST /students
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student)
  });
  
  if (!res.ok) {
    const err = await res.json();
    throw new Error(err.error || 'Failed to create student');
  }
  return res.json();
}

// --- Order API ---

export async function fetchOrdersByStudent(studentId: number): Promise<Order[]> {
  const res = await fetch(`${API_URL}/orders?studentId=${encodeURIComponent(studentId)}`); // GET /orders?studentId=###
  if (!res.ok) {
    const err = await res.json();
    throw new Error(err.error || 'Failed to load orders');
  }
  return res.json();
}

export async function createOrder(order: OrderPayload): Promise<{ id: number }> {
  const res = await fetch(`${API_URL}/orders`, { // POST /orders
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(order)
  });

  if (!res.ok) {
    const err = await res.json();
    throw new Error(err.error || 'Failed to create order');
  }
  return res.json();
}