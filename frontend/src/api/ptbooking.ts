import request from './request'

export function getCoaches() {
  return request.get('/member/coaches')
}
export function bookPt(data: any) {
  return request.post('/member/pt-bookings', data)
}
export function getMyPtBookings() {
  return request.get('/member/pt-bookings')
}
export function cancelPtBooking(id: number) {
  return request.put(`/member/pt-bookings/${id}/cancel`)
}
export function getAdminPtBookings(params: any) {
  return request.get('/admin/pt-bookings', { params })
}
