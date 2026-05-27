import request from './request'

export function checkIn() {
  return request.post('/member/checkins')
}
export function getMyCheckIns(month?: string) {
  return request.get('/member/checkins', { params: { month } })
}
export function hasCheckedInToday() {
  return request.get('/member/checkins/today')
}
export function getAdminCheckIns(params: any) {
  return request.get('/admin/checkins', { params })
}
