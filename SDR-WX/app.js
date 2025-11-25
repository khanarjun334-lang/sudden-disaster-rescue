App({
  onLaunch() {
    try {
      const cur = wx.getStorageSync('BASE_URL') || ''
      const base = cur && typeof cur === 'String' ? cur : 'http://localhost:8080'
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
  }
})
