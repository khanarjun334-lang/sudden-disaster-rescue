Page({
  data: { phone: '', code: '', challengeId: '', sending: false, countdown: 0, submitting: false, error: '', pwd1: '', pwd2: '', BASE_URL: '' },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    this.setData({ phone: ui.phone || '' })
  },
  onInputCode(e) { this.setData({ code: e.detail.value }) },
  onInputPwd1(e) { this.setData({ pwd1: e.detail.value }) },
  onInputPwd2(e) { this.setData({ pwd2: e.detail.value }) },
  _startCountdown() { this.setData({ countdown: 60 }); const timer = setInterval(() => { const v = this.data.countdown - 1; this.setData({ countdown: v }); if (v <= 0) clearInterval(timer) }, 1000) },
  async sendCode() {
    if (!this.data.phone) { wx.showToast({ title: '未绑定手机号', icon: 'none' }); return }
    this.setData({ sending: true, error: '' })
    try {
      let challengeId = ''
      if (this.data.BASE_URL) { const r = await this._post(`${this.data.BASE_URL}/api/sms/send`, { phone: this.data.phone, scene: 'reset' }); challengeId = r.challengeId }
      else { const code = '' + Math.floor(100000 + Math.random() * 900000); challengeId = 'mock-' + Date.now(); wx.setStorageSync('sms_reset', { challengeId, code, expireAt: Date.now() + 3 * 60 * 1000 }); wx.showToast({ title: `验证码：${code}`, icon: 'none', duration: 2500 }) }
      this.setData({ challengeId }); this._startCountdown()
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
    const { challengeId, code, pwd1, pwd2 } = this.data
    const err = this._validate(code, pwd1, pwd2)
    if (err) { this.setData({ error: err }); wx.showToast({ title: err, icon: 'none' }); return }
    this.setData({ submitting: true, error: '' })
    try {
      if (this.data.BASE_URL) {
        await this._post(`${this.data.BASE_URL}/api/user/reset-password`, { uid: ui.uid || ui.openId || 'local-uid', username: ui.username || '', challengeId, code, newPassword: pwd1 })
      } else {
        const s = wx.getStorageSync('sms_reset') || {}; const now = Date.now();
        const ok = s.challengeId === challengeId && s.code === code && s.expireAt > now;
        if (!ok) throw new Error('验证码不正确或已过期')
        wx.setStorageSync('userInfo', Object.assign({}, ui, { password: pwd1 })); wx.removeStorageSync('sms_reset')
      }
      wx.showToast({ title: '密码已重置', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { this.setData({ submitting: false, error: (e && e.message) || '重置失败' }) }
  },
  _post(url, data) { return new Promise((resolve, reject) => { wx.request({ url, method: 'POST', data, header: { 'content-type': 'application/json' }, success: (res) => { if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data || {}); else reject(new Error(res.data && res.data.message || `HTTP ${res.statusCode}`)) }, fail: (err) => reject(new Error(err && err.errMsg || '网络错误')) }) }) }
})