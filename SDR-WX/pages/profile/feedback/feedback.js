const mock = require('../../../utils/mock.js')

Page({
  data: { feedback: '', submitting: false },
  onInputFeedback(e) { this.setData({ feedback: e.detail.value }) },
  submitFeedback() {
    const content = (this.data.feedback || '').trim()
    if (!content) { wx.showToast({ title: '请填写反馈内容', icon: 'none' }); return }
    this.setData({ submitting: true })
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const uid = wx.getStorageSync('uid') || ('u_' + Date.now())
    wx.setStorageSync('uid', uid)
    const ui = wx.getStorageSync('userInfo') || {}
    const payload = { userId: uid, phone: ui.phone || '', content }
    if (BASE_URL) {
      wx.request({
        url: `${BASE_URL}/api/feedback`,
        method: 'POST',
        data: payload,
        header: { 'content-type': 'application/json' },
        success: () => { wx.showToast({ title: '反馈已提交', icon: 'success' }); this._after() },
        fail: () => this._fallback(payload)
      })
    } else {
      this._fallback(payload)
    }
  },
  _fallback(payload) {
    try { mock.addFeedback(payload); wx.showToast({ title: '本地已保存', icon: 'success' }); this._after() }
    catch (e) { wx.showToast({ title: '提交失败', icon: 'none' }); this.setData({ submitting: false }) }
  },
  _after() { this.setData({ submitting: false, feedback: '' }) }
})