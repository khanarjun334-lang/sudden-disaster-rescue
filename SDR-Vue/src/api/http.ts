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
    // 统一处理HTTP错误，避免暴露技术细节
    let message = '请求失败，请稍后重试'
    
    if (err.response) {
      const status = err.response.status
      const data = err.response.data
      
      // 优先使用后端返回的错误消息
      if (data && data.message) {
        message = data.message
      } else {
        // 根据HTTP状态码提供友好提示
        switch (status) {
          case 400:
            message = '请求参数错误'
            break
          case 401:
            message = '未登录或登录已过期'
            break
          case 403:
            message = '没有权限访问'
            break
          case 404:
            message = '请求的资源不存在'
            break
          case 409:
            message = '数据冲突，请检查输入'
            break
          case 500:
            message = '服务器繁忙，请稍后重试'
            break
          case 502:
          case 503:
          case 504:
            message = '服务暂时不可用，请稍后重试'
            break
          default:
            message = `请求失败(${status})`
        }
      }
    } else if (err.request) {
      // 请求已发出但没有收到响应
      message = '网络连接失败，请检查网络'
    } else {
      // 请求配置出错
      message = '请求配置错误'
    }
    
    // 创建一个新的错误对象，只包含友好的错误消息
    const friendlyError = new Error(message)
    return Promise.reject(friendlyError)
  }
)

export default http