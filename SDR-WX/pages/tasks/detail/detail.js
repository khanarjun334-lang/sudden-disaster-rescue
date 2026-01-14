const AMAP_KEY = '360bebb818e8760456b1fb69b74e0b7c'
const DEFAULT_START_NAME = '桂林电子科技大学北海校区'
const DEFAULT_START = { latitude: 21.454021, longitude: 109.180346, name: DEFAULT_START_NAME }

Page({
  data: {
    task: {},
    assignmentId: '',
    eventId: '',
    dest: { latitude: 0, longitude: 0, name: '' },
    isDevtools: false,
    mapCenter: { latitude: 0, longitude: 0 },
    mapScale: 14,
    polyline: [],
    markers: [],
    start: { latitude: 0, longitude: 0, name: '' },
    selectingStart: false,
    showAcceptModal: false,
    taskPhase: 'pending' // pending, accepted, in_progress, completed, cancelled
  },

  onLoad(options) {
    const id = options && options.id ? decodeURIComponent(options.id) : ''
    const assignmentId = options && options.assignmentId ? decodeURIComponent(options.assignmentId) : ''
    const eventId = options && options.eventId ? decodeURIComponent(options.eventId) : ''
    const dest = {
      latitude: Number(options.latitude || 0),
      longitude: Number(options.longitude || 0),
      name: options.address ? decodeURIComponent(options.address) : '目的地'
    }
    // 解码状态参数
    const rawStatus = options.status ? decodeURIComponent(options.status) : ''
    const status = this.normalizeStatus(rawStatus)
    const taskPhase = this.getTaskPhase(status)
    console.log('任务详情加载 - rawStatus:', rawStatus, 'status:', status, 'taskPhase:', taskPhase)
    
    // 格式化时间
    const createdAt = options.createdAt ? this.formatDateTime(decodeURIComponent(options.createdAt)) : ''
    
    const task = { 
      id, 
      status, 
      detail: (options.detail ? decodeURIComponent(options.detail) : ''), 
      createdAt
    }
    const platform = (wx.getDeviceInfo && wx.getDeviceInfo().platform) || (wx.getSystemInfoSync().platform) || ''
    const isDevtools = platform === 'devtools'
    
    this.setData({ task, dest, isDevtools, assignmentId, eventId, taskPhase })
    
    // 如果是待指派状态，显示接受/拒绝弹窗
    if (taskPhase === 'pending') {
      this.setData({ showAcceptModal: true })
    }
    
    this.preparePreview()
  },

  formatDateTime(dateStr) {
    if (!dateStr) return ''
    try {
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hour = date.getHours().toString().padStart(2, '0')
      const minute = date.getMinutes().toString().padStart(2, '0')
      const second = date.getSeconds().toString().padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`
    } catch (e) {
      return dateStr
    }
  },

  normalizeStatus(s) {
    const v = String(s || '').trim()
    if (!v) return ''
    const map = {
      'assigned': '已指派执行人',
      'accepted': '已接受',
      'in_progress': '执行中',
      'completed': '已完成',
      'cancelled': '已取消',
      'rejected': '已拒绝',
      'created': '待确认'
    }
    return map[v] || v
  },

  getTaskPhase(status) {
    if (!status) return 'pending'
    const s = String(status).trim()
    // 已完成或已取消的任务
    if (s.includes('已完成') || s.includes('completed')) return 'completed'
    if (s.includes('已取消') || s.includes('cancelled')) return 'completed'
    if (s.includes('已拒绝') || s.includes('rejected')) return 'completed'
    // 执行中的任务
    if (s.includes('执行中') || s.includes('in_progress')) return 'in_progress'
    // 已接受的任务
    if (s.includes('已接受') || s.includes('accepted')) return 'accepted'
    // 待接受的任务（已指派但未接受）
    if (s.includes('已指派') || s.includes('assigned') || s.includes('待确认') || s.includes('created')) return 'pending'
    return 'pending'
  },

  closeAcceptModal() {
    // 点击遮罩不关闭，必须选择接受或拒绝
  },

  preventClose() {
    // 阻止事件冒泡
  },

  // 接受指派
  acceptAssignment() {
    const { assignmentId } = this.data
    if (!assignmentId) {
      wx.showToast({ title: '缺少分配ID', icon: 'none' })
      return
    }
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    wx.showLoading({ title: '处理中...', mask: true })
    wx.request({
      url: `${BASE_URL}/api/task-assignments/accept/${encodeURIComponent(assignmentId)}`,
      method: 'POST',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        wx.hideLoading()
        const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
        const body = (res && res.data) || {}
        if (!ok || (body && body.success === false)) {
          wx.showToast({ title: String(body.message || '操作失败'), icon: 'none' })
          return
        }
        this.setData({ 
          showAcceptModal: false, 
          taskPhase: 'accepted',
          task: Object.assign({}, this.data.task, { status: '已接受' })
        })
        wx.showToast({ title: '已接受指派', icon: 'success' })
      },
      fail: () => {
        wx.hideLoading()
        wx.showToast({ title: '操作失败', icon: 'none' })
      }
    })
  },

  // 拒绝指派
  rejectAssignment() {
    const { assignmentId } = this.data
    if (!assignmentId) {
      wx.showToast({ title: '缺少分配ID', icon: 'none' })
      return
    }
    wx.showModal({
      title: '确认拒绝',
      content: '确定要拒绝此任务指派吗？',
      success: (res) => {
        if (!res.confirm) return
        const BASE_URL = wx.getStorageSync('BASE_URL') || ''
        const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
        if (!BASE_URL) {
          wx.showToast({ title: '后端未配置', icon: 'none' })
          return
        }
        wx.showLoading({ title: '处理中...', mask: true })
        wx.request({
          url: `${BASE_URL}/api/task-assignments/reject/${encodeURIComponent(assignmentId)}`,
          method: 'POST',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            wx.hideLoading()
            const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
            if (ok) {
              wx.showToast({ title: '已拒绝指派', icon: 'success' })
              setTimeout(() => wx.navigateBack(), 1000)
            } else {
              wx.showToast({ title: '操作失败', icon: 'none' })
            }
          },
          fail: () => {
            wx.hideLoading()
            wx.showToast({ title: '操作失败', icon: 'none' })
          }
        })
      }
    })
  },

  // 确认真实险情
  confirmRealDisaster() {
    const { assignmentId } = this.data
    if (!assignmentId) {
      wx.showToast({ title: '缺少分配ID', icon: 'none' })
      return
    }
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    wx.showLoading({ title: '处理中...', mask: true })
    wx.request({
      url: `${BASE_URL}/api/task-assignments/confirm-real/${encodeURIComponent(assignmentId)}`,
      method: 'POST',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        wx.hideLoading()
        const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
        const body = (res && res.data) || {}
        if (!ok || (body && body.success === false)) {
          wx.showToast({ title: String(body.message || '操作失败'), icon: 'none' })
          return
        }
        this.setData({ 
          taskPhase: 'in_progress',
          task: Object.assign({}, this.data.task, { status: '执行中' })
        })
        wx.showToast({ title: '已确认真实险情', icon: 'success' })
      },
      fail: () => {
        wx.hideLoading()
        wx.showToast({ title: '操作失败', icon: 'none' })
      }
    })
  },

  // 确认虚假上报
  confirmFakeReport() {
    const { assignmentId } = this.data
    if (!assignmentId) {
      wx.showToast({ title: '缺少分配ID', icon: 'none' })
      return
    }
    wx.showModal({
      title: '确认虚假上报',
      content: '确定此为虚假上报吗？任务将被取消。',
      success: (res) => {
        if (!res.confirm) return
        const BASE_URL = wx.getStorageSync('BASE_URL') || ''
        const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
        if (!BASE_URL) {
          wx.showToast({ title: '后端未配置', icon: 'none' })
          return
        }
        wx.showLoading({ title: '处理中...', mask: true })
        wx.request({
          url: `${BASE_URL}/api/task-assignments/confirm-fake/${encodeURIComponent(assignmentId)}`,
          method: 'POST',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            wx.hideLoading()
            const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
            if (ok) {
              this.setData({ 
                taskPhase: 'completed',
                task: Object.assign({}, this.data.task, { status: '已取消' })
              })
              wx.showToast({ title: '已确认虚假上报', icon: 'success' })
            } else {
              wx.showToast({ title: '操作失败', icon: 'none' })
            }
          },
          fail: () => {
            wx.hideLoading()
            wx.showToast({ title: '操作失败', icon: 'none' })
          }
        })
      }
    })
  },

  // 完成任务
  completeTask() {
    const { assignmentId, eventId } = this.data
    if (!assignmentId) {
      wx.showToast({ title: '缺少分配ID', icon: 'none' })
      return
    }
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    wx.showLoading({ title: '提交中...', mask: true })
    wx.request({
      url: `${BASE_URL}/api/task-assignments/complete/${encodeURIComponent(assignmentId)}`,
      method: 'POST',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        wx.hideLoading()
        const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
        const body = (res && res.data) || {}
        if (!ok || (body && body.success === false)) {
          wx.showToast({ title: String(body.message || '更新失败'), icon: 'none' })
          return
        }
        this.setData({ 
          taskPhase: 'completed',
          task: Object.assign({}, this.data.task, { status: '已完成' })
        })
        wx.showToast({ title: '任务已完成', icon: 'success' })
      },
      fail: () => {
        wx.hideLoading()
        wx.showToast({ title: '更新失败', icon: 'none' })
      }
    })
  },

  preparePreview() {
    const { dest } = this.data
    if (!dest.latitude || !dest.longitude) return
    const end = { latitude: dest.latitude, longitude: dest.longitude }
    try {
      const gl = wx.getStorageSync('GLOBAL_LOCATION') || {}
      const lat = Number(gl && gl.latitude)
      const lng = Number(gl && gl.longitude)
      const ok = Number.isFinite(lat) && Number.isFinite(lng) && Math.abs(lat) <= 90 && Math.abs(lng) <= 180
      if (ok) {
        const start = { latitude: lat, longitude: lng, name: '当前位置' }
        this.setData({ start })
        this.setData({
          mapCenter: start,
          markers: [
            { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: start.name || '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
            { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
          ]
        })
        this.drawRoute(start, end)
        this.updateViewport([start, end])
        return
      }
    } catch (e) {}
    // 使用默认起点
    const start = DEFAULT_START
    this.setData({ start })
    this.setData({
      mapCenter: start,
      markers: [
        { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: start.name || '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
        { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
      ]
    })
    this.drawRoute(start, end)
    this.updateViewport([start, end])
  },

  refreshLocation() {
    wx.showToast({ title: '正在定位…', icon: 'none', duration: 800 })
    this.preparePreview()
  },

  chooseStart() {
    const { isDevtools } = this.data
    if (isDevtools) {
      const next = !this.data.selectingStart
      this.setData({ selectingStart: next })
      wx.showToast({ title: next ? '选择模式：点击地图设置起点' : '已退出选择模式', icon: 'none' })
      return
    }
    wx.chooseLocation({
      success: (res) => {
        const start = { latitude: res.latitude, longitude: res.longitude, name: res.name || res.address || '自选起点' }
        const end = { latitude: this.data.dest.latitude, longitude: this.data.dest.longitude }
        this.setData({ start, mapCenter: start })
        this.setData({
          markers: [
            { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: start.name || '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
            { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
          ]
        })
        this.drawRoute(start, end)
        this.updateViewport([start, end])
      },
      fail: () => {
        this.setData({ selectingStart: true })
        wx.showModal({
          title: '无法打开地点选择',
          content: '由于开发者工具限制或权限问题。你可以直接点击上方地图设为起点。',
          showCancel: false
        })
      }
    })
  },

  onMapTap(e) {
    if (!this.data.selectingStart) return
    const { latitude, longitude } = e.detail || {}
    if (!latitude || !longitude) return
    const start = { latitude, longitude, name: '自选起点' }
    const end = { latitude: this.data.dest.latitude, longitude: this.data.dest.longitude }
    this.setData({ start, mapCenter: start, selectingStart: false })
    this.setData({
      markers: [
        { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: start.name || '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
        { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
      ]
    })
    this.drawRoute(start, end)
    this.updateViewport([start, end])
    wx.showToast({ title: '起点已设置', icon: 'none' })
  },

  drawRoute(from, to) {
    const fmt = (n) => Math.round(Number(n) * 1e6) / 1e6
    const origin = `${fmt(from.longitude)},${fmt(from.latitude)}`
    const destination = `${fmt(to.longitude)},${fmt(to.latitude)}`
    wx.request({
      url: 'https://restapi.amap.com/v3/direction/driving',
      data: { origin, destination, key: AMAP_KEY, extensions: 'all', strategy: 0 },
      success: (res) => {
        if (res.statusCode !== 200 || (res.data && res.data.status !== '1')) {
          this.drawStraightLine(from, to)
          return
        }
        try {
          const route = res.data && res.data.route
          const paths = route && route.paths
          const steps = paths && paths[0] && paths[0].steps || []
          const points = []
          steps.forEach(st => {
            const seg = st.polyline || ''
            seg.split(';').forEach(p => {
              const [lngStr, latStr] = p.split(',')
              const lat = Number(latStr), lng = Number(lngStr)
              if (!isNaN(lat) && !isNaN(lng)) points.push({ latitude: lat, longitude: lng })
            })
          })
          const finalPoints = points.length ? this.simplifyPoints(points, 350) : [from, to]
          this.setData({ polyline: [{ points: finalPoints, color: '#07c160', width: 6, arrowLine: true }] })
          this.updateViewport(finalPoints)
        } catch (e) {
          this.drawStraightLine(from, to)
        }
      },
      fail: () => this.drawStraightLine(from, to)
    })
  },

  drawStraightLine(from, to) {
    this.setData({ polyline: [{ points: [from, to], color: '#07c160', width: 4 }] })
    this.updateViewport([from, to])
  },

  updateViewport(points) {
    try {
      const ctx = wx.createMapContext('previewMap', this)
      ctx.includePoints({ points, padding: [40, 40, 40, 40] })
    } catch (e) {}
  },

  simplifyPoints(points, maxPoints) {
    if (!Array.isArray(points) || points.length <= maxPoints) return points
    const step = Math.ceil(points.length / maxPoints)
    const res = []
    for (let i = 0; i < points.length; i += step) { res.push(points[i]) }
    if (res[res.length - 1] !== points[points.length - 1]) res.push(points[points.length - 1])
    return res
  },

  startRoutePlan() {
    const { dest } = this.data
    if (!dest || !dest.latitude || !dest.longitude) {
      wx.showToast({ title: '缺少目的地坐标', icon: 'none' })
      return
    }
    this.preparePreview()
    wx.showToast({ title: '已重新规划路线', icon: 'success' })
  },

  openLocation() {
    const { dest, isDevtools } = this.data
    if (!dest || !dest.latitude || !dest.longitude) {
      wx.showToast({ title: '缺少目的地坐标', icon: 'none' })
      return
    }
    wx.openLocation({
      latitude: dest.latitude,
      longitude: dest.longitude,
      name: dest.name || '目的地',
      scale: 16,
      fail: () => {
        if (isDevtools) {
          wx.showToast({ title: '请用真机打开导航', icon: 'none' })
        } else {
          wx.showToast({ title: '打开失败', icon: 'none' })
        }
      }
    })
  }
})
