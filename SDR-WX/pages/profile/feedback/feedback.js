Page({
  data: { feedback: '', submitting: false },
  onInputFeedback(e) { this.setData({ feedback: e.detail.value }) },
  submitFeedback() {
    const content = (this.data.feedback || '').trim()
    if (!content) { wx.showToast({ title: '请填写反馈内容', icon: 'none' }); return }
    this.setData({ submitting: true })
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const uid = wx.getStorageSync('uid') || ''
    const ui = wx.getStorageSync('userInfo') || {}
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const payload = {
      sceneCode: 'user_feedback',
      channel: '站内通知',
      title: '用户反馈',
      content,
      audienceType: '全体用户',
      status: '待发送'
    }
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); this.setData({ submitting: false }); return }
    const header = Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
    wx.request({
      url: `${BASE_URL}/api/message-records/create`,
      method: 'POST',
      data: payload,
      header,
      success: () => { wx.showToast({ title: '反馈已提交', icon: 'success' }); this._after() },
      fail: () => { wx.showToast({ title: '提交失败', icon: 'none' }); this.setData({ submitting: false }) }
    })
  },
  _after() { this.setData({ submitting: false, feedback: '' }) }
})
