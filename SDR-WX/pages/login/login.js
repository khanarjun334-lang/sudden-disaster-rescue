Page({
  data: {
    method: 'password',
    username: '',
    password: '',
    email: '',
    emailCode: '',
    sending: false,
    countdown: 0,
    hasBackend: false,
    roleOptions: ['user', 'volunteer', 'rescue'],
    roleIndex: 0
  },
  onLoad() {
    const cur = wx.getStorageSync('BASE_URL') || ''
    const base = cur && typeof cur === 'string' ? cur : 'http://localhost:8080'
    if (!cur) wx.setStorageSync('BASE_URL', base)
    this.BASE_URL = wx.getStorageSync('BASE_URL')
    this.setData({ hasBackend: !!this.BASE_URL })
  },
  chooseMethod(e) {
    const method = (e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.method) || 'password'
    this.setData({ method })
  },
  onInputUsername(e) { this.setData({ username: e.detail.value }) },
  onInputPassword(e) { this.setData({ password: e.detail.value }) },
  onInputEmail(e) { this.setData({ email: e.detail.value }) },
  onInputEmailCode(e) { this.setData({ emailCode: e.detail.value }) },
  onRoleChange(e) { this.setData({ roleIndex: Number(e.detail.value || 0) }) },
  goRegister() { wx.navigateTo({ url: '/pages/login/register/register' }) },
  goForgotPassword() { wx.navigateTo({ url: '/pages/profile/info/forgot-password' }) },

  _finishLogin({ uid, userInfo = {}, role = 'user', token = '' }) {
    try {
      wx.setStorageSync('uid', uid)
      wx.setStorageSync('userInfo', userInfo)
      wx.setStorageSync('role', role)
      token && wx.setStorageSync('token', token)
      wx.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => wx.switchTab({ url: '/pages/profile/profile' }), 500)
    } catch (e) {
      wx.showToast({ title: '登录异常', icon: 'none' })
    }
  },

  loginWithPassword() {
    const { username, password } = this.data
    if (!username || !password) { wx.showToast({ title: '请输入用户名和密码', icon: 'none' }); return }
    if (!this.BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${this.BASE_URL}/api/auth/password/login`,
      method: 'POST',
      data: { login: username, password },
      header: { 'content-type': 'application/json' },
      success: (res) => {
        const result = res.data || {}
        const code = Number(result.code || res.statusCode || 0)
        const ok = !!result && result.success !== false && code >= 200 && code < 300
        if (!ok) {
          const msg = String(result.message || '').trim()
          if (code === 404 || /不存在/.test(msg)) {
            wx.showModal({
              title: '用户不存在',
              content: '是否前往注册新用户？',
              confirmText: '去注册',
              cancelText: '取消',
              success: (d) => { if (d.confirm) wx.navigateTo({ url: '/pages/login/register/register' }) }
            })
          } else if (code === 401 || /密码/.test(msg)) {
            wx.showToast({ title: '用户名或密码错误', icon: 'none' })
          } else if (code === 403) {
            wx.showToast({ title: '账号被禁用', icon: 'none' })
          } else {
            wx.showToast({ title: msg || '登录失败', icon: 'none' })
          }
          return
        }
        const payload = result.data || {}
        const uid = payload.userId
        const role = payload.role || '用户'
        const token = payload.tokenValue || payload.token || ''
        if (!uid || !token) { wx.showToast({ title: '登录失败', icon: 'none' }); return }
        wx.setStorageSync('satoken', token)
        wx.setStorageSync('uid', uid)
        this._finishLogin({ uid, userInfo: { nickName: username }, role, token })
      },
      fail: () => wx.showToast({ title: '登录失败', icon: 'none' })
    })
  },

  sendEmailCode() {
    const { email, countdown } = this.data
    if (countdown > 0) return
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      wx.showToast({ title: '请输入正确的邮箱', icon: 'none' })
      return
    }
    if (!this.BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    this.setData({ sending: true })
    wx.request({
      url: `${this.BASE_URL}/api/auth/email/send`,
      method: 'POST',
      data: { email, scene: 'login' },
      header: { 'content-type': 'application/json' },
      success: (res) => {
        const result = res.data || {}
        const ok = res.statusCode >= 200 && res.statusCode < 300 && result.success !== false
        if (ok) {
          wx.showToast({ title: '验证码已发送', icon: 'success' })
          this._startCountdown()
        } else {
          wx.showToast({ title: result.message || '发送失败', icon: 'none' })
          this.setData({ sending: false })
        }
      },
      fail: () => {
        wx.showToast({ title: '发送失败', icon: 'none' })
        this.setData({ sending: false })
      }
    })
  },

  _startCountdown() {
    this.setData({ sending: false, countdown: 60 })
    const timer = setInterval(() => {
      const v = this.data.countdown - 1
      if (v <= 0) { clearInterval(timer); this.setData({ countdown: 0 }) }
      else { this.setData({ countdown: v }) }
    }, 1000)
    this._timer = timer
  },

  loginWithEmail() {
    const { email, emailCode } = this.data
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      wx.showToast({ title: '请输入正确的邮箱', icon: 'none' })
      return
    }
    if (!emailCode) { wx.showToast({ title: '请输入验证码', icon: 'none' }); return }
    if (!this.BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${this.BASE_URL}/api/auth/email/login`,
      method: 'POST',
      data: { email, code: emailCode },
      header: { 'content-type': 'application/json' },
      success: (res) => {
        const result = res.data || {}
        const code = Number(result.code || res.statusCode || 0)
        const ok = !!result && result.success !== false && code >= 200 && code < 300
        if (!ok) {
          wx.showToast({ title: result.message || '登录失败', icon: 'none' })
          return
        }
        const payload = result.data || {}
        const uid = payload.userId
        const role = payload.role || '用户'
        const token = payload.tokenValue || payload.token || ''
        if (!uid || !token) { wx.showToast({ title: '登录失败', icon: 'none' }); return }
        wx.setStorageSync('satoken', token)
        wx.setStorageSync('uid', uid)
        this._finishLogin({ uid, userInfo: { email }, role, token })
      },
      fail: () => wx.showToast({ title: '登录失败', icon: 'none' })
    })
  },

  onUnload() {
    if (this._timer) clearInterval(this._timer)
  }
})
