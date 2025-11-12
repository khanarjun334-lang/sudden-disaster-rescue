import http from './http'
import type { User, UserQueryParams, PagedResult } from '../types/user'

export async function listUsers(params: UserQueryParams) {
  const resp = await http.get<PagedResult<User>>('/users', { params })
  return resp.data
}

export async function createUser(payload: Partial<User>) {
  const resp = await http.post<User>('/users', payload)
  return resp.data
}

export async function updateUser(id: number, payload: Partial<User>) {
  const resp = await http.put<User>(`/users/${id}`, payload)
  return resp.data
}

export async function deleteUser(id: number) {
  const resp = await http.delete<void>(`/users/${id}`)
  return resp.data
}

// 可选：后端批量导入端点
export async function importUsersBulk(rows: Partial<User>[]) {
  const resp = await http.post<{ success: number; failed: number; errors?: string[] }>(
    '/users/import',
    { rows }
  )
  return resp.data
}

// 集成接口示例
export async function sendAliyunSms(phone: string, sceneCode = 'test_scene') {
  const resp = await http.post('/sms/send', { phone, scene_code: sceneCode })
  return resp.data
}

export async function wxLogin(wxCode: string) {
  const resp = await http.post('/auth/wx/login', { code: wxCode })
  return resp.data
}