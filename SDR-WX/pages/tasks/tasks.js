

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
      url: `${BASE_URL}/api/tasks/my-items`,
      method: 'GET',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        if (res && Number(res.statusCode) === 401) {
          this.setData({ authorized: false, list: [] })
          const app = getApp(); app.handleAuthFailure();
          return
        }
        if (res && Number(res.statusCode) === 404) {
          wx.showToast({ title: '接口未部署或服务未重启', icon: 'none' })
          this.setData({ list: [] })
          return
        }
        const result = res.data || {}
        if (result && Number(result.code) === 401) {
          this.setData({ authorized: false, list: [] })
          const app = getApp(); app.handleAuthFailure();
          return
        }
        const arr = Array.isArray(result.data) ? result.data : []
        const norm = (s) => {
          const v = String(s || '').trim()
          if (!v) return ''
          const map = {
            'assigned': '已指派执行人',
            'in_progress': '执行中',
            'completed': '已完成',
            'cancelled': '已取消',
            'rejected': '已拒绝',
            'created': '已创建待处置'
          }
          return map[v] || v
        }
        const byTask = {}
        arr.forEach(x => {
          const tid = (x && (x.taskId || (x.task && x.task.id) || x.id))
          if (tid == null) return
          const candidate = {
            id: tid,
            status: norm(x.taskStatus || x.assignmentStatus || ''),
            createdAt: (x.taskCreatedAt || x.assignmentCreatedAt || ''),
            detail: (x.taskDescription || x.eventTitle || ''),
            location: {
              latitude: Number(x.centerLatitude || (x.event && x.event.centerLatitude) || 0) || 0,
              longitude: Number(x.centerLongitude || (x.event && x.event.centerLongitude) || 0) || 0,
              address: ''
            },
            mine: true,
            teamName: x.teamName || '',
            roleHint: x.roleHint || ''
          }
          const old = byTask[String(tid)]
          const prio = (s) => (s === '执行中' ? 3 : s === '已接受' ? 2 : s === '已指派执行人' ? 1 : 0)
          if (!old || prio(candidate.status) > prio(old.status)) { byTask[String(tid)] = candidate }
        })
        const list = Object.keys(byTask).map(k => byTask[k])
        this.setData({ list })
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
