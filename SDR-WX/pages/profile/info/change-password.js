Page({
  data: { pwd: { old: '', new1: '', new2: '', submitting: false, error: '' }, BASE_URL: '' },
  onShow() {
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ BASE_URL: base })
  },
  onInputOld(e) { this.setData({ 'pwd.old': e.detail.value }) },
  onInputNew1(e) { this.setData({ 'pwd.new1': e.detail.value }) },
  onInputNew2(e) { this.setData({ 'pwd.new2': e.detail.value }) },
  _validate(oldPwd, new1, new2, currentPwd) {
    if (!oldPwd && currentPwd) return '请输入旧密码'
    if (currentPwd && oldPwd !== currentPwd) return '旧密码不正确'
    if (!new1 || new1.length < 6) return '新密码至少6位'
    if (new1 !== new2) return '两次输入的新密码不一致'
    return ''
  },
  async submit() {
    const ui = wx.getStorageSync('userInfo') || {}
    const { old, new1, new2 } = this.data.pwd
    const err = this._validate(old, new1, new2, ui.password || '')
    if (err) { this.setData({ 'pwd.error': err }); wx.showToast({ title: err, icon: 'none' }); return }
    this.setData({ 'pwd.submitting': true, 'pwd.error': '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/users/password/change`, { oldPassword: old, newPassword: new1 })
      wx.showToast({ title: '密码已更新', icon: 'success' })
      this.setData({ 'pwd.submitting': false, 'pwd.old': '', 'pwd.new1': '', 'pwd.new2': '' })
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) {
      this.setData({ 'pwd.submitting': false, 'pwd.error': (e && e.message) || '修改失败' })
    }
  },
  _post(url, data) {
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const header = Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
    return new Promise((resolve, reject) => { wx.request({ url, method: 'POST', data, header, success: (res) => { if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data || {}); else reject(new Error((res.data && res.data.message) || `HTTP ${res.statusCode}`)) }, fail: (err) => reject(new Error((err && err.errMsg) || '网络错误')) }) })
  }
})
