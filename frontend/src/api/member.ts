import request from './request'

// Profile
export function getProfile() {
  return request.get('/member/profile')
}
export function updateProfile(data: any) {
  return request.put('/member/profile', data)
}

// Courses
export function getAvailableCourses() {
  return request.get('/member/courses')
}
export function enrollCourse(courseId: number) {
  return request.post(`/member/courses/${courseId}/enroll`)
}
export function getMyEnrollments() {
  return request.get('/member/enrollments')
}

export function uploadAvatar(avatar: string) {
  return request.post('/member/avatar', { avatar })
}
export function resetAvatar() {
  return request.delete('/member/avatar')
}
export function createChatSession() {
  return request.post('/member/chat/session')
}
export function getChatSessions() {
  return request.get('/member/chat/sessions')
}
export function getChatMessages(sessionId: number) {
  return request.get(`/member/chat/sessions/${sessionId}/messages`)
}
export function deleteChatSession(sessionId: number) {
  return request.delete(`/member/chat/sessions/${sessionId}`)
}
export function chatAsk(data: { sessionId: number | null; message: string }) {
  return request.post('/member/chat/ask', data)
}
