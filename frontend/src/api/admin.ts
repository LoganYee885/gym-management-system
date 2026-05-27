import request from './request'

// Dashboard
export function getDashboardStats() {
  return request.get('/admin/dashboard/stats')
}
export function getDashboardCharts() {
  return request.get('/admin/dashboard/charts')
}

// Members
export function getMembers(params: any) {
  return request.get('/admin/members', { params })
}
export function getMember(id: number) {
  return request.get(`/admin/members/${id}`)
}
export function addMember(data: any) {
  return request.post('/admin/members', data)
}
export function updateMember(data: any) {
  return request.put('/admin/members', data)
}
export function deleteMember(id: number) {
  return request.delete(`/admin/members/${id}`)
}

// Employees
export function getEmployees(params: any) {
  return request.get('/admin/employees', { params })
}
export function getEmployee(id: number) {
  return request.get(`/admin/employees/${id}`)
}
export function addEmployee(data: any) {
  return request.post('/admin/employees', data)
}
export function updateEmployee(data: any) {
  return request.put('/admin/employees', data)
}
export function deleteEmployee(id: number) {
  return request.delete(`/admin/employees/${id}`)
}

// Equipment
export function getEquipment(params: any) {
  return request.get('/admin/equipment', { params })
}
export function getEquipmentById(id: number) {
  return request.get(`/admin/equipment/${id}`)
}
export function addEquipment(data: any) {
  return request.post('/admin/equipment', data)
}
export function updateEquipment(data: any) {
  return request.put('/admin/equipment', data)
}
export function deleteEquipment(id: number) {
  return request.delete(`/admin/equipment/${id}`)
}

// Courses
export function getCourses(params: any) {
  return request.get('/admin/courses', { params })
}
export function getCourse(id: number) {
  return request.get(`/admin/courses/${id}`)
}
export function addCourse(data: any) {
  return request.post('/admin/courses', data)
}
export function updateCourse(data: any) {
  return request.put('/admin/courses', data)
}
export function deleteCourse(id: number) {
  return request.delete(`/admin/courses/${id}`)
}

// Enrollments
export function getEnrollments(params: any) {
  return request.get('/admin/enrollments', { params })
}
export function updateEnrollmentStatus(id: number, status: string) {
  return request.put(`/admin/enrollments/${id}/status`, { status })
}
