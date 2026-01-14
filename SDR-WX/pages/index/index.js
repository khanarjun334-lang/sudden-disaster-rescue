// index.js

Page({
  data: {
    latitude: 21.448281,
    longitude: 109.175222,
    markers: [],
    sheetOpen: false,
    submitting: false,
    userId: '',
    form: { detail: '', photos: [] },
    hasLocation: false,
    selectingManual: false,
    candidateLat: null,
    candidateLng: null,
    announcements: []
  },
  onReady() { this.mapCtx = wx.createMapContext('mainMap', this) },
  onLoad() {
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
        this.setData({ latitude: res.latitude, longitude: res.longitude, markers: [marker], hasLocation: true })
        try { wx.setStorageSync('GLOBAL_LOCATION', { latitude: res.latitude, longitude: res.longitude }) } catch (e) {}
      },
      fail: () => {
        const marker = {
          id: 1,
          latitude: this.data.latitude,
          longitude: this.data.longitude,
          width: 24,
          height: 24,
          callout: { content: '桂电北海校区', color: '#fff', bgColor: '#999', padding: 4, display: 'ALWAYS' }
        }
        this.setData({ markers: [marker], hasLocation: false })
        try { wx.setStorageSync('GLOBAL_LOCATION', { latitude: this.data.latitude, longitude: this.data.longitude }) } catch (e) {}
      }
    })
    const uid = wx.getStorageSync('uid') || ''
    this.setData({ userId: uid })
  },
  onShow() {
    this.loadAnnouncements()
  },
  loadAnnouncements() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    if (!BASE_URL) {
      console.log('未配置BASE_URL，跳过加载公告')
      return
    }
    
    wx.request({
      url: `${BASE_URL}/api/message-records/getAll`,
      method: 'GET',
      success: (res) => {
        if (res.statusCode === 200 && res.data && res.data.data) {
          const records = res.data.data || []
          // 筛选出平台公告类型的消息，且受众为全体用户
          const announcements = records
            .filter(r => r.channel === '平台公告' && r.audienceType === '全体用户')
            .map(r => ({
              id: r.id,
              title: r.title,
              content: r.content,
              time: this.formatTime(r.createdAt || r.sentAt)
            }))
            .slice(0, 5) // 只显示最新5条
          
          console.log('加载公告数量:', announcements.length)
          this.setData({ announcements })
        }
      },
      fail: (err) => {
        console.error('加载公告失败:', err)
      }
    })
  },
  formatTime(timeStr) {
    if (!timeStr) return ''
    try {
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      
      const month = date.getMonth() + 1
      const day = date.getDate()
      return `${month}月${day}日`
    } catch (e) {
      return ''
    }
  },
  viewAnnouncement(e) {
    // 暂不处理点击事件，只显示公告信息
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
    const rawLat = Number(this.data.latitude)
    const rawLng = Number(this.data.longitude)
    const coordOk = Number.isFinite(rawLat) && Number.isFinite(rawLng) && Math.abs(rawLat) <= 90 && Math.abs(rawLng) <= 180
    if (!coordOk) {
      wx.showToast({ title: '坐标无效，请设置定位', icon: 'none' })
      return
    }
    const lat = Math.round(rawLat * 1e6) / 1e6
    const lng = Math.round(rawLng * 1e6) / 1e6
    this.setData({ submitting: true })
    const app = getApp()
    if (!app.ensureLogin()) { this.setData({ submitting: false }); return }

    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const tryUpload = (filePath) => {
      if (!BASE_URL || !token) return Promise.resolve(filePath)
      return new Promise((resolve) => {
        wx.uploadFile({
          url: `${BASE_URL}/api/files/upload`,
          filePath,
          name: 'file',
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            let json = {}
            try { json = JSON.parse(res.data) } catch (e) {}
            const url = (json && json.data) || (json && json.url) || filePath
            resolve(url)
          },
          fail: () => resolve(filePath)
        })
      })
    }

    Promise.all((photos || []).map(p => tryUpload(p))).then(imageUrls => {
      const uid = wx.getStorageSync('uid') || null
      
      // 智能生成标题
      const generateTitle = (description) => {
        if (!description || !description.trim()) return '现场险情上报'
        
        const desc = description.trim()
        const keywords = {
          '火': '火灾',
          '烧': '火灾',
          '着火': '火灾',
          '水': '洪水',
          '淹': '洪水',
          '涝': '洪水',
          '震': '地震',
          '塌': '建筑倒塌',
          '倒': '建筑倒塌',
          '车祸': '交通事故',
          '撞': '交通事故',
          '事故': '交通事故',
          '伤': '人员受伤',
          '困': '人员被困',
          '滑坡': '地质灾害',
          '泥石流': '地质灾害',
          '爆炸': '爆炸事故',
          '毒': '危化品泄漏',
          '漏': '危化品泄漏'
        }
        
        // 检测关键词
        for (const [key, type] of Object.entries(keywords)) {
          if (desc.includes(key)) {
            return `${type}险情`
          }
        }
        
        // 如果没有匹配关键词，使用描述前10个字
        const shortDesc = desc.length > 10 ? desc.substring(0, 10) + '...' : desc
        return `${shortDesc}`
      }
      
      const payload = {
        reporter: uid && !isNaN(Number(uid)) ? { id: Number(uid) } : null,
        title: generateTitle(detail),
        description: detail,
        level: 2,
        latitude: lat,
        longitude: lng,
        address: '',
        mediaUrls: JSON.stringify(imageUrls),
        status: '待审核待验证'
      }
      const canServer = !!BASE_URL && !!token && payload.reporter && payload.reporter.id > 0
      if (canServer) {
        wx.request({
          url: `${BASE_URL}/api/reports/create`,
          method: 'POST',
          data: payload,
          header: Object.assign({ 'content-type': 'application/json' }, token ? { satoken: token, Authorization: `Bearer ${token}` } : {}),
          success: (res) => {
            const code = Number((res && res.statusCode) || 200)
            const body = res && res.data || {}
            const app = getApp()
            if (code === 401 || Number(body && body.code) === 401) {
              this.setData({ submitting: false })
              app.handleAuthFailure()
              return
            }
            if (code >= 200 && code < 300) {
              wx.showToast({ title: '已提交', icon: 'success' })
              this._afterSubmit()
            } else {
              wx.showToast({ title: '提交失败', icon: 'none' })
              this.setData({ submitting: false })
            }
          },
          fail: () => { wx.showToast({ title: '提交失败', icon: 'none' }); this.setData({ submitting: false }) }
        })
      } else {
        wx.showToast({ title: '请先登录', icon: 'none' })
        this.setData({ submitting: false })
        const app = getApp(); app.handleAuthFailure()
      }
    })
  },
  setMarkerAt(lat, lng, label, color) {
    const marker = { id: 1, latitude: lat, longitude: lng, width: 24, height: 24, callout: { content: label, color: '#fff', bgColor: color || '#07c160', padding: 4, display: 'ALWAYS' } }
    this.setData({ latitude: lat, longitude: lng, markers: [marker], hasLocation: true })
    try { wx.setStorageSync('GLOBAL_LOCATION', { latitude: lat, longitude: lng }) } catch (e) {}
  },
  onMapTap(e) {
    const d = (e && e.detail) || {}
    const lat = d.latitude
    const lng = d.longitude
    const usePoint = (typeof lat === 'number' && typeof lng === 'number')
    const setCandidate = (clat, clng) => {
      this.setData({ candidateLat: clat, candidateLng: clng })
      const marker = { id: 1, latitude: clat, longitude: clng, width: 24, height: 24, callout: { content: '候选位置', color: '#fff', bgColor: '#FF8F1F', padding: 4, display: 'ALWAYS' } }
      this.setData({ markers: [marker] })
    }
    if (usePoint) {
      setCandidate(lat, lng)
      if (this.data.selectingManual) {
        this.setData({ selectingManual: false })
        this.setMarkerAt(lat, lng, '设定位置', '#07c160')
        wx.showToast({ title: '已设置定位', icon: 'success' })
      }
    } else if (this.mapCtx) {
      this.mapCtx.getCenterLocation({
        success: (res) => {
          setCandidate(res.latitude, res.longitude)
          if (this.data.selectingManual) {
            this.setData({ selectingManual: false })
            this.setMarkerAt(res.latitude, res.longitude, '设定位置', '#07c160')
            wx.showToast({ title: '已设置定位', icon: 'success' })
          } else {
            wx.showToast({ title: '已选为候选', icon: 'none' })
          }
        },
        fail: () => wx.showToast({ title: '无法获取位置', icon: 'none' })
      })
    }
  },
  onMapLongTap(e) { this.onMapTap(e) },
  refreshLocation() {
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
        this.setData({ latitude: res.latitude, longitude: res.longitude, markers: [marker], hasLocation: true })
        try { wx.setStorageSync('GLOBAL_LOCATION', { latitude: res.latitude, longitude: res.longitude }) } catch (e) {}
        wx.showToast({ title: '定位已更新', icon: 'success' })
      },
      fail: () => { wx.showToast({ title: '定位失败', icon: 'none' }) }
    })
  },
  manualSelectOrConfirm() {
    const candOk = typeof this.data.candidateLat === 'number' && typeof this.data.candidateLng === 'number'
    if (!this.data.selectingManual) {
      if (candOk) {
        this.setMarkerAt(this.data.candidateLat, this.data.candidateLng, '设定位置', '#07c160')
        wx.showToast({ title: '已设置定位', icon: 'success' })
      } else {
        this.setData({ selectingManual: true })
        wx.showToast({ title: '请点击地图选择位置', icon: 'none' })
      }
    } else {
      if (candOk) {
        this.setData({ selectingManual: false })
        this.setMarkerAt(this.data.candidateLat, this.data.candidateLng, '设定位置', '#07c160')
        wx.showToast({ title: '已设置定位', icon: 'success' })
      } else {
        wx.showToast({ title: '请点击地图选择位置', icon: 'none' })
      }
    }
  },
  _afterSubmit() {
    this.setData({ submitting: false, sheetOpen: false, 'form.detail': '', 'form.photos': [] })
  }
})
