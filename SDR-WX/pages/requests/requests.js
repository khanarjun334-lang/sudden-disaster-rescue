// pages/requests/requests.js
const mock = require('../../utils/mock.js')

Page({
  data: { list: [] },
  onShow() {
    const raw = mock.getRequests()
    const list = (raw || []).map(it => {
      const progress = Array.isArray(it.progress) ? it.progress : []
      const latestLabel = progress.length ? progress[progress.length - 1].label : (it.status || '已提交')
      const timeline = progress.map(p => p.label).join(' · ')
      const displayStatus = it.status === '已接单' ? '已受理' : (it.status || '')
      return { ...it, latestLabel, timeline, displayStatus }
    })
    this.setData({ list })
  }
})