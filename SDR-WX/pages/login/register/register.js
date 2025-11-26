Page({
  data: { username: '', password: '', confirm: '', phone: '', BASE_URL: '', submitting: false },
  onLoad() {
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ BASE_URL: base })
  },
  onInputUsername(e) { this.setData({ username: e.detail.value }) },
  onInputPassword(e) { this.setData({ password: e.detail.value }) },
  onInputConfirm(e) { this.setData({ confirm: e.detail.value }) },
  onInputPhone(e) { this.setData({ phone: e.detail.value }) },
  submit() {
    const { phone, BASE_URL } = this.data
    const username = (this.data.username || '').trim()
    const password = (this.data.password || '').trim()
    const confirm = (this.data.confirm || '').trim()
    if (!username || !password || !confirm) { wx.showToast({ title: '请填写完整', icon: 'none' }); return }
    if (password !== confirm) { wx.showToast({ title: '两次密码不一致', icon: 'none' }); return }
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    this.setData({ submitting: true })
    const header = { 'content-type': 'application/json' }
    const fullPhone = phone ? ('86' + String(phone).replace(/^86/, '')) : null
    wx.request({
      url: `${BASE_URL}/api/auth/password/register`,
      method: 'POST',
      data: { username, password, phone: fullPhone, nickname: username },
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
        wx.request({
          url: `${BASE_URL}/api/auth/password/login`,
          method: 'POST',
          data: { login: username, password },
          header,
          success: (res2) => {
            const r2 = res2.data || {}
            const code = Number(r2.code || res2.statusCode || 0)
            if (code === 404) { wx.showToast({ title: '注册未生效，请稍后重试', icon: 'none' }); this.setData({ submitting: false }); return }
            const payload = r2.data || {}
            const uid = payload.userId
            const token = payload.tokenValue || payload.token || ''
            const role = payload.role || '用户'
            if (!uid || !token) { wx.showToast({ title: '登录失败', icon: 'none' }); this.setData({ submitting: false }); return }
            wx.setStorageSync('satoken', token)
            wx.setStorageSync('uid', uid)
            wx.setStorageSync('role', role)
            setTimeout(() => { this.setData({ submitting: false }); wx.switchTab({ url: '/pages/profile/profile' }) }, 300)
          },
          fail: () => { wx.showToast({ title: '登录失败', icon: 'none' }); this.setData({ submitting: false }) }
        })
      },
      fail: () => { wx.showToast({ title: '网络错误', icon: 'none' }); this.setData({ submitting: false }) }
    })
  }
})
