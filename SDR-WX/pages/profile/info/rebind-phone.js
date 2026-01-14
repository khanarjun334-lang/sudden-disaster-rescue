// 换绑邮箱页面（原换绑手机号）
Page({
  data: {
    oldEmail: '',
    newEmail: '',
    newEmailValid: false,
    codeOld: '',
    codeNew: '',
    sendingOld: false,
    sendingNew: false,
    countdownOld: 0,
    countdownNew: 0,
    submitting: false,
    error: '',
    BASE_URL: ''
  },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ oldEmail: ui.email || '', BASE_URL: base })
  },
  onInputCodeOld(e) { this.setData({ codeOld: e.detail.value }) },
  onInputEmailNew(e) { 
    const v = e.detail.value
    const ok = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)
    this.setData({ newEmail: v, newEmailValid: ok }) 
  },
  onInputCodeNew(e) { this.setData({ codeNew: e.detail.value }) },
  _startCountdown(which) { 
    const key = which === 'old' ? 'countdownOld' : 'countdownNew'
    this.setData({ [key]: 60 })
    const timer = setInterval(() => { 
      const v = (which === 'old' ? this.data.countdownOld : this.data.countdownNew) - 1
      this.setData({ [key]: v })
      if (v <= 0) clearInterval(timer) 
    }, 1000) 
  },
  async sendCodeOld() {
    if (!this.data.oldEmail) { 
      wx.showToast({ title: '未绑定旧邮箱', icon: 'none' })
      return 
    }
    this.setData({ sendingOld: true, error: '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/auth/email/send`, { 
        email: this.data.oldEmail, 
        scene: 'unbind' 
      })
      wx.showToast({ title: '验证码已发送', icon: 'success' })
      this._startCountdown('old')
    } catch (e) { 
      this.setData({ error: (e && e.message) || '发送旧邮箱验证码失败' }) 
    } finally { 
      this.setData({ sendingOld: false }) 
    }
  },
  async sendCodeNew() {
    if (!this.data.newEmailValid) { 
      wx.showToast({ title: '新邮箱格式不正确', icon: 'none' })
      return 
    }
    this.setData({ sendingNew: true, error: '' })
    try {
      if (!this.data.BASE_URL) throw new Error('后端未配置')
      await this._post(`${this.data.BASE_URL}/api/auth/email/send`, { 
        email: this.data.newEmail, 
        scene: 'rebind' 
      })
      wx.showToast({ title: '验证码已发送', icon: 'success' })
      this._startCountdown('new')
    } catch (e) { 
      this.setData({ error: (e && e.message) || '发送新邮箱验证码失败' }) 
    } finally { 
      this.setData({ sendingNew: false }) 
    }
  },
  async confirmRebind() {
    const { oldEmail, newEmail, newEmailValid, codeOld, codeNew, BASE_URL } = this.data
    if (!oldEmail) { this.setData({ error: '未绑定旧邮箱' }); return }
    if (!newEmailValid) { this.setData({ error: '新邮箱格式不正确' }); return }
    if (oldEmail === newEmail) { this.setData({ error: '新邮箱不能与旧邮箱相同' }); return }
    if (!codeOld) { this.setData({ error: '请输入旧邮箱验证码' }); return }
    if (!codeNew) { this.setData({ error: '请输入新邮箱验证码' }); return }
    this.setData({ submitting: true, error: '' })
    try {
      if (!BASE_URL) throw new Error('后端未配置')
      await this._post(`${BASE_URL}/api/users/email/rebind`, { 
        oldEmail,
        oldCode: codeOld, 
        newEmail, 
        newCode: codeNew 
      })
      // 更新本地存储
      const ui = wx.getStorageSync('userInfo') || {}
      ui.email = newEmail
      wx.setStorageSync('userInfo', ui)
      wx.showToast({ title: '邮箱已换绑', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 300)
    } catch (e) { 
      this.setData({ submitting: false, error: (e && e.message) || '换绑失败' }) 
    }
  },
  _post(url, data) {
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const header = Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
    return new Promise((resolve, reject) => { 
      wx.request({ 
        url, 
        method: 'POST', 
        data, 
        header, 
        success: (res) => { 
          if (res.statusCode >= 200 && res.statusCode < 300 && res.data && res.data.success !== false) {
            resolve(res.data || {})
          } else {
            reject(new Error((res.data && res.data.message) || `HTTP ${res.statusCode}`)) 
          }
        }, 
        fail: (err) => reject(new Error((err && err.errMsg) || '网络错误')) 
      }) 
    })
  }
})
