// 路线预览（接口调用）：
// - 代码按“腾讯→高德→百度”的优先级调用驾车路线规划 API，绘制贴路轨迹。
// - 要显示真实道路，必须填入有效 Key/AK，并允许接口域名。
//
// 直接在代码里填写
// 1) 在下方常量中直接填入你的 Key/AK：
//    const TENCENT_MAP_KEY = '在此填腾讯Key';
//    const AMAP_KEY = '在此填高德Key';
//    const BAIDU_AK = '在此填百度AK';
//    留空则不会使用该厂商。
// 2) 开发者工具本地调试：在“详情→本地设置”勾选“不校验合法域名”。
// 3) 真机：到小程序后台→开发→开发设置→服务器域名，添加：
//    https://apis.map.qq.com, https://restapi.amap.com, https://api.map.baidu.com。
// 4) 坐标系：腾讯/高德为 GCJ-02；百度为 BD-09，代码里已转成 GCJ-02。
//
// 支持通过 Console 存储 Key（可选）：
//   wx.setStorageSync('TENCENT_MAP_KEY', '你的Key')
//   wx.setStorageSync('AMAP_KEY', '你的Key')
//   wx.setStorageSync('BAIDU_AK', '你的AK')
//
// 接口参考（参数格式见下方各函数注释）：
// - 腾讯：GET https://apis.map.qq.com/ws/direction/v1/driving/
// - 高德：GET https://restapi.amap.com/v3/direction/driving
// - 百度：GET https://api.map.baidu.com/directionlite/v1/driving

// 在此直接填写地图服务参数（留空表示暂不使用该服务）
const TENCENT_MAP_KEY = ''
const AMAP_KEY = ''
const BAIDU_AK = ''

