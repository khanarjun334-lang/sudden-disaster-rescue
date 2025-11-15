import http from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { User, UserQueryParams, PagedResult } from '../types/user'

export async function listUsers(params: UserQueryParams) {
  const resp = await http.get('/users/page', { params: { page: Math.max(0, (params.page ?? 1) - 1), size: params.pageSize } })
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items: User[] = list.map((u) => ({
    id: u.id,
    username: u.username,
    nickname: u.nickname ?? null,
    phone: u.phone ?? null,
    email: u.email ?? null,
    avatar: u.avatarUrl ?? null,
    user_type: (u.userType as any) ?? '管理员',
    status: u.status,
    created_at: u.createdAt,
    updated_at: u.updatedAt
  }))
  return { items, total }
}

export async function createUser(payload: Partial<User>) {
  const body = {
    username: payload.username,
    nickname: payload.nickname,
    phone: payload.phone,
    email: payload.email,
    userType: payload.user_type,
    status: payload.status,
    avatarUrl: payload.avatar
  }
  const resp = await http.post('/users/create', body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  const u = data || {}
  const mapped: User = {
    id: u.id,
    username: u.username,
    nickname: u.nickname ?? null,
    phone: u.phone ?? null,
    email: u.email ?? null,
    avatar: u.avatarUrl ?? null,
    user_type: (u.userType as any) ?? '管理员',
    status: u.status,
    created_at: u.createdAt,
    updated_at: u.updatedAt
  }
  return mapped
}

export async function updateUser(id: number, payload: Partial<User>) {
  const body = {
    id,
    username: payload.username,
    nickname: payload.nickname,
    phone: payload.phone,
    email: payload.email,
    userType: payload.user_type,
    status: payload.status,
    avatarUrl: payload.avatar
  }
  const resp = await http.put(`/users/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  const u = data || {}
  const mapped: User = {
    id: u.id,
    username: u.username,
    nickname: u.nickname ?? null,
    phone: u.phone ?? null,
    email: u.email ?? null,
    avatar: u.avatarUrl ?? null,
    user_type: (u.userType as any) ?? '管理员',
    status: u.status,
    created_at: u.createdAt,
    updated_at: u.updatedAt
  }
  return mapped
}

export async function uploadUserAvatar(id: number, file: File): Promise<string> {
  const fd = new FormData()
  fd.append('file', file)
  const resp = await http.post(`/users/${id}/avatar`, fd, { headers: { 'Content-Type': 'multipart/form-data' } })
  const result = resp.data as any
  ensureOk(result)
  const url = parseData(result) as string
  return url
}

export async function deleteUser(id: number) {
  const resp = await http.delete(`/users/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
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
  const resp = await http.post('/auth/sms/send', { countryCode: '86', phone })
  return resp.data
}

export async function wxLogin(wxCode: string) {
  const resp = await http.post('/auth/wechat/mp/login', { jsCode: wxCode })
  return resp.data
}