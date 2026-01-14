Page({
  data: { 
    email: '', 
    code: '', 
    sending: false, 
    countdown: 0, 
    submitting: false, 
    error: '', 
    pwd1: '', 
    pwd2: '', 
    BASE_URL: '' 
  },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ email: ui.email || '', BASE_URL: base })
  },
  onInputEmail(e) { this.setData({ email: e.detail.value }) },
  onInputCode(e) { this.setData({ code: e.detail.value }) },
  onInputPwd1(e) { this.setData({ pwd1: e.detail.value }) },
  onInputPwd2(e) { this.setData({ pwd2: e.detail.value }) },
  _startCountdown() { 
    this.setData({ countdown: 60 })
    const timer = setInterval(() => { 
      const v = this.data.countdown - 1
      this.setData({ countdown: v })
      if (v <= 0) clearInterval(timer) 
    }, 1000) 
  },
  async sendCode() {
    const { email, BASE_URL } = this.data
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { 
      wx.showToast({ title: '请输入正确的邮箱', icon: 'none' })
      return 
    }
    this.setData({ sending: true, error: '' })
    try {
      if (!BASE_URL) throw new Error('后端未配置')
      await this._post(`${BASE_URL}/api/auth/email/send`, { email, scene: 'reset' })
      wx.showToast({ title: '验证码已发送', icon: 'success' })
      this._startCountdown()
    } catch (e) { 
      this.setData({ error: (e && e.message) || '发送验证码失败' }) 
    } finally { 
      this.setData({ sending: false }) 
    }
  },
  _validate(code, pwd1, pwd2) {
    if (!code) return '请输入邮箱验证码'
    if (!pwd1 || pwd1.length < 6) return '新密码至少6位'
    if (pwd1 !== pwd2) return '两次输入的新密码不一致'
    return ''
  },
  async submit() {
    const { email, code, pwd1, pwd2, BASE_URL } = this.data
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      this.setData({ error: '请输入正确的邮箱' })
      return
    }
    const err = this._validate(code, pwd1, pwd2)
    if (err) { 
      this.setData({ error: err })
      wx.showToast({ title: err, icon: 'none' })
      return 
    }
    this.setData({ submitting: true, error: '' })
    try {
      if (!BASE_URL) throw new Error('后端未配置')
      await this._post(`${BASE_URL}/api/auth/email/reset-password`, { 
        email, 
        emailCode: code, 
        newPassword: pwd1 
      })
      wx.showToast({ title: '密码已重置', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { 
      this.setData({ submitting: false, error: (e && e.message) || '重置失败' }) 
    }
  },
  _post(url, data) { 
    return new Promise((resolve, reject) => { 
      wx.request({ 
        url, 
        method: 'POST', 
        data, 
        header: { 'content-type': 'application/json' }, 
        success: (res) => { 
          if (res.statusCode >= 200 && res.statusCode < 300 && res.data && res.data.success !== false) {
            resolve(res.data || {})
          } else {
            reject(new Error(res.data && res.data.message || `HTTP ${res.statusCode}`)) 
          }
        }, 
        fail: (err) => reject(new Error(err && err.errMsg || '网络错误')) 
      }) 
    }) 
  }
})
