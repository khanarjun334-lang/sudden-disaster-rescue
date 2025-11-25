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
    const { username, password, confirm, phone, BASE_URL } = this.data
    if (!username || !password || !confirm) { wx.showToast({ title: '请填写完整', icon: 'none' }); return }
    if (password !== confirm) { wx.showToast({ title: '两次密码不一致', icon: 'none' }); return }
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    this.setData({ submitting: true })
    const header = { 'content-type': 'application/json' }
    const fullPhone = phone ? ('86' + String(phone).replace(/^86/, '')) : ''
    wx.request({
      url: `${BASE_URL}/api/auth/password/register`,
      method: 'POST',
      data: { username, password, phone: fullPhone, nickname: username },
      header,
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          wx.showToast({ title: '注册成功', icon: 'success' })
          setTimeout(() => wx.navigateBack(), 500)
        } else {
          wx.showToast({ title: '注册失败', icon: 'none' })
          this.setData({ submitting: false })
        }
      },
      fail: () => { wx.showToast({ title: '网络错误', icon: 'none' }); this.setData({ submitting: false }) }
    })
  }
})
