// pages/messages/messages.js
const mock = require('../../utils/mock.js')

Page({
  data: { list: [] },
  onShow() {
    const list = mock.getMessages()
    this.setData({ list })
  },
  markRead(e) {
    const id = e.currentTarget.dataset.id
    const list = (this.data.list || []).map(m => m.id === id ? { ...m, unread: false } : m)
    this.setData({ list })
    try { wx.setStorageSync('mock_messages', list) } catch (err) {}
  }
})