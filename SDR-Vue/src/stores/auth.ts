import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '../types/user'
import { login as apiLogin, getUserById, logout as apiLogout } from '@/api/authService'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('satoken'))
  const userId = ref<number | null>(JSON.parse(localStorage.getItem('userId') ?? 'null'))
  const user = ref<User | null>(null)

  const isAuthenticated = computed(() => !!token.value)
  // 兼容后端返回 userType（驼峰）与本地使用的 user_type（下划线）两种命名
  const isAdmin = computed(() => {
    const role = ((user.value as any)?.user_type ?? (user.value as any)?.userType)
    return role?.toString?.().toLowerCase() === 'admin'
  })

  function setToken(t: string | null) {
    token.value = t
    if (t) localStorage.setItem('satoken', t)
    else localStorage.removeItem('satoken')
  }

  function setUserId(id: number | null) {
    userId.value = id
    if (id !== null && id !== undefined) localStorage.setItem('userId', JSON.stringify(id))
    else localStorage.removeItem('userId')
  }

  async function fetchMeById(userId: number) {
    const me = await getUserById(userId)
    user.value = me
    return me
  }

  async function login(username: string, password: string) {
    const res = await apiLogin(username, password)
    setToken(res.token)
    setUserId(res.userId ?? null)
    // 登录返回包含 userId 和 role
    const me = res.userId ? await fetchMeById(res.userId) : null
    if (!me) {
      throw new Error('登录成功但未获取到用户信息')
    }
    const role = ((me as any)?.user_type ?? (me as any)?.userType ?? res.role)
    if (role?.toString?.().toLowerCase() !== 'admin') {
      // 仅管理员可登录后台
      await logout()
      throw new Error('仅管理员可登录后台管理')
    }
  }

  async function logout() {
    try { await apiLogout() } catch {}
    setToken(null)
    setUserId(null)
    user.value = null
  }

  async function fetchMeIfPossible() {
    if (!user.value && userId.value != null) {
      try {
        await fetchMeById(userId.value)
      } catch {}
    }
    return user.value
  }

  return { token, user, userId, isAuthenticated, isAdmin, setToken, setUserId, fetchMeById, fetchMeIfPossible, login, logout }
})