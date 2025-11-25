Page({
  data: { phone: '', code: '', sending: false, countdown: 0, submitting: false, error: '', pwd1: '', pwd2: '', BASE_URL: '' },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ phone: ui.phone || '', BASE_URL: base })
  },
  onInputCode(e) { this.setData({ code: e.detail.value }) },
  onInputPwd1(e) { this.setData({ pwd1: e.detail.value }) },
  onInputPwd2(e) { this.setData({ pwd2: e.detail.value }) },
  _startCountdown() { this.setData({ countdown: 60 }); const timer = setInterval(() => { const v = this.data.countdown - 1; this.setData({ countdown: v }); if (v <= 0) clearInterval(timer) }, 1000) },
  async sendCode() {
    if (!this.data.phone) { wx.showToast({ title: '未绑定手机号', icon: 'none' }); return }
    this.setData({ sending: true, error: '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/auth/sms/send`, { countryCode: '86', phone: this.data.phone, scene: 'reset' })
      this._startCountdown()
    } catch (e) { this.setData({ error: (e && e.message) || '发送验证码失败' }) }
    finally { this.setData({ sending: false }) }
  },
  _validate(code, pwd1, pwd2) {
    if (!code) return '请输入短信验证码'
    if (!pwd1 || pwd1.length < 6) return '新密码至少6位'
    if (pwd1 !== pwd2) return '两次输入的新密码不一致'
    return ''
  },
  async submit() {
    const ui = wx.getStorageSync('userInfo') || {}
    const { code, pwd1, pwd2 } = this.data
    const err = this._validate(code, pwd1, pwd2)
    if (err) { this.setData({ error: err }); wx.showToast({ title: err, icon: 'none' }); return }
    this.setData({ submitting: true, error: '' })
    try {
      if (!this.data.BASE_URL) { throw new Error('后端未配置') }
      const phone = (this.data.phone || '').replace(/^86/, '')
      await this._post(`${this.data.BASE_URL}/api/users/password/reset-by-sms`, { countryCode: '86', phone, code, newPassword: pwd1 })
      wx.showToast({ title: '密码已重置', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { this.setData({ submitting: false, error: (e && e.message) || '重置失败' }) }
  },
  _post(url, data) { return new Promise((resolve, reject) => { wx.request({ url, method: 'POST', data, header: { 'content-type': 'application/json' }, success: (res) => { if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data || {}); else reject(new Error(res.data && res.data.message || `HTTP ${res.statusCode}`)) }, fail: (err) => reject(new Error(err && err.errMsg || '网络错误')) }) }) }
})
