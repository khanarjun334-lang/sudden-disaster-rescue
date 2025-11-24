Page({
  data: { username: '', error: '', saving: false },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    this.setData({ username: ui.username || ui.nickName || '' })
  },
  onInput(e) { this.setData({ username: e.detail.value }) },
  _validate(name) {
    const v = (name || '').trim(); if (!v) return '用户名不能为空'; if (v.length < 2) return '用户名至少2个字符'; return ''
  },
  save() {
    const err = this._validate(this.data.username)
    if (err) { this.setData({ error: err }); wx.showToast({ title: err, icon: 'none' }); return }
    this.setData({ saving: true, error: '' })
    const ui = wx.getStorageSync('userInfo') || {}
    wx.setStorageSync('userInfo', Object.assign({}, ui, { username: this.data.username, nickName: this.data.username }))
    this.setData({ saving: false })
    wx.showToast({ title: '用户名已保存', icon: 'success' })
    setTimeout(() => wx.navigateBack(), 300)
  }
})