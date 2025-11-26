Page({
  data: {
    method: 'wechat',
    username: '',
    password: '',
    phone: '',
    code: '',
    sending: false,
    countdown: 0,
    hasBackend: false,
    roleOptions: ['user', 'volunteer', 'rescue'],
    roleIndex: 0
  },
  onLoad() {
    const cur = wx.getStorageSync('BASE_URL') || ''
    const base = cur && typeof cur === 'string' ? cur : 'http://localhost:8080'
    //const base = cur && typeof cur === 'string' ? cur : 'https://885250kz39la.vicp.fun'
    if (!cur) wx.setStorageSync('BASE_URL', base)
    this.BASE_URL = wx.getStorageSync('BASE_URL')
    this.setData({ hasBackend: !!this.BASE_URL })
  },
  // 切换登录方式
  chooseMethod(e) {
    const method = (e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.method) || 'wechat'
    this.setData({ method })
  },
  // 输入处理
  onInputUsername(e) { this.setData({ username: e.detail.value }) },
  onInputPassword(e) { this.setData({ password: e.detail.value }) },
  onInputPhone(e) { this.setData({ phone: e.detail.value }) },
  onInputCode(e) { this.setData({ code: e.detail.value }) },
  onRoleChange(e) { this.setData({ roleIndex: Number(e.detail.value || 0) }) },
  goRegister() { wx.navigateTo({ url: '/pages/login/register/register' }) },

  // 登录结果处理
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

  // 账号密码登录
  loginWithPassword() {
    const { username, password } = this.data
    if (!username || !password) { wx.showToast({ title: '请输入用户名和密码', icon: 'none' }); return }
    if (this.BASE_URL) {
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
          const userInfo = { nickName: username }
          wx.setStorageSync('satoken', token)
          wx.setStorageSync('uid', uid)
          this._finishLogin({ uid, userInfo, role, token })
        },
        fail: () => wx.showToast({ title: '登录失败', icon: 'none' })
      })
    } else {
      wx.showToast({ title: '后端未配置', icon: 'none' })
    }
  },

  // 微信登录
  loginWithWeChat() {
    wx.login({
      success: (loginRes) => {
        const code = loginRes.code
        if (this.BASE_URL) {
          wx.request({
            url: `${this.BASE_URL}/api/auth/wechat/mp/login`,
            method: 'POST',
            data: { jsCode: code },
            header: { 'content-type': 'application/json' },
            success: (res) => {
              const result = res.data || {}
              const payload = result.data || {}
              const uid = payload.userId || ('u_' + Date.now())
              const role = payload.role || '用户'
              const token = payload.tokenValue || payload.token || ''
              const userInfo = {}
              if (token) wx.setStorageSync('satoken', token)
              if (uid) wx.setStorageSync('uid', uid)
              this._finishLogin({ uid, userInfo, role, token })
            },
            fail: () => wx.showToast({ title: '微信登录失败', icon: 'none' })
          })
        } else {
          wx.showToast({ title: '后端未配置', icon: 'none' })
        }
      },
      fail: () => wx.showToast({ title: '微信登录失败', icon: 'none' })
    })
  },

  // 发送短信验证码
  sendCode() {
    const { phone, countdown } = this.data
    if (countdown > 0) return
    if (!/^1\d{10}$/.test(phone || '')) { wx.showToast({ title: '请输入正确手机号', icon: 'none' }); return }
    this.setData({ sending: true })
    if (this.BASE_URL) {
      wx.request({
        url: `${this.BASE_URL}/api/auth/sms/send`,
        method: 'POST',
        data: { countryCode: '86', phone, scene: 'login' },
        header: { 'content-type': 'application/json' },
        success: () => { wx.showToast({ title: '验证码已发送', icon: 'success' }); this._startCountdown() },
        fail: () => { wx.showToast({ title: '发送失败', icon: 'none' }); this.setData({ sending: false }) }
      })
    } else {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      this.setData({ sending: false })
    }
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

  // 短信登录
  loginWithSms() {
    const { phone, code } = this.data
    if (!/^1\d{10}$/.test(phone || '')) { wx.showToast({ title: '手机号不正确', icon: 'none' }); return }
    if (!code) { wx.showToast({ title: '请输入验证码', icon: 'none' }); return }
    if (this.BASE_URL) {
      wx.request({
        url: `${this.BASE_URL}/api/auth/sms/login`,
        method: 'POST',
        data: { countryCode: '86', phone, code },
        header: { 'content-type': 'application/json' },
        success: (res) => {
          const result = res.data || {}
          const payload = result.data || {}
          const uid = payload.userId || ('u_' + Date.now())
          const role = payload.role || '用户'
          const token = payload.tokenValue || payload.token || ''
          const userInfo = {}
          if (token) wx.setStorageSync('satoken', token)
          if (uid) wx.setStorageSync('uid', uid)
          this._finishLogin({ uid, userInfo, role, token })
        },
        fail: () => wx.showToast({ title: '登录失败', icon: 'none' })
      })
    } else {
      wx.showToast({ title: '后端未配置', icon: 'none' })
    }
  }
})
