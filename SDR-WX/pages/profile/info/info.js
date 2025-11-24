Page({
  data: {
    userInfo: null,
    username: '',
    phone: '',
    maskedPhone: '',
    passwordSet: false
  },
  onShow() {
    const ui = wx.getStorageSync('userInfo') || {}
    const phone = ui.phone || ''
    const masked = phone ? phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : ''
    this.setData({
      userInfo: ui,
      username: ui.username || ui.nickName || '',
      phone,
      maskedPhone: masked,
      passwordSet: !!ui.password
    })
  },
  getProfile() {
    if (!wx.getUserProfile) { wx.showToast({ title: '基础库较低', icon: 'none' }); return }
    wx.getUserProfile({ desc: '用于完善个人信息' }).then(res => {
      const ui = Object.assign({}, wx.getStorageSync('userInfo') || {}, res.userInfo)
      wx.setStorageSync('userInfo', ui)
      this.onShow()
      wx.showToast({ title: '授权成功', icon: 'success' })
    }).catch(() => wx.showToast({ title: '授权取消', icon: 'none' }))
  },
  goEditUsername() { wx.navigateTo({ url: '/pages/profile/info/edit-username' }) },
  goChangePassword() { wx.navigateTo({ url: '/pages/profile/info/change-password' }) },
  goRebindPhone() { wx.navigateTo({ url: '/pages/profile/info/rebind-phone' }) },
  goForgotPassword() { wx.navigateTo({ url: '/pages/profile/info/forgot-password' }) }
})