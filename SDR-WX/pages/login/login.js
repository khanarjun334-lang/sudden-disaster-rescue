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
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    this.BASE_URL = BASE_URL
    this.setData({ hasBackend: !!BASE_URL })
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
        url: `${this.BASE_URL}/api/login/password`,
        method: 'POST',
        data: { username, password },
        header: { 'content-type': 'application/json' },
        success: (res) => {
          const data = res.data || {}
          const uid = data.uid || ('u_' + Date.now())
          const role = data.role || 'user'
          const userInfo = data.userInfo || { nickName: username }
          this._finishLogin({ uid, userInfo, role, token: data.token || '' })
        },
        fail: () => this._fallbackPassword()
      })
    } else {
      this._fallbackPassword()
    }
  },
  _fallbackPassword() {
    const { username, roleOptions, roleIndex } = this.data
    const uid = 'u_' + Date.now()
    const userInfo = { nickName: username }
    const role = roleOptions[roleIndex]
    this._finishLogin({ uid, userInfo, role })
  },

  // 微信登录
  loginWithWeChat() {
    wx.login({
      success: (loginRes) => {
        const code = loginRes.code
        if (this.BASE_URL) {
          wx.request({
            url: `${this.BASE_URL}/api/login/wechat`,
            method: 'POST',
            data: { code },
            header: { 'content-type': 'application/json' },
            success: (res) => {
              const data = res.data || {}
              const uid = data.uid || ('u_' + Date.now())
              const role = data.role || 'user'
              const userInfo = data.userInfo || {}
              this._finishLogin({ uid, userInfo, role, token: data.token || '' })
            },
            fail: () => this._fallbackWeChat()
          })
        } else {
          this._fallbackWeChat()
        }
      },
      fail: () => wx.showToast({ title: '微信登录失败', icon: 'none' })
    })
  },
  _fallbackWeChat() {
    // 无后端时，尝试获取头像昵称用于展示
    const setDefault = (info = {}) => {
      const uid = 'u_' + Date.now()
      const role = this.data.roleOptions[this.data.roleIndex]
      this._finishLogin({ uid, userInfo: info, role })
    }
    if (wx.getUserProfile) {
      wx.getUserProfile({ desc: '用于完善个人信息' })
        .then(res => setDefault(res.userInfo || {}))
        .catch(() => setDefault({}))
    } else {
      setDefault({})
    }
  },

  // 发送短信验证码
  sendCode() {
    const { phone, countdown } = this.data
    if (countdown > 0) return
    if (!/^1\d{10}$/.test(phone || '')) { wx.showToast({ title: '请输入正确手机号', icon: 'none' }); return }
    this.setData({ sending: true })
    if (this.BASE_URL) {
      wx.request({
        url: `${this.BASE_URL}/api/sms/send`,
        method: 'POST',
        data: { phone },
        header: { 'content-type': 'application/json' },
        success: () => { wx.showToast({ title: '验证码已发送', icon: 'success' }); this._startCountdown() },
        fail: () => { wx.showToast({ title: '发送失败，使用模拟', icon: 'none' }); this._startCountdown() }
      })
    } else {
      wx.showToast({ title: '验证码已发送(模拟)', icon: 'success' })
      this._startCountdown()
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
        url: `${this.BASE_URL}/api/login/sms`,
        method: 'POST',
        data: { phone, code },
        header: { 'content-type': 'application/json' },
        success: (res) => {
          const data = res.data || {}
          const uid = data.uid || ('u_' + Date.now())
          const role = data.role || 'user'
          const userInfo = data.userInfo || {}
          this._finishLogin({ uid, userInfo, role, token: data.token || '' })
        },
        fail: () => this._fallbackSms()
      })
    } else {
      this._fallbackSms()
    }
  },
  _fallbackSms() {
    const uid = 'u_' + Date.now()
    const role = this.data.roleOptions[this.data.roleIndex]
    const userInfo = { phone: this.data.phone }
    this._finishLogin({ uid, userInfo, role })
  }
})