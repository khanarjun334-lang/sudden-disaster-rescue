Page({
  data: { username: '', nickname: '', error: '', saving: false, BASE_URL: '' },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const base = wx.getStorageSync('BASE_URL') || ''
    this.setData({ username: ui.username || ui.nickName || '', nickname: ui.nickname || ui.nickName || '', BASE_URL: base })
  },
  onInput(e) { this.setData({ username: e.detail.value }) },
  onInputNickname(e) { this.setData({ nickname: e.detail.value }) },
  _validate(name) {
    const v = (name || '').trim(); if (!v) return '用户名不能为空'; if (v.length < 2) return '用户名至少2个字符'; return ''
  },
  save() {
    const err = this._validate(this.data.username)
    if (err) { this.setData({ error: err }); wx.showToast({ title: err, icon: 'none' }); return }
    this.setData({ saving: true, error: '' })
    const uid = wx.getStorageSync('uid') || ''
    if (!this.data.BASE_URL || !uid) { this.setData({ saving: false, error: '后端未配置或未登录' }); wx.showToast({ title: '后端未配置或未登录', icon: 'none' }); return }
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const header = Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
    wx.request({
      url: `${this.data.BASE_URL}/api/users/update/${uid}`,
      method: 'PUT',
      data: { username: this.data.username, nickname: this.data.nickname },
      header,
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          const ui = wx.getStorageSync('userInfo') || {}
          wx.setStorageSync('userInfo', Object.assign({}, ui, { username: this.data.username, nickname: this.data.nickname, nickName: this.data.nickname }))
          this.setData({ saving: false })
          wx.showToast({ title: '已保存', icon: 'success' })
          setTimeout(() => wx.navigateBack(), 300)
        } else {
          const msg = (res.data && res.data.message) || `HTTP ${res.statusCode}`
          this.setData({ saving: false, error: msg })
          wx.showToast({ title: '保存失败', icon: 'none' })
        }
      },
      fail: (err) => { this.setData({ saving: false, error: (err && err.errMsg) || '网络错误' }); wx.showToast({ title: '网络错误', icon: 'none' }) }
    })
  }
})
