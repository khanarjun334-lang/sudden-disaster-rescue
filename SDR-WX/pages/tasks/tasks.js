

Page({
  data: { authorized: false, list: [], sheetOpen: false, applyRemark: '', applyPhotos: [], submitting: false },
  onShow() {
    const role = wx.getStorageSync('role') || ''
    const authorized = role === 'volunteer' || role === 'rescue' || role === '队伍成员' || role === '志愿者'
    this.setData({ authorized })
    if (!authorized) return
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const uid = wx.getStorageSync('uid') || ''
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.request({
      url: `${BASE_URL}/api/tasks/getAll`,
      method: 'GET',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const result = res.data || {}
        const arr = Array.isArray(result.data) ? result.data : []
        const listBase = arr.map(t => ({
          id: t.id,
          status: t.status || '',
          createdAt: t.createdAt || '',
          detail: t.description || (t.event && t.event.title) || '',
          location: {
            latitude: t.event && Number(t.event.centerLatitude) || 0,
            longitude: t.event && Number(t.event.centerLongitude) || 0,
            address: (t.event && t.event.address) || ''
          }
        }))
        if (!uid) { this.setData({ list: listBase }); return }
        wx.request({
          url: `${BASE_URL}/api/task-assignments/getAll`,
          method: 'GET',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res2) => {
            const r2 = res2.data || {}
            const a2 = Array.isArray(r2.data) ? r2.data : []
            const myIds = {}
            a2.forEach(a => {
              const au = a && a.assigneeUser
              const tid = a && a.task && a.task.id
              if (au && String(au.id) === String(uid) && tid != null) { myIds[String(tid)] = true }
            })
            const merged = listBase.map(it => Object.assign({}, it, { mine: !!myIds[String(it.id)] }))
            this.setData({ list: merged })
          },
          fail: () => { this.setData({ list: listBase }) }
        })
      },
      fail: () => { wx.showToast({ title: '获取任务失败', icon: 'none' }) }
    })
  },
  openApplySheet() { this.setData({ sheetOpen: true }) },
  closeApplySheet() { if (!this.data.submitting) this.setData({ sheetOpen: false }) },
  onApplyRemarkInput(e) { this.setData({ applyRemark: e.detail.value }) },
  chooseApplyPhotos() {
    const limit = 3
    wx.chooseImage({ count: limit, sizeType: ['compressed'], sourceType: ['camera','album'] })
      .then(res => {
        const cur = this.data.applyPhotos || []
        const photos = cur.concat(res.tempFilePaths).slice(0, limit)
        this.setData({ applyPhotos: photos })
      })
  },
  submitApplication() {
    const remark = (this.data.applyRemark || '').trim()
    const photos = this.data.applyPhotos || []
    if (!remark) { wx.showToast({ title: '请填写申请说明', icon: 'none' }); return }
    const app = getApp()
    if (!app.ensureLogin()) { return }
    this.setData({ submitting: true })
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const uid = wx.getStorageSync('uid') || ''
    const tryUpload = (filePath) => {
      if (!BASE_URL || !token) return Promise.resolve(filePath)
      return new Promise((resolve) => {
        wx.uploadFile({
          url: `${BASE_URL}/api/files/upload`,
          filePath,
          name: 'file',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => { let json={}; try { json = JSON.parse(res.data) } catch(e){}; resolve(json.data || json.url || filePath) },
          fail: () => resolve(filePath)
        })
      })
    }
    Promise.all(photos.map(p => tryUpload(p))).then(urls => {
      const record = { userId: uid, remark, images: urls, createdAt: new Date().toISOString() }
      try {
        const arr = wx.getStorageSync('volunteer_applications') || []
        arr.push(record)
        wx.setStorageSync('volunteer_applications', arr)
      } catch (e) {}
      wx.showToast({ title: '已提交（占位）', icon: 'success' })
      this.setData({ submitting: false, sheetOpen: false, applyRemark: '', applyPhotos: [] })
    }).catch(() => {
      wx.showToast({ title: '提交失败', icon: 'none' })
      this.setData({ submitting: false })
    })
  },
  toLogin() { wx.navigateTo({ url: '/pages/login/login' }) },
  openTask(e) {
    const id = (e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.id) || ''
    if (!id) return
    const item = (this.data.list || []).find(it => String(it.id) === String(id)) || {}
    const { latitude, longitude } = item.location || {}
    const address = (item.location && (item.location.address || item.location.name)) || ''
    const status = item.status || ''
    const detail = item.detail || ''
    const createdAt = item.createdAt || ''
    const qs = `id=${encodeURIComponent(id)}&latitude=${encodeURIComponent(latitude || 0)}&longitude=${encodeURIComponent(longitude || 0)}&address=${encodeURIComponent(address || '')}&status=${encodeURIComponent(status)}&detail=${encodeURIComponent(detail)}&createdAt=${encodeURIComponent(createdAt)}`
    wx.navigateTo({ url: `/pages/tasks/detail/detail?${qs}` })
  }
})
