const mock = require('../../utils/mock.js')

Page({
  data: {
    types: ['医疗', '火灾', '洪涝', '地震', '被困'],
    severities: ['低', '中', '高', '危急'],
    form: { type: '', severity: '', location: {}, detail: '', media: [] },
    contact: { name: '', phone: '' }
  },
  onTypeChange(e) { this.setData({ 'form.type': this.data.types[e.detail.value] }) },
  onSeverityChange(e) { this.setData({ 'form.severity': this.data.severities[e.detail.value] }) },
  chooseLocation() {
    wx.chooseLocation({
      success: (res) => this.setData({ 'form.location': res })
    })
  },
  chooseMedia() {
    wx.chooseMedia({ count: 3, mediaType: ['image', 'video'] })
      .then(res => this.setData({ 'form.media': res.tempFiles }))
  },
  onInputDetail(e) { this.setData({ 'form.detail': e.detail.value }) },
  onInputName(e) { this.setData({ 'contact.name': e.detail.value }) },
  onInputPhone(e) { this.setData({ 'contact.phone': e.detail.value }) },
  submit() {
    const { type, severity, location, detail } = this.data.form
    const { name, phone } = this.data.contact
    if (!type || !severity || !location || !location.latitude || !detail || !name || !phone) {
      wx.showToast({ title: '请完善信息', icon: 'none' })
      return
    }
    const urgencyMap = { '低': 1, '中': 2, '高': 3, '危急': 4 }
    mock.addRequest({
      category: type,
      urgency: urgencyMap[severity] || 2,
      location,
      detail,
      contact: { name, phone }
    })
    wx.showToast({ title: '已提交', icon: 'success' })
    setTimeout(() => wx.switchTab({ url: '/pages/requests/requests' }), 600)
  }
})