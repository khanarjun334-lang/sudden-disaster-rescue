// pages/profile/profile.js

Page({
  data: {
    userInfo: null,
    canOpenData: true,
    displayName: '游客',
    hasUserInfo: false
  },
  onLoad() {
    try { this.setData({ canOpenData: !!wx.canIUse('open-data.type.userAvatarUrl') }) } catch (e) {}
  },
  onShow() {
    const base = wx.getStorageSync('BASE_URL') || ''
    const app = getApp()
    const logged = app && app.isLoggedIn && app.isLoggedIn()
    const ui0 = logged ? (wx.getStorageSync('userInfo') || null) : null
    const avatar0 = (ui0 && ui0.avatarUrl) || ''
    const full0 = avatar0 ? (avatar0.startsWith('http') ? avatar0 : (base ? `${base}${avatar0}` : avatar0)) : ''
    const ui = ui0 ? Object.assign({}, ui0, full0 ? { avatarUrl: full0 } : {}) : null
    const name = (ui && (ui.username || ui.nickname || ui.nickName)) || '游客'
    this.setData({ userInfo: ui, displayName: name, hasUserInfo: !!ui && !!logged })
    const uid = wx.getStorageSync('uid') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (base && uid && token) {
      const header = Object.assign({}, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
      wx.request({
        url: `${base}/api/users/getById/${uid}`,
        method: 'GET',
        header,
        success: (res) => {
          const code = Number((res && res.statusCode) || 200)
          if (code === 401) {
            const app = getApp(); app.handleAuthFailure();
            this.setData({ userInfo: null, displayName: '游客', hasUserInfo: false })
            return
          }
          const data = (res.data && res.data.data) || {}
          const avatar = data.avatarUrl || ''
          const full = avatar ? (avatar.startsWith('http') ? avatar : `${base}${avatar}`) : ''
          const merged = Object.assign({}, data, full ? { avatarUrl: full } : {})
          try { wx.setStorageSync('userInfo', merged) } catch (e) {}
          try {
            const roleVal = merged && (merged.userType || merged.role)
            if (roleVal) wx.setStorageSync('role', roleVal)
          } catch (e) {}
          const name2 = (merged && (merged.username || merged.nickname || merged.nickName)) || this.data.displayName
          this.setData({ userInfo: merged, displayName: name2, hasUserInfo: !!merged })
        }
      })
    }
  },
  toInfo() { wx.navigateTo({ url: '/pages/profile/info/info' }) },
  toAbout() { wx.navigateTo({ url: '/pages/profile/about/about' }) },
  toFeedback() { wx.navigateTo({ url: '/pages/profile/feedback/feedback' }) },
  toLogin() { wx.navigateTo({ url: '/pages/login/login' }) },
  reAuthLocation() {
    wx.openSetting({
      success: () => { wx.getLocation({ type: 'gcj02' }) }
    })
  },
  logout() {
    try {
      wx.removeStorageSync('userInfo')
      wx.removeStorageSync('uid')
      wx.removeStorageSync('satoken')
      wx.removeStorageSync('token')
      this.setData({ userInfo: null, displayName: '游客', hasUserInfo: false })
      wx.showToast({ title: '已退出', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '退出失败', icon: 'none' })
    }
  }
})
