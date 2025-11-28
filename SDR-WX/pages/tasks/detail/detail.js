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
    selectingStart: false
  },
  onLoad(options) {
    const id = options && options.id ? decodeURIComponent(options.id) : ''
    const assignmentId = options && options.assignmentId ? decodeURIComponent(options.assignmentId) : ''
    const eventId = options && options.eventId ? decodeURIComponent(options.eventId) : ''
    const dest = {
      latitude: Number(options.latitude || 0),
      longitude: Number(options.longitude || 0),
      name: options.address || '目的地'
    }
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
    const task = { id, status: norm(options.status || ''), detail: (options.detail ? decodeURIComponent(options.detail) : ''), createdAt: options.createdAt || '' }
    const platform = (wx.getDeviceInfo && wx.getDeviceInfo().platform) || (wx.getSystemInfoSync().platform) || ''
    const isDevtools = platform === 'devtools'
    this.setData({ task, dest, isDevtools, assignmentId, eventId })
    this.preparePreview()
  },
  preparePreview() {
    const { dest } = this.data
    if (!dest.latitude || !dest.longitude) return
    const amapKey = AMAP_KEY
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
    wx.request({
      url: 'https://restapi.amap.com/v3/geocode/geo',
      data: { address: DEFAULT_START_NAME, key: amapKey },
      success: (r) => {
        try {
          const gs = r.data && r.data.geocodes
          const loc = gs && gs[0] && gs[0].location
          const start = (() => {
            if (loc) {
              const [lngStr, latStr] = String(loc).split(',')
              const lat = Number(latStr), lng = Number(lngStr)
              if (!isNaN(lat) && !isNaN(lng)) return { latitude: lat, longitude: lng, name: DEFAULT_START_NAME }
            }
            return DEFAULT_START
          })()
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
        } catch (e) {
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
        }
      },
      fail: () => {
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
      }
    })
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
    return this.drawRouteByAMap(from, to, AMAP_KEY)
  },
  // 高德路线规划：
  // - 接口：GET https://restapi.amap.com/v3/direction/driving
  // - 参数：origin="lng,lat" destination="lng,lat" key="你的Key"
  // - 返回：paths[0].steps[].polyline 为 "lng,lat;lng,lat;..." 字符串，按分号与逗号拆分即可
  drawRouteByAMap(from, to, key) {
    const fmt = (n) => Math.round(Number(n) * 1e6) / 1e6
    const origin = `${fmt(from.longitude)},${fmt(from.latitude)}`
    const destination = `${fmt(to.longitude)},${fmt(to.latitude)}`
    wx.request({
      url: 'https://restapi.amap.com/v3/direction/driving',
      data: {
        origin,
        destination,
        key,
        extensions: 'all',
        strategy: 0
      },
      success: (res) => {
        console.log('Amap Route Response:', res)
        // 高德API返回status: "1" 表示成功，"0" 表示失败
         if (res.statusCode !== 200 || (res.data && res.data.status !== '1')) {
             console.error('Amap API Failed:', res.data)
             const infoCode = res.data && res.data.infocode
             let msg = (res.data && res.data.info) || '请求异常'
             if (infoCode === '10009') {
               msg = 'Key类型错误，请使用[Web服务]类型的Key'
             } else if (infoCode === '10001') {
               msg = 'Key无效或过期'
             } else if (infoCode === '10003') {
               msg = '访问已超出日配额'
             }
             wx.showToast({ title: msg, icon: 'none', duration: 3000 })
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
          console.error('Parse Route Error:', e)
          wx.showToast({ title: '解析路线失败', icon: 'none' })
          this.drawStraightLine(from, to)
        }
      },
      fail: (err) => { 
          console.error('Request Failed:', err)
          wx.showToast({ title: '网络请求失败', icon: 'none' }); 
          this.drawStraightLine(from, to) 
      }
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
    if (!dest || !dest.latitude || !dest.longitude) { wx.showToast({ title: '缺少目的地坐标', icon: 'none' }); return }
    try {
      const gl = wx.getStorageSync('GLOBAL_LOCATION') || {}
      const lat = Number(gl && gl.latitude)
      const lng = Number(gl && gl.longitude)
      const ok = Number.isFinite(lat) && Number.isFinite(lng) && Math.abs(lat) <= 90 && Math.abs(lng) <= 180
      if (ok) {
        const start = { latitude: lat, longitude: lng, name: '当前位置' }
        const end = { latitude: dest.latitude, longitude: dest.longitude }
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
        wx.showToast({ title: '已按当前位置重新规划路线', icon: 'success' })
        return
      }
    } catch (e) {}
    this.preparePreview()
    wx.showToast({ title: '已使用默认起点重新规划', icon: 'none' })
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
  },
  completeTask() {
    const assignmentId = this.data.assignmentId
    const eventId = this.data.eventId
    if (!assignmentId) { wx.showToast({ title: '缺少分配ID', icon: 'none' }); return }
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL) { wx.showToast({ title: '后端未配置', icon: 'none' }); return }
    wx.showLoading({ title: '提交中...', mask: true })
    wx.request({
      url: `${BASE_URL}/api/task-assignments/complete/${encodeURIComponent(assignmentId)}`,
      method: 'POST',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const ok = res && Number(res.statusCode) >= 200 && Number(res.statusCode) < 300
        const body = (res && res.data) || {}
        if (!ok || (body && body.success === false)) { wx.hideLoading(); wx.showToast({ title: String(body.message || '更新失败'), icon: 'none' }); return }
        const s = '已完成'
        this.setData({ task: Object.assign({}, this.data.task, { status: s }) })
        if (eventId) {
          wx.request({
            url: `${BASE_URL}/api/events/status/${encodeURIComponent(eventId)}?status=${encodeURIComponent('已完成')}`,
            method: 'POST',
            header: Object.assign({ 'content-type': 'application/x-www-form-urlencoded' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {}),
            dataType: 'json',
            success: () => { wx.hideLoading(); wx.showToast({ title: '已完成', icon: 'success' }) },
            fail: () => { wx.hideLoading(); wx.showToast({ title: '已完成', icon: 'success' }) }
          })
        } else { wx.hideLoading(); wx.showToast({ title: '已完成', icon: 'success' }) }
      },
      fail: () => { wx.hideLoading(); wx.showToast({ title: '更新失败', icon: 'none' }) }
    })
  }
})
