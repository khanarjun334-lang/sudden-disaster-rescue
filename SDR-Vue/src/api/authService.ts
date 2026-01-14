import http from './http'
import { ensureOk, parseData } from './payload'
import type { User } from '../types/user'

// 登录，解析后端统一 Result 包的 data 字段
export async function login(
  username: string,
  password: string
): Promise<{ token: string; userId?: number; role?: string }> {
  const resp = await http.post('/auth/password/login', { login: username, password })

  const payload = (resp.data as any)?.data || {}
  const headerToken = (resp.headers as any)?.satoken || (resp.headers as any)?.authorization
  const bodyToken = payload?.tokenValue || (resp.data as any)?.token || payload?.token
  const token = bodyToken || headerToken

  if (!token) throw new Error('登录返回缺少token')
  // 存储供请求拦截器使用
  localStorage.setItem('satoken', token)

  return { token, userId: payload?.userId, role: payload?.role }
}

// 根据后端接口，按 userId 获取用户信息
export async function getUserById(userId: number): Promise<User> {
  const resp = await http.get(`/users/getById/${userId}`)
  const result = resp.data as any
  ensureOk(result)
  const u = parseData(result)
  const mapped: User = {
    id: u.id,
    username: u.username,
    nickname: u.nickname ?? null,
    phone: u.phone ?? null,
    email: u.email ?? null,
    avatar: u.avatarUrl ?? null,
    user_type: (u.userType as any) ?? 'admin',
    status: u.status,
    created_at: u.createdAt,
    updated_at: u.updatedAt
  }
  return mapped
}

export async function logout(): Promise<void> {
  try { await http.post('/auth/logout') } catch {}
}

// 管理员注册（/api/auth/admin/create）
export async function createAdmin(payload: {
  key: string
  username: string
  nickname?: string
  phone?: string
  email?: string
  password: string
  adminKey?: string
}): Promise<User> {
  // 后端期望的是扁平对象 AdminCreateRequest：{key, username, nickname, phone, email, password}
  const body = {
    key: payload.key,
    username: payload.username,
    nickname: payload.nickname,
    phone: payload.phone,
    email: payload.email,
    password: payload.password
  }
  const resp = await http.post('/auth/admin/create', body)
  const result = resp.data as any
  if (!result?.success) {
    throw new Error(result?.message || '管理员创建失败')
  }
  return result.data as User
}

// 管理员注册并登录（原子化）
export async function registerAdminAndLogin(payload: {
  key: string
  username: string
  nickname?: string
  phone?: string
  email?: string
  password: string
}): Promise<{ token: string; userId?: number; role?: string }> {
  const body = {
    key: payload.key,
    username: payload.username,
    nickname: payload.nickname,
    phone: payload.phone,
    email: payload.email,
    password: payload.password
  }
  const resp = await http.post('/auth/admin/register-login', body)
  const payloadData = (resp.data as any)?.data || {}
  const headerToken = (resp.headers as any)?.satoken || (resp.headers as any)?.authorization
  const bodyToken = payloadData?.tokenValue || (resp.data as any)?.token || payloadData?.token
  const token = bodyToken || headerToken
  if (!token) throw new Error((resp.data as any)?.message || '注册登录返回缺少token')
  localStorage.setItem('satoken', token)
  return { token, userId: payloadData?.userId, role: payloadData?.role }
}

export async function changePassword(oldPassword: string, newPassword: string): Promise<void> {
  const resp = await http.post('/users/password/change', { oldPassword, newPassword })
  const result = resp.data as any
  ensureOk(result)
}

export async function sendSmsCode(phone: string, countryCode = '86', scene: 'login' | 'rebind' | 'notify' = 'login'): Promise<{ success: boolean; code: number; message?: string }> {
  const resp = await http.post('/auth/sms/send', { countryCode, phone, scene })
  return resp.data as any
}

export async function smsLogin(countryCode: string, phone: string, code: string): Promise<{ token?: string; userId?: number }> {
  const resp = await http.post('/auth/sms/login', { countryCode, phone, code })
  const payload = (resp.data as any)?.data || {}
  const headerToken = (resp.headers as any)?.satoken || (resp.headers as any)?.authorization
  const bodyToken = payload?.tokenValue || (resp.data as any)?.token || payload?.token
  const token = bodyToken || headerToken
  if (token) localStorage.setItem('satoken', token)
  return { token, userId: payload?.userId }
}

export async function rebindPhone(oldCode: string, newCode: string, newPhone: string, countryCodeOld = '86', countryCodeNew = '86'): Promise<void> {
  const resp = await http.post('/users/phone/rebind', { countryCodeOld, countryCodeNew, oldCode, newCode, newPhone })
  const result = resp.data as any
  ensureOk(result)
}

export async function bindPhone(countryCode: string, phone: string, code: string): Promise<void> {
  const resp = await http.post('/users/phone/bind', { countryCode, phone, code })
  const result = resp.data as any
  ensureOk(result)
}

export async function resetPasswordBySms(countryCode: string, phone: string, code: string, newPassword: string): Promise<void> {
  const resp = await http.post('/users/password/reset-by-sms', { countryCode, phone, code, newPassword })
  const result = resp.data as any
  ensureOk(result)
}

export async function sendEmailCode(email: string, scene: string = 'login'): Promise<{ success: boolean; code: number; message?: string }> {
  try {
    const resp = await http.post('/auth/email/send', { email, scene })
    return resp.data as any
  } catch (e: any) {
    return { success: false, code: 503, message: 'email provider disabled' } as any
  }
}

export async function emailLogin(email: string, code: string): Promise<{ token?: string; userId?: number }> {
  const resp = await http.post('/auth/email/login', { email, code })
  const payload = (resp.data as any)?.data || {}
  const headerToken = (resp.headers as any)?.satoken || (resp.headers as any)?.authorization
  const bodyToken = payload?.tokenValue || (resp.data as any)?.token || payload?.token
  const token = bodyToken || headerToken
  if (token) localStorage.setItem('satoken', token)
  return { token, userId: payload?.userId }
}