import http from './http'
import { ensureOk, parseData } from './payload'
import type { User } from '../types/user'

// 登录，解析后端统一 Result 包的 data 字段
export async function login(
  username: string,
  password: string
): Promise<{ token: string; userId?: number; role?: string }> {
  try {
    const resp = await http.post('/auth/password/login', { login: username, password })

    const payload = (resp.data as any)?.data || {}
    const headerToken = (resp.headers as any)?.satoken || (resp.headers as any)?.authorization
    const bodyToken = payload?.tokenValue || (resp.data as any)?.token || payload?.token
    const token = bodyToken || headerToken

    if (!token) throw new Error('登录失败，请重试')
    // 存储供请求拦截器使用
    localStorage.setItem('satoken', token)

    return { token, userId: payload?.userId, role: payload?.role }
  } catch (error: any) {
    // 如果是HTTP拦截器已经处理过的错误，直接抛出
    if (error.message) {
      throw error
    }
    // 其他未知错误
    throw new Error('登录失败，请检查用户名和密码')
  }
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
  try {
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
    if (!token) {
      const errorMsg = (resp.data as any)?.message || '注册失败，请检查输入'
      throw new Error(errorMsg)
    }
    localStorage.setItem('satoken', token)
    return { token, userId: payloadData?.userId, role: payloadData?.role }
  } catch (error: any) {
    // 如果是HTTP拦截器已经处理过的错误，直接抛出
    if (error.message) {
      throw error
    }
    // 其他未知错误
    throw new Error('注册失败，请稍后重试')
  }
}

export async function changePassword(oldPassword: string, newPassword: string): Promise<void> {
  const resp = await http.post('/users/password/change', { oldPassword, newPassword })
  const result = resp.data as any
  ensureOk(result)
}

export async function sendEmailCode(email: string, scene: string = 'login'): Promise<{ success: boolean; code: number; message?: string }> {
  try {
    const resp = await http.post('/auth/email/send', { email, scene })
    return resp.data as any
  } catch (e: any) {
    // 返回友好的错误信息
    return { success: false, code: 503, message: '邮件服务暂时不可用' } as any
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