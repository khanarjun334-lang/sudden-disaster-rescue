// pages/profile/profile.js
const mock = require('../../utils/mock.js')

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
    const ui = wx.getStorageSync('userInfo') || null
    const name = ui && ui.nickName ? ui.nickName : '游客'
    this.setData({ userInfo: ui, displayName: name, hasUserInfo: !!ui })
  },
  toInfo() { wx.navigateTo({ url: '/pages/profile/info/info' }) },
  toAbout() { wx.navigateTo({ url: '/pages/profile/about/about' }) },
  toFeedback() { wx.navigateTo({ url: '/pages/profile/feedback/feedback' }) },
  reAuthLocation() {
    wx.openSetting({
      success: () => { wx.getLocation({ type: 'gcj02' }) }
    })
  },
  clearMock() {
    try {
      wx.removeStorageSync('mock_events')
      wx.removeStorageSync('mock_requests')
      wx.removeStorageSync('mock_messages')
      wx.removeStorageSync('mock_seeded')
      mock.seedMockData()
      wx.showToast({ title: '模拟数据已重置', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },
  logout() {
    try {
      wx.removeStorageSync('userInfo')
      wx.removeStorageSync('uid')
      this.setData({ userInfo: null, displayName: '游客', hasUserInfo: false })
      wx.showToast({ title: '已退出', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '退出失败', icon: 'none' })
    }
  }
})