Page({
  data: {
    phone: { old: '', new: '', newValid: false, codeOld: '', codeNew: '', challengeOld: '', challengeNew: '', sendingOld: false, sendingNew: false, countdownOld: 0, countdownNew: 0, submitting: false, error: '' },
    BASE_URL: ''
  },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    this.setData({ 'phone.old': ui.phone || '' })
  },
  onInputCodeOld(e) { this.setData({ 'phone.codeOld': e.detail.value }) },
  onInputPhoneNew(e) { const v = e.detail.value; const ok = /^1[3-9]\d{9}$/.test(v); this.setData({ 'phone.new': v, 'phone.newValid': ok }) },
  onInputCodeNew(e) { this.setData({ 'phone.codeNew': e.detail.value }) },
  _startCountdown(which) { const key = which === 'old' ? 'phone.countdownOld' : 'phone.countdownNew'; this.setData({ [key]: 60 }); const timer = setInterval(() => { const v = (which === 'old' ? this.data.phone.countdownOld : this.data.phone.countdownNew) - 1; this.setData({ [key]: v }); if (v <= 0) clearInterval(timer) }, 1000) },
  async sendCodeOld() {
    if (!this.data.phone.old) { wx.showToast({ title: '未绑定旧手机号', icon: 'none' }); return }
    this.setData({ 'phone.sendingOld': true, 'phone.error': '' })
    try {
      let challengeId = ''
      if (this.data.BASE_URL) { const r = await this._post(`${this.data.BASE_URL}/api/sms/send`, { phone: this.data.phone.old, scene: 'unbind' }); challengeId = r.challengeId }
      else { const code = '' + Math.floor(100000 + Math.random() * 900000); challengeId = 'mock-' + Date.now(); wx.setStorageSync('sms_old', { challengeId, code, expireAt: Date.now() + 3 * 60 * 1000 }); wx.showToast({ title: `旧号验证码：${code}`, icon: 'none', duration: 2500 }) }
      this.setData({ 'phone.challengeOld': challengeId }); this._startCountdown('old')
    } catch (e) { this.setData({ 'phone.error': (e && e.message) || '发送旧号验证码失败' }) }
    finally { this.setData({ 'phone.sendingOld': false }) }
  },
  async sendCodeNew() {
    if (!this.data.phone.newValid) { wx.showToast({ title: '新手机号不合法', icon: 'none' }); return }
    this.setData({ 'phone.sendingNew': true, 'phone.error': '' })
    try {
      let challengeId = ''
      if (this.data.BASE_URL) { const r = await this._post(`${this.data.BASE_URL}/api/sms/send`, { phone: this.data.phone.new, scene: 'bind' }); challengeId = r.challengeId }
      else { const code = '' + Math.floor(100000 + Math.random() * 900000); challengeId = 'mock-' + Date.now(); wx.setStorageSync('sms_new', { challengeId, code, expireAt: Date.now() + 3 * 60 * 1000 }); wx.showToast({ title: `新号验证码：${code}`, icon: 'none', duration: 2500 }) }
      this.setData({ 'phone.challengeNew': challengeId }); this._startCountdown('new')
    } catch (e) { this.setData({ 'phone.error': (e && e.message) || '发送新号验证码失败' }) }
    finally { this.setData({ 'phone.sendingNew': false }) }
  },
  async confirmRebindPhone() {
    const ui = wx.getStorageSync('userInfo') || {}
    const { old, new: np, newValid, codeOld, codeNew, challengeOld, challengeNew } = this.data.phone
    if (!old) { this.setData({ 'phone.error': '未绑定旧手机号' }); return }
    if (!newValid) { this.setData({ 'phone.error': '新手机号格式不正确' }); return }
    if (old === np) { this.setData({ 'phone.error': '新手机号不能与旧手机号相同' }); return }
    if (!codeOld || !challengeOld) { this.setData({ 'phone.error': '请输入旧号验证码并先获取验证码' }); return }
    if (!codeNew || !challengeNew) { this.setData({ 'phone.error': '请输入新号验证码并先获取验证码' }); return }
    this.setData({ 'phone.submitting': true, 'phone.error': '' })
    try {
      if (this.data.BASE_URL) {
        await this._post(`${this.data.BASE_URL}/api/user/change-phone`, { uid: ui.uid || ui.openId || 'local-uid', username: ui.username || '', challengeOld, codeOld, challengeNew, codeNew, newPhone: np })
      } else {
        const o = wx.getStorageSync('sms_old') || {}; const n = wx.getStorageSync('sms_new') || {}; const now = Date.now();
        const okOld = o.challengeId === challengeOld && o.code === codeOld && o.expireAt > now;
        const okNew = n.challengeId === challengeNew && n.code === codeNew && n.expireAt > now;
        if (!okOld) throw new Error('旧号验证码不正确或已过期');
        if (!okNew) throw new Error('新号验证码不正确或已过期');
        wx.setStorageSync('userInfo', Object.assign({}, ui, { phone: np }));
        wx.removeStorageSync('sms_old'); wx.removeStorageSync('sms_new');
      }
      wx.showToast({ title: '手机号已换绑', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { this.setData({ 'phone.submitting': false, 'phone.error': (e && e.message) || '换绑失败' }) }
  },
  _post(url, data) { return new Promise((resolve, reject) => { wx.request({ url, method: 'POST', data, header: { 'content-type': 'application/json' }, success: (res) => { if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data || {}); else reject(new Error(res.data && res.data.message || `HTTP ${res.statusCode}`)) }, fail: (err) => reject(new Error(err && err.errMsg || '网络错误')) }) }) }
})