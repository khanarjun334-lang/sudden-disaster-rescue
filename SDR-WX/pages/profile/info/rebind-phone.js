Page({
  data: {
    phone: { old: '', new: '', newValid: false, codeOld: '', codeNew: '', challengeOld: '', challengeNew: '', sendingOld: false, sendingNew: false, countdownOld: 0, countdownNew: 0, submitting: false, error: '' },
    BASE_URL: ''
  },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ 'phone.old': ui.phone || '', BASE_URL: base })
  },
  onInputCodeOld(e) { this.setData({ 'phone.codeOld': e.detail.value }) },
  onInputPhoneNew(e) { const v = e.detail.value; const ok = /^1[3-9]\d{9}$/.test(v); this.setData({ 'phone.new': v, 'phone.newValid': ok }) },
  onInputCodeNew(e) { this.setData({ 'phone.codeNew': e.detail.value }) },
  _startCountdown(which) { const key = which === 'old' ? 'phone.countdownOld' : 'phone.countdownNew'; this.setData({ [key]: 60 }); const timer = setInterval(() => { const v = (which === 'old' ? this.data.phone.countdownOld : this.data.phone.countdownNew) - 1; this.setData({ [key]: v }); if (v <= 0) clearInterval(timer) }, 1000) },
  async sendCodeOld() {
    if (!this.data.phone.old) { wx.showToast({ title: '未绑定旧手机号', icon: 'none' }); return }
    this.setData({ 'phone.sendingOld': true, 'phone.error': '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/auth/sms/send`, { countryCode: '86', phone: (this.data.phone.old || '').replace(/^86/, ''), scene: 'unbind' })
      this._startCountdown('old')
    } catch (e) { this.setData({ 'phone.error': (e && e.message) || '发送旧号验证码失败' }) }
    finally { this.setData({ 'phone.sendingOld': false }) }
  },
  async sendCodeNew() {
    if (!this.data.phone.newValid) { wx.showToast({ title: '新手机号不合法', icon: 'none' }); return }
    this.setData({ 'phone.sendingNew': true, 'phone.error': '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/auth/sms/send`, { countryCode: '86', phone: this.data.phone.new, scene: 'rebind' })
      this._startCountdown('new')
    } catch (e) { this.setData({ 'phone.error': (e && e.message) || '发送新号验证码失败' }) }
    finally { this.setData({ 'phone.sendingNew': false }) }
  },
  async confirmRebindPhone() {
    const ui = wx.getStorageSync('userInfo') || {}
    const { old, new: np, newValid, codeOld, codeNew } = this.data.phone
    if (!old) { this.setData({ 'phone.error': '未绑定旧手机号' }); return }
    if (!newValid) { this.setData({ 'phone.error': '新手机号格式不正确' }); return }
    if (old === np) { this.setData({ 'phone.error': '新手机号不能与旧手机号相同' }); return }
    if (!codeOld) { this.setData({ 'phone.error': '请输入旧号验证码并先获取验证码' }); return }
    if (!codeNew) { this.setData({ 'phone.error': '请输入新号验证码并先获取验证码' }); return }
    this.setData({ 'phone.submitting': true, 'phone.error': '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/users/phone/rebind`, { countryCodeOld: '86', oldCode: codeOld, countryCodeNew: '86', newCode: codeNew, newPhone: np })
      wx.showToast({ title: '手机号已换绑', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { this.setData({ 'phone.submitting': false, 'phone.error': (e && e.message) || '换绑失败' }) }
  },
  _post(url, data) {
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const header = Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
    return new Promise((resolve, reject) => { wx.request({ url, method: 'POST', data, header, success: (res) => { if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data || {}); else reject(new Error((res.data && res.data.message) || `HTTP ${res.statusCode}`)) }, fail: (err) => reject(new Error((err && err.errMsg) || '网络错误')) }) })
  }
})
