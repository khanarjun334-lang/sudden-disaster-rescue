// utils/mock.js - 模拟数据与简单存储封装

const now = () => new Date().toISOString().replace('Z', '+08:00')

function seedMockData() {
  try {
    const seeded = wx.getStorageSync('mock_seeded')
    if (seeded) return

    const events = [
      {
        id: 'evt_001',
        type: '洪涝',
        severity: '高',
        location: { latitude: 31.2304, longitude: 121.4737, address: '上海市黄浦区南京东路' },
        reporter: { userId: 'u_123', name: '张三', phone: '13600000000' },
        photos: [],
        status: '待调度',
        createdAt: now(),
        assignedTeam: null
      },
      {
        id: 'evt_002',
        type: '火灾',
        severity: '中',
        location: { latitude: 31.215, longitude: 121.45, address: '徐汇区漕溪北路' },
        reporter: { userId: 'u_456', name: '李四', phone: '13900000000' },
        photos: [],
        status: '已受理',
        createdAt: now(),
        assignedTeam: 'team_01'
      }
    ]

    const requests = [
      {
        id: 'req_001',
        category: '医疗',
        urgency: 3,
        location: { latitude: 31.215, longitude: 121.45, address: '徐汇区漕溪北路' },
        detail: '老人摔伤需要急救',
        contact: { name: '王五', phone: '13800000000' },
        status: '已受理',
        progress: [
          { ts: now(), label: '已受理', desc: '平台派单成功' },
          { ts: now(), label: '队伍在路上', desc: '预计15分钟到达' }
        ],
        updatedAt: now(),
        createdAt: now()
      }
    ]

    const messages = [
      {
        id: 'msg_001',
        type: '状态更新',
        title: '救援队已出发',
        body: '预计15分钟到达',
        relatedId: 'req_001',
        unread: true,
        createdAt: now()
      }
    ]

    wx.setStorageSync('mock_events', events)
    wx.setStorageSync('mock_requests', requests)
    wx.setStorageSync('mock_messages', messages)
    wx.setStorageSync('mock_seeded', true)
  } catch (e) {
    console.warn('seedMockData failed', e)
  }
}

function getEvents() {
  return wx.getStorageSync('mock_events') || []
}

function getRequests() {
  return wx.getStorageSync('mock_requests') || []
}

function getMessages() {
  return wx.getStorageSync('mock_messages') || []
}

function addRequest(payload) {
  const list = getRequests()
  const id = 'req_' + Date.now()
  const createdAt = now()
  const newReq = {
    id,
    category: payload.category || '未分类',
    urgency: payload.urgency || 2,
    location: payload.location || {},
    detail: payload.detail || '',
    contact: payload.contact || {},
    status: '已提交',
    progress: [ { ts: createdAt, label: '已提交', desc: '等待受理' } ],
    updatedAt: createdAt,
    createdAt
  }
  list.unshift(newReq)
  wx.setStorageSync('mock_requests', list)

  const msgs = getMessages()
  msgs.unshift({
    id: 'msg_' + Date.now(),
    type: '状态更新',
    title: '求助已提交',
    body: '平台已收到信息，稍后将受理',
    relatedId: newReq.id,
    unread: true,
    createdAt: createdAt
  })
  wx.setStorageSync('mock_messages', msgs)
  return newReq
}

function addFeedback(payload) {
  try {
    const list = wx.getStorageSync('mock_feedbacks') || []
    const item = {
      id: 'fb_' + Date.now(),
      userId: payload.userId || '',
      phone: payload.phone || '',
      content: payload.content || '',
      createdAt: now()
    }
    list.unshift(item)
    wx.setStorageSync('mock_feedbacks', list)

    const msgs = getMessages()
    msgs.unshift({
      id: 'msg_' + Date.now(),
      type: '系统通知',
      title: '反馈已收到',
      body: '感谢您的建议，我们会尽快处理',
      relatedId: item.id,
      unread: true,
      createdAt: now()
    })
    wx.setStorageSync('mock_messages', msgs)
    return item
  } catch (e) {
    console.warn('addFeedback failed', e)
    return null
  }
}

function getRescueTasks() {
  const reqs = getRequests()
  return (reqs || []).map(r => ({
    id: 'task_' + r.id,
    requestId: r.id,
    location: r.location || {},
    detail: r.detail || '',
    status: r.status || (Array.isArray(r.progress) && r.progress.length ? r.progress[r.progress.length - 1].label : '已提交'),
    createdAt: r.updatedAt || r.createdAt || now()
  }))
}

module.exports = {
  seedMockData,
  getEvents,
  getRequests,
  getMessages,
  addRequest,
  addFeedback,
  getRescueTasks
}