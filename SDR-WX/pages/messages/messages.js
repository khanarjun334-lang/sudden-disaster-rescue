// pages/messages/messages.js


Page({
  data: { list: [] },
  onShow() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${BASE_URL}/api/message-records/getAll`,
      method: 'GET',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const result = res.data || {}
        const arr = Array.isArray(result.data) ? result.data : []
        const list = arr.map(m => ({
          id: m.id,
          title: m.title || '通知',
          body: m.content || '',
          unread: !m.deliveredAt,
          createdAt: m.createdAt || ''
        }))
        this.setData({ list })
      },
      fail: () => { wx.showToast({ title: '获取消息失败', icon: 'none' }) }
    })
  },
  markRead(e) {
    const id = e.currentTarget.dataset.id
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${BASE_URL}/api/message-records/delivered/${id}`,
      method: 'POST',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: () => {
        const list = (this.data.list || []).map(m => m.id === id ? Object.assign({}, m, { unread: false }) : m)
        this.setData({ list })
      },
      fail: () => wx.showToast({ title: '标记失败', icon: 'none' })
    })
  }
})
