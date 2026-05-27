import request from './request'

export function submitRenewal(data: any) {
  return request.post('/member/renewals', data)
}
export function getMyRenewals() {
  return request.get('/member/renewals')
}
export function getAdminRenewals(params: any) {
  return request.get('/admin/renewals', { params })
}
export function approveRenewal(id: number) {
  return request.put(`/admin/renewals/${id}/approve`)
}
export function rejectRenewal(id: number, remark: string) {
  return request.put(`/admin/renewals/${id}/reject`, { remark })
}
