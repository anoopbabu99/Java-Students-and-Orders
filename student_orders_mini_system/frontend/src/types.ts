export interface Student {
  id: number;
  name: string;
  grade: string;
  school: string;
  created_at?: string;
}

export interface Order {
  id: number;
  studentId: number;
  total: number;
  status: 'pending' | 'paid';
  created_at: string; 
}

export interface OrderPayload {
  studentId: number;
  total: number;
  status: string;
}

export interface StudentPayload {
    name: string;
    grade: string;
    school: string;
}