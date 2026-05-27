import request from './request'

export function addTrainingRecord(data: any) {
  return request.post('/member/training-records', data)
}
export function getMyTrainingRecords() {
  return request.get('/member/training-records')
}
export function updateTrainingRecord(id: number, data: any) {
  return request.put(`/member/training-records/${id}`, data)
}
export function deleteTrainingRecord(id: number) {
  return request.delete(`/member/training-records/${id}`)
}
export function getAdminTrainingRecords(params: any) {
  return request.get('/admin/training-records', { params })
}
