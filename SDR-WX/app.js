App({
  onLaunch() {
    try {
      const cur = wx.getStorageSync('BASE_URL') || ''
      const base = cur && typeof cur === 'string' ? cur : 'http://localhost:8080'
      //const base = cur && typeof cur === 'string' ? cur : 'https://885250kz39la.vicp.fun'
      if (!cur) wx.setStorageSync('BASE_URL', base)
    } catch (e) {}
  },
  isLoggedIn() {
    const uid = wx.getStorageSync('uid') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    return !!uid && !!token
  },
  ensureLogin() {
    if (this.isLoggedIn()) return true
    wx.navigateTo({ url: '/pages/login/login' })
    return false
  },
  handleAuthFailure() {
    try {
      wx.removeStorageSync('satoken')
      wx.removeStorageSync('token')
      wx.removeStorageSync('uid')
      wx.removeStorageSync('role')
      wx.removeStorageSync('userInfo')
    } catch (e) {}
    try { wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' }) } catch (e) {}
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