Page({
  data: {
    task: {},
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
        'created': '已创建待处置'
      }
      return map[v] || v
    }
    const task = { id, status: norm(options.status || ''), detail: (options.detail ? decodeURIComponent(options.detail) : ''), createdAt: options.createdAt || '' }
    const platform = (wx.getDeviceInfo && wx.getDeviceInfo().platform) || (wx.getSystemInfoSync().platform) || ''
    const isDevtools = platform === 'devtools'
    this.setData({ task, dest, isDevtools })
    this.preparePreview()
  },
  preparePreview() {
    const { dest } = this.data
    if (!dest.latitude || !dest.longitude) return
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        const start = { latitude: res.latitude, longitude: res.longitude, name: '我的位置' }
        this.setData({ start })
        const end = { latitude: dest.latitude, longitude: dest.longitude }
        this.setData({
          mapCenter: start,
          markers: [
            { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: '我的位置', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
            { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
          ]
        })
        this.drawRoute(start, end)
        this.updateViewport([start, end])
      },
      fail: () => {
        const end = { latitude: dest.latitude, longitude: dest.longitude }
        this.setData({ mapCenter: end, markers: [{ id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }], start: { latitude: 0, longitude: 0, name: '' } })
        this.updateViewport([end])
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
            { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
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
        { id: 1, latitude: start.latitude, longitude: start.longitude, width: 24, height: 24, callout: { content: '起点', color: '#fff', bgColor: '#07c160', padding: 4, display: 'ALWAYS' } },
        { id: 2, latitude: end.latitude, longitude: end.longitude, width: 24, height: 24, callout: { content: this.data.dest.name || '目的地', color: '#fff', bgColor: '#E54D42', padding: 4, display: 'ALWAYS' } }
      ]
    })
    this.drawRoute(start, end)
    this.updateViewport([start, end])
    wx.showToast({ title: '起点已设置', icon: 'none' })
  },
  drawRoute(from, to) {
    const tencentKey = TENCENT_MAP_KEY || wx.getStorageSync('TENCENT_MAP_KEY') || ''
    const amapKey = AMAP_KEY || wx.getStorageSync('AMAP_KEY') || ''
    const baiduAk = BAIDU_AK || wx.getStorageSync('BAIDU_AK') || ''
    if (tencentKey) return this.drawRouteByTencent(from, to, tencentKey)
    if (amapKey) return this.drawRouteByAMap(from, to, amapKey)
    if (baiduAk) return this.drawRouteByBaidu(from, to, baiduAk)
    this.drawStraightLine(from, to)
  },
  // 腾讯位置服务路线规划：
  // - 接口：GET https://apis.map.qq.com/ws/direction/v1/driving/
  // - 参数：from="lat,lng" to="lat,lng" key="你的Key"
  // - 返回：routes[0].polyline 为压缩坐标数组，需要用官方算法解码（见 decodeTencentPolyline）
  drawRouteByTencent(from, to, key) {
    wx.request({
      url: 'https://apis.map.qq.com/ws/direction/v1/driving/',
      data: { from: `${from.latitude},${from.longitude}`, to: `${to.latitude},${to.longitude}`, key },
      success: (res) => {
        try {
          const routes = res.data && res.data.result && res.data.result.routes
          const poly = routes && routes[0] && routes[0].polyline
          const points = Array.isArray(poly) && poly.length ? this.decodeTencentPolyline(poly) : [from, to]
          this.setData({ polyline: [{ points, color: '#07c160', width: 6, arrowLine: true }] })
          this.updateViewport(points)
        } catch (e) {
          this.drawStraightLine(from, to)
          wx.showToast({ title: '路线服务异常，已显示直线', icon: 'none' })
        }
      },
      fail: () => { this.drawStraightLine(from, to); wx.showToast({ title: '网络失败，已显示直线', icon: 'none' }) }
    })
  },
  // 腾讯 polyline 解码：输入为压缩数组，输出为 GCJ-02 坐标点数组
  decodeTencentPolyline(coors) {
    const kr = 1000000
    for (let i = 2; i < coors.length; i++) { coors[i] = coors[i - 2] + coors[i] / kr }
    const points = []
    for (let i = 0; i < coors.length; i += 2) {
      points.push({ latitude: coors[i], longitude: coors[i + 1] })
    }
    return points
  },
  // 高德路线规划：
  // - 接口：GET https://restapi.amap.com/v3/direction/driving
  // - 参数：origin="lng,lat" destination="lng,lat" key="你的Key"
  // - 返回：paths[0].steps[].polyline 为 "lng,lat;lng,lat;..." 字符串，按分号与逗号拆分即可
  drawRouteByAMap(from, to, key) {
    wx.request({
      url: 'https://restapi.amap.com/v3/direction/driving',
      data: {
        origin: `${from.longitude},${from.latitude}`,
        destination: `${to.longitude},${to.latitude}`,
        key,
        extensions: 'base'
      },
      success: (res) => {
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
          const finalPoints = points.length ? points : [from, to]
          this.setData({ polyline: [{ points: finalPoints, color: '#07c160', width: 6, arrowLine: true }] })
          this.updateViewport(finalPoints)
        } catch (e) {
          this.drawStraightLine(from, to)
        }
      },
      fail: () => { this.drawStraightLine(from, to) }
    })
  },
  // 百度轻量路线规划：
  // - 接口：GET https://api.map.baidu.com/directionlite/v1/driving
  // - 参数：origin="lat,lng" destination="lat,lng" ak="你的AK"
  // - 返回：steps[].path 为 "lng,lat;..."，坐标系为 BD-09，需转换到 GCJ-02 再用于 <map>
  drawRouteByBaidu(from, to, ak) {
    wx.request({
      url: 'https://api.map.baidu.com/directionlite/v1/driving',
      data: {
        origin: `${from.latitude},${from.longitude}`,
        destination: `${to.latitude},${to.longitude}`,
        ak
      },
      success: (res) => {
        try {
          const result = res.data && res.data.result
          const routes = result && result.routes
          const route0 = routes && routes[0]
          let points = []
          if (route0 && Array.isArray(route0.steps)) {
            route0.steps.forEach(st => {
              const path = st.path || ''
              path.split(';').forEach(p => {
                const [lngStr, latStr] = p.split(',')
                const bd_lat = Number(latStr), bd_lng = Number(lngStr)
                if (!isNaN(bd_lat) && !isNaN(bd_lng)) {
                  const { latitude, longitude } = this.bd09ToGcj02(bd_lat, bd_lng)
                  points.push({ latitude, longitude })
                }
              })
            })
          }
          points = points.length ? points : [from, to]
          this.setData({ polyline: [{ points, color: '#07c160', width: 6, arrowLine: true }] })
          this.updateViewport(points)
        } catch (e) {
          this.drawStraightLine(from, to)
        }
      },
      fail: () => { this.drawStraightLine(from, to) }
    })
  },
  // BD-09 → GCJ-02 坐标转换：将百度坐标转换为国家测绘局坐标，适配 <map>
  bd09ToGcj02(bd_lat, bd_lng) {
    const x = bd_lng - 0.0065
    const y = bd_lat - 0.006
    const z = Math.sqrt(x * x + y * y) - 0.00002 * Math.sin(y * Math.PI)
    const theta = Math.atan2(y, x) - 0.000003 * Math.cos(x * Math.PI)
    const gg_lng = z * Math.cos(theta)
    const gg_lat = z * Math.sin(theta)
    return { latitude: gg_lat, longitude: gg_lng }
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
  startRoutePlan() {
    const key = wx.getStorageSync('TENCENT_MAP_KEY') || ''
    const { dest, isDevtools } = this.data
    if (!dest || !dest.latitude || !dest.longitude) {
      wx.showToast({ title: '缺少目的地坐标', icon: 'none' })
      return
    }
    if (isDevtools) {
      wx.showModal({
        title: '请在真机测试导航',
        content: '开发者工具不支持唤起地图App进行导航。可先用“打开目的地”查看位置，或用手机预览进行导航。',
        showCancel: false
      })
      return
    }
    if (key) {
      try {
        const plugin = requirePlugin('routePlan')
        const endPoint = JSON.stringify({
          name: dest.name || '目的地',
          latitude: dest.latitude,
          longitude: dest.longitude
        })
        const referer = 'SuddenDisasterRescue'
        wx.navigateTo({
          url: `plugin://routePlan/index?key=${key}&referer=${referer}&endPoint=${endPoint}&navigation=1`
        })
        return
      } catch (e) {
        // fallthrough to openLocation
      }
    }
    this.openLocation()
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
