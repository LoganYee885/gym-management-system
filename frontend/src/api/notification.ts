import request from './request'

export function getMyNotifications() {
  return request.get('/member/notifications')
}
export function getUnreadCount() {
  return request.get('/member/notifications/unread-count')
}
export function markAsRead(id: number) {
  return request.put(`/member/notifications/${id}/read`)
}
export function markAllAsRead() {
  return request.put('/member/notifications/read-all')
}
export function sendNotification(data: any) {
  return request.post('/admin/notifications', data)
}
export function getAdminNotifications(params: any) {
  return request.get('/admin/notifications', { params })
}
