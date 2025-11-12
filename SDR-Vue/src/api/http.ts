import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'

export const http = axios.create({
  baseURL,
  timeout: 15000,
  // 允许携带 Cookie 等认证信息，便于后端基于 Cookie 的会话或 Sa-Token 默认模式
  withCredentials: true
})

http.interceptors.request.use((config) => {
  // Sa-Token：通常使用请求头 satoken 或 Authorization
  const token = localStorage.getItem('satoken')
  if (token) {
    config.headers = config.headers || {}
    // 优先使用 satoken 头
    ;(config.headers as any)['satoken'] = token
    ;(config.headers as any)['Authorization'] = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (resp) => resp,
  (err) => {
    if (err?.response?.status === 401) {
      // 未认证时可跳转登录页或提示
      console.warn('Unauthorized - Sa-Token required')
    }
    return Promise.reject(err)
  }
)

export default http