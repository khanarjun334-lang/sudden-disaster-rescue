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
    const app = getApp()
    if (!app.ensureLogin()) { return }
    const urgencyMap = { '低': 1, '中': 2, '高': 3, '危急': 4 }
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const uid = wx.getStorageSync('uid') || ''
    if (!BASE_URL || !token || !uid) { wx.showToast({ title: '请先登录', icon: 'none' }); return }
    const uploadOne = (f) => new Promise((resolve) => {
      wx.uploadFile({
        url: `${BASE_URL}/api/files/upload`,
        filePath: (f && f.tempFilePath) || (f && f.path) || f,
        name: 'file',
        header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
        success: (res) => { let j={}; try { j = JSON.parse(res.data) } catch(e){}; resolve(j.data || j.url || '') },
        fail: () => resolve('')
      })
    })
    const files = Array.isArray(this.data.form.media) ? this.data.form.media : []
    Promise.all(files.map(uploadOne)).then(urls => {
      const payload = {
        reporter: { id: Number(uid) },
        templateCode: type,
        title: `${type}求助`,
        description: detail,
        level: urgencyMap[severity] || 2,
        latitude: Number(location.latitude),
        longitude: Number(location.longitude),
        address: location.address || location.name || '',
        mediaUrls: JSON.stringify(urls.filter(Boolean)),
        status: '待审核待验证'
      }
      wx.request({
        url: `${BASE_URL}/api/reports/create`,
        method: 'POST',
        data: payload,
        header: Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {}),
        success: () => { wx.showToast({ title: '已提交', icon: 'success' }); setTimeout(() => wx.switchTab({ url: '/pages/requests/requests' }), 600) },
        fail: () => wx.showToast({ title: '提交失败', icon: 'none' })
      })
    })
  }
})
