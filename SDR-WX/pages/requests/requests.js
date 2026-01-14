// pages/requests/requests.js

Page({
  data: { list: [] },
  onShow() {
    this.loadMyReports()
  },
  loadMyReports() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    const uid = Number(wx.getStorageSync('uid') || 0)
    
    if (!BASE_URL) {
      wx.showToast({ title: '后端未配置', icon: 'none' })
      return
    }
    
    if (!uid || uid <= 0) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    
    wx.request({
      url: `${BASE_URL}/api/reports/getAll`,
      method: 'GET',
      header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const result = res.data || {}
        let arr = Array.isArray(result.data) ? result.data : []
        
        // 只显示当前用户上报的险情
        arr = arr.filter(r => r && r.reporter && Number(r.reporter.id) === uid)
        
        const list = arr.map(r => {
          const status = r.status || '待审核待验证'
          
          // 状态映射和颜色
          const statusMap = {
            '待审核待验证': { text: '待审核', color: '#FF8F1F', progress: '您的上报已提交，等待管理员审核' },
            '已验证为有效': { text: '处理中', color: '#07c160', progress: '上报已验证，救援队伍正在处理中' },
            '已处置完成': { text: '已完成', color: '#999', progress: '险情已处置完成，感谢您的上报' },
            '已驳回无效上报': { text: '已驳回', color: '#999', progress: '经核实，该上报不符合实际情况' }
          }
          
          const statusInfo = statusMap[status] || { 
            text: status, 
            color: '#999', 
            progress: '处理中' 
          }
          
          const location = {
            latitude: Number(r.latitude) || 0,
            longitude: Number(r.longitude) || 0,
            address: r.address || '位置信息'
          }
          
          return {
            id: r.id,
            title: r.title || '现场险情',
            description: r.description || '',
            level: r.level || 2,
            location,
            status,
            statusText: statusInfo.text,
            statusColor: statusInfo.color,
            progressText: statusInfo.progress,
            mediaUrls: r.mediaUrls || '[]',
            createdAt: this.formatDateTime(r.createdAt),
            updatedAt: this.formatDateTime(r.updatedAt)
          }
        })
        
        // 按创建时间倒序排列
        list.sort((a, b) => {
          const timeA = new Date(a.createdAt || 0).getTime()
          const timeB = new Date(b.createdAt || 0).getTime()
          return timeB - timeA
        })
        
        console.log('加载上报数量:', list.length)
        this.setData({ list })
      },
      fail: (err) => {
        console.error('获取上报失败:', err)
        wx.showToast({ title: '获取上报失败', icon: 'none' })
      }
    })
  },
  formatDateTime(dateStr) {
    if (!dateStr) return ''
    try {
      const date = new Date(dateStr)
      const month = date.getMonth() + 1
      const day = date.getDate()
      const hour = date.getHours()
      const minute = date.getMinutes()
      return `${month}月${day}日 ${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`
    } catch (e) {
      return dateStr
    }
  },
  viewReportDetail(e) {
    // 暂不处理点击事件，只显示信息
  }
})
