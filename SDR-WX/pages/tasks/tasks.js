const mock = require('../../utils/mock.js')

Page({
  data: { authorized: false, list: [] },
  onShow() {
    const role = wx.getStorageSync('role') || ''
    const authorized = role === 'volunteer' || role === 'rescue'
    this.setData({ authorized })
    if (authorized) {
      const list = (mock.getRescueTasks ? mock.getRescueTasks() : [])
      this.setData({ list })
    }
  },
  toLogin() { wx.navigateTo({ url: '/pages/login/login' }) },
  openTask(e) {
    const id = (e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.id) || ''
    if (!id) return
    wx.navigateTo({ url: `/pages/tasks/detail/detail?id=${encodeURIComponent(id)}` })
  }
})