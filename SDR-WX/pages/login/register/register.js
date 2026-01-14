Page({
  data: { 
    username: '', 
    email: '',
    emailCode: '',
    password: '', 
    confirm: '', 
    BASE_URL: '', 
    submitting: false,
    countdown: 0,
    sending: false
  },
  onLoad() {
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ BASE_URL: base })
  },
  onInputUsername(e) { this.setData({ username: e.detail.value }) },
  onInputEmail(e) { this.setData({ email: e.detail.value }) },
  onInputEmailCode(e) { this.setData({ emailCode: e.detail.value }) },
  onInputPassword(e) { this.setData({ password: e.detail.value }) },
  onInputConfirm(e) { this.setData({ confirm: e.detail.value }) },

  // 发送邮箱验证码
  sendEmailCode() {
    const { email, countdown, BASE_URL } = this.data
    if (countdown > 0) return
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      wx.showToast({ title: '请输入正确的邮箱', icon: 'none' })
      return
    }
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    this.setData({ sending: true })
    wx.request({
      url: `${BASE_URL}/api/auth/email/send`,
      method: 'POST',
      data: { email, scene: 'register' },
      header: { 'content-type': 'application/json' },
      success: (res) => {
        const result = res.data || {}
        const ok = res.statusCode >= 200 && res.statusCode < 300 && result.success !== false
        if (ok) {
          wx.showToast({ title: '验证码已发送', icon: 'success' })
          this._startCountdown()
        } else {
          wx.showToast({ title: result.message || '发送失败', icon: 'none' })
        }
        this.setData({ sending: false })
      },
      fail: () => {
        wx.showToast({ title: '发送失败', icon: 'none' })
        this.setData({ sending: false })
      }
    })
  },

  _startCountdown() {
    this.setData({ countdown: 60 })
    const timer = setInterval(() => {
      const v = this.data.countdown - 1
      if (v <= 0) {
        clearInterval(timer)
        this.setData({ countdown: 0 })
      } else {
        this.setData({ countdown: v })
      }
    }, 1000)
    this._timer = timer
  },

  submit() {
    const { email, emailCode, BASE_URL } = this.data
    const username = (this.data.username || '').trim()
    const password = (this.data.password || '').trim()
    const confirm = (this.data.confirm || '').trim()
    
    if (!username || !email || !emailCode || !password || !confirm) {
      wx.showToast({ title: '请填写完整', icon: 'none' })
      return
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      wx.showToast({ title: '邮箱格式不正确', icon: 'none' })
      return
    }
    if (password !== confirm) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }
    if (password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' })
      return
    }
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    
    this.setData({ submitting: true })
    const header = { 'content-type': 'application/json' }
    
    wx.request({
      url: `${BASE_URL}/api/auth/email/register`,
      method: 'POST',
      data: { username, email, emailCode, password, nickname: username },
      header,
      success: (res) => {
        const result = res.data || {}
        const ok = res.statusCode >= 200 && res.statusCode < 300 && result && result.success !== false
        if (!ok) {
          const msg = String(result.message || `HTTP ${res.statusCode}`)
          wx.showToast({ title: msg || '注册失败', icon: 'none' })
          this.setData({ submitting: false })
          return
        }
        wx.showToast({ title: '注册成功', icon: 'success' })
        // 注册成功后自动登录（后端已返回token）
        const payload = result.data || {}
        const uid = payload.userId
        const token = payload.tokenValue || payload.token || ''
        const role = payload.role || '用户'
        if (uid && token) {
          wx.setStorageSync('satoken', token)
          wx.setStorageSync('uid', uid)
          wx.setStorageSync('role', role)
          setTimeout(() => {
            this.setData({ submitting: false })
            wx.switchTab({ url: '/pages/profile/profile' })
          }, 300)
        } else {
          this.setData({ submitting: false })
          wx.navigateBack()
        }
      },
      fail: () => {
        wx.showToast({ title: '网络错误', icon: 'none' })
        this.setData({ submitting: false })
      }
    })
  },

  onUnload() {
    if (this._timer) {
      clearInterval(this._timer)
    }
  }
})
