import request from './request'

export interface LoginParams {
  username: string
  password: string
  role: string
}

export interface LoginResult {
  token: string
  role: string
  userId: number
  name: string
}

export function loginApi(data: LoginParams) {
  return request.post<any, { code: number; msg: string; data: LoginResult }>('/public/login', data)
}
