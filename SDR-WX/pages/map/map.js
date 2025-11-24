// pages/map/map.js
const mock = require('../../utils/mock.js')

Page({
  data: {
    latitude: 31.2304,
    longitude: 121.4737,
    markers: []
  },
  onLoad() {
    const events = mock.getEvents()
    const markers = (events || []).map((e, idx) => ({
      id: idx + 1,
      latitude: e.location.latitude,
      longitude: e.location.longitude,
      width: 24,
      height: 24,
      callout: {
        content: `${e.type}·${e.severity}`,
        color: '#fff',
        bgColor: (e.severity === '高' || e.severity === '危急') ? '#E54D42' : '#FF8F1F',
        padding: 4,
        display: 'ALWAYS'
      }
    }))
    this.setData({ markers })
    wx.getLocation({
      type: 'gcj02',
      success: (res) => this.setData({ latitude: res.latitude, longitude: res.longitude }),
      fail: () => {}
    })
  }
})