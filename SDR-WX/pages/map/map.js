// pages/map/map.js

Page({
  data: {
    latitude: 31.2304,
    longitude: 121.4737,
    markers: []
  },
  onLoad() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (BASE_URL) {
      wx.request({
        url: `${BASE_URL}/api/events/getAll`,
        method: 'GET',
        header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
        success: (res) => {
          const result = res.data || {}
          const arr = Array.isArray(result.data) ? result.data : []
          const markers = (arr || []).map((e, idx) => ({
            id: e.id || (idx + 1),
            latitude: Number(e.centerLatitude) || 0,
            longitude: Number(e.centerLongitude) || 0,
            width: 24,
            height: 24,
            callout: {
              content: `${e.title || '事件'}·${typeof e.intensity === 'number' ? e.intensity : (e.status || '')}`,
              color: '#fff',
              bgColor: (e.intensity && e.intensity >= 3) ? '#E54D42' : '#FF8F1F',
              padding: 4,
              display: 'ALWAYS'
            }
          }))
          this.setData({ markers })
        },
        fail: () => { wx.showToast({ title: '获取事件失败', icon: 'none' }) }
      })
    } else {
      wx.showToast({ title: '后端未配置', icon: 'none' })
    }
    wx.getLocation({
      type: 'gcj02',
      success: (res) => this.setData({ latitude: res.latitude, longitude: res.longitude }),
      fail: () => {}
    })
  }
})
