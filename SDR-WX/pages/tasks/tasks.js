

Page({
  data: { authorized: false, list: [], sheetOpen: false, applyRemark: '', applyPhotos: [], submitting: false, applyStatus: '', applyReviewComment: '' },
  onShow() {
    const role = wx.getStorageSync('role') || ''
    const authorized = role === 'volunteer' || role === 'rescue' || role === '队伍成员' || role === '志愿者'
    this.setData({ authorized })
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!authorized) {
      if (BASE_URL && token) {
        wx.request({
          url: `${BASE_URL}/api/volunteer-applications/my`,
          method: 'GET',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            if (res && Number(res.statusCode) === 401) { const app = getApp(); app.handleAuthFailure(); return }
            const result = res.data || {}
            const va = result.data || null
            const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
            const s = va ? map[String(va.status || '').trim().toLowerCase()] || (va.status || '') : ''
            const rc = va && va.reviewerComment ? String(va.reviewerComment) : ''
            this.setData({ applyStatus: s || '', applyReviewComment: rc })
            if (String(s) === '已通过') {
              try { wx.setStorageSync('role', '志愿者') } catch (e) {}
              this.setData({ authorized: true })
              this._loadMyTasks(BASE_URL, token)
            }
          }
        })
      }
      return
    }
    this._loadMyTasks(BASE_URL, token)
  },
  _loadMyTasks(BASE_URL, token) {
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
            'created': '待确认'
          }
          return map[v] || v
        }
        const getStatusColor = (status) => {
          const s = String(status || '').trim()
          if (s.includes('待接受') || s.includes('待确认') || s.includes('已指派')) return '#FF8F1F' // 橙色
          if (s.includes('执行中') || s.includes('已接受')) return '#07c160' // 绿色
          if (s.includes('已完成')) return '#999' // 灰色
          if (s.includes('已取消') || s.includes('已拒绝')) return '#999' // 灰色
          return '#07c160' // 默认绿色
        }
        const byTask = {}
        arr.forEach(x => {
          const tid = (x && (x.taskId || (x.task && x.task.id) || x.id))
          if (tid == null) return
          const status = norm(x.taskStatus || x.assignmentStatus || '')
          const candidate = {
            id: tid,
            assignmentId: (x.assignmentId || (x.assignment && x.assignment.id) || null),
            eventId: (x.eventId || (x.event && x.event.id) || null),
            status,
            statusColor: getStatusColor(status),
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
      wx.request({
        url: `${BASE_URL}/api/volunteer-applications/create`,
        method: 'POST',
        data: { remark, imageUrls: urls },
        header: Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {}),
        success: (res) => {
          const code = Number((res && res.statusCode) || 200)
          const body = res && res.data || {}
          if (code === 401 || Number(body && body.code) === 401) { app.handleAuthFailure(); this.setData({ submitting: false }); return }
          if (code >= 200 && code < 300 && (body && body.success !== false)) {
            wx.showToast({ title: '已提交', icon: 'success' })
            const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
            const va = body && body.data || {}
            const s = map[String(va.status || '').trim().toLowerCase()] || (va.status || '')
            this.setData({ submitting: false, sheetOpen: false, applyRemark: '', applyPhotos: [], applyStatus: s })
          } else {
            const msg = (body && body.message) || '提交失败'
            wx.showToast({ title: String(msg), icon: 'none' })
            this.setData({ submitting: false })
          }
        },
        fail: () => { wx.showToast({ title: '提交失败', icon: 'none' }); this.setData({ submitting: false }) }
      })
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
    const assignmentId = item.assignmentId || ''
    const eventId = item.eventId || ''
    const qs = `id=${encodeURIComponent(id)}&assignmentId=${encodeURIComponent(assignmentId)}&eventId=${encodeURIComponent(eventId)}&latitude=${encodeURIComponent(latitude || 0)}&longitude=${encodeURIComponent(longitude || 0)}&address=${encodeURIComponent(address || '')}&status=${encodeURIComponent(status)}&detail=${encodeURIComponent(detail)}&createdAt=${encodeURIComponent(createdAt)}`
    wx.navigateTo({ url: `/pages/tasks/detail/detail?${qs}` })
  }
})
