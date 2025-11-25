// pages/requests/requests.js


Page({
  data: { list: [] },
  onShow() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const uid = Number(wx.getStorageSync('uid') || 0)
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${BASE_URL}/api/reports/getAll`,
      method: 'GET',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const result = res.data || {}
        let arr = Array.isArray(result.data) ? result.data : []
        if (uid > 0) { arr = arr.filter(r => r && r.reporter && Number(r.reporter.id) === uid) }
        const list = arr.map(r => {
          const status = r.status || 'PENDING'
          const latestLabel = status
          const timeline = status
          const displayStatus = status
          const location = {
            latitude: Number(r.latitude) || 0,
            longitude: Number(r.longitude) || 0,
            address: r.address || ''
          }
          return {
            id: r.id,
            category: r.templateCode || '现场险情',
            urgency: r.level || 2,
            location,
            detail: r.description || r.title || '',
            contact: { name: r.reporter && r.reporter.nickname || '', phone: r.reporter && r.reporter.phone || '' },
            status,
            progress: [],
            latestLabel,
            timeline,
            displayStatus,
            updatedAt: r.updatedAt,
            createdAt: r.createdAt
          }
        })
        this.setData({ list })
      },
      fail: () => { wx.showToast({ title: '获取上报失败', icon: 'none' }) }
    })
  },
})
