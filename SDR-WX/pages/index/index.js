// index.js
const mock = require('../../utils/mock.js')

Page({
  data: {
    latitude: 31.2304,
    longitude: 121.4737,
    markers: [],
    sheetOpen: false,
    submitting: false,
    userId: '',
    form: { detail: '', photos: [] }
  },
  onLoad() {
    mock.seedMockData()
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        const marker = {
          id: 1,
          latitude: res.latitude,
          longitude: res.longitude,
          width: 24,
          height: 24,
          callout: { content: '当前位置', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' }
        }
        this.setData({ latitude: res.latitude, longitude: res.longitude, markers: [marker] })
      }
    })

    const uid = wx.getStorageSync('uid') || ('u_' + Date.now())
    wx.setStorageSync('uid', uid)
    this.setData({ userId: uid })
  },
  openSheet() { this.setData({ sheetOpen: true }) },
  closeSheet() { this.setData({ sheetOpen: false }) },
  onInputDetail(e) { this.setData({ 'form.detail': e.detail.value }) },
  choosePhotos() {
    wx.chooseImage({ count: 3, sizeType: ['compressed'], sourceType: ['camera','album'] })
      .then(res => {
        const photos = (this.data.form.photos || []).concat(res.tempFilePaths).slice(0, 3)
        this.setData({ 'form.photos': photos })
      })
  },
  submitReport() {
    const { detail, photos } = this.data.form
    if (!detail || !detail.trim()) {
      wx.showToast({ title: '请填写描述', icon: 'none' })
      return
    }
    this.setData({ submitting: true })

    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const tryUpload = (filePath) => {
      if (!BASE_URL) return Promise.resolve(filePath)
      return new Promise((resolve) => {
        wx.uploadFile({
          url: `${BASE_URL}/api/uploads`,
          filePath,
          name: 'file',
          success: (res) => {
            let data = {}
            try { data = JSON.parse(res.data) } catch (e) {}
            resolve(data.url || filePath)
          },
          fail: () => resolve(filePath)
        })
      })
    }

    Promise.all((photos || []).map(p => tryUpload(p))).then(imageUrls => {
      const payload = {
        userId: this.data.userId,
        latitude: this.data.latitude,
        longitude: this.data.longitude,
        description: detail,
        imageUrls
      }
      if (BASE_URL) {
        wx.request({
          url: `${BASE_URL}/api/reports`,
          method: 'POST',
          data: payload,
          header: { 'content-type': 'application/json' },
          success: () => {
            wx.showToast({ title: '已提交', icon: 'success' })
            this._afterSubmit()
          },
          fail: () => this._fallbackLocal(payload)
        })
      } else {
        this._fallbackLocal(payload)
      }
    })
  },
  _fallbackLocal(payload) {
    try {
      mock.addRequest({
        category: '现场险情',
        urgency: 2,
        location: { latitude: this.data.latitude, longitude: this.data.longitude },
        detail: payload.description,
        contact: { name: '用户', phone: '' }
      })
      wx.showToast({ title: '本地已保存', icon: 'success' })
      this._afterSubmit()
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
      this.setData({ submitting: false })
    }
  },
  _afterSubmit() {
    this.setData({ submitting: false, sheetOpen: false, 'form.detail': '', 'form.photos': [] })
  }
})
