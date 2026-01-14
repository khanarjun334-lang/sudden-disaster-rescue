Page({
  data: {
    userInfo: null,
    username: '',
    nickname: '',
    email: '',
    maskedEmail: '',
    passwordSet: false
  },
  onShow() {
    const uid = wx.getStorageSync('uid') || ''
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (BASE_URL && uid) {
      const header = Object.assign({}, token ? { satoken: token, Authorization: `Bearer ${token}` } : {})
      wx.request({
        url: `${BASE_URL}/api/users/getById/${uid}`,
        method: 'GET',
        header,
        success: (res) => {
          const data = (res.data && res.data.data) || {}
          const email = data.email || ''
          const masked = email ? this.maskEmail(email) : ''
          const pwdSet = !!(data && data.passwordHash)
          const avatar = data.avatarUrl || ''
          const fullAvatar = avatar ? (avatar.startsWith('http') ? avatar : `${BASE_URL}${avatar}`) : ''
          const merged = Object.assign({}, data, fullAvatar ? { avatarUrl: fullAvatar } : {})
          try { wx.setStorageSync('userInfo', merged) } catch (e) {}
          this.setData({ 
            userInfo: merged, 
            username: merged.username || '', 
            nickname: merged.nickname || '', 
            email, 
            maskedEmail: masked, 
            passwordSet: pwdSet 
          })
        },
        fail: () => this._loadLocal()
      })
    } else {
      this._loadLocal()
    }
  },

  maskEmail(email) {
    if (!email) return ''
    const parts = email.split('@')
    if (parts.length !== 2) return email
    const name = parts[0]
    const domain = parts[1]
    if (name.length <= 2) return name + '***@' + domain
    return name.substring(0, 2) + '***@' + domain
  },

  _loadLocal() {
    const ui = wx.getStorageSync('userInfo') || {}
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const email = ui.email || ''
    const masked = email ? this.maskEmail(email) : ''
    const pwdSetLocal = !!(ui && (ui.passwordHash || ui.password))
    const avatar = ui.avatarUrl || ''
    const fullAvatar = avatar ? (avatar.startsWith('http') ? avatar : `${BASE_URL}${avatar}`) : ''
    const merged = Object.assign({}, ui, fullAvatar ? { avatarUrl: fullAvatar } : {})
    this.setData({ 
      userInfo: merged, 
      username: merged.username || '', 
      nickname: merged.nickname || '', 
      email, 
      maskedEmail: masked, 
      passwordSet: pwdSetLocal 
    })
  },

  getProfile() {
    if (!wx.getUserProfile) { wx.showToast({ title: '基础库较低', icon: 'none' }); return }
    wx.getUserProfile({ desc: '用于完善个人信息' }).then(res => {
      const ui = Object.assign({}, wx.getStorageSync('userInfo') || {}, res.userInfo)
      wx.setStorageSync('userInfo', ui)
      this.onShow()
      wx.showToast({ title: '授权成功', icon: 'success' })
    }).catch(() => wx.showToast({ title: '授权取消', icon: 'none' }))
  },

  goEditUsername() { wx.navigateTo({ url: '/pages/profile/info/edit-username' }) },
  goEditNickname() { wx.navigateTo({ url: '/pages/profile/info/edit-nickname' }) },
  goChangePassword() { wx.navigateTo({ url: '/pages/profile/info/change-password' }) },
  goBindEmail() { 
    // 如果已绑定邮箱，跳转到换绑页面；否则跳转到首次绑定页面
    const email = this.data.email
    if (email) {
      wx.navigateTo({ url: '/pages/profile/info/rebind-phone' }) // rebind-phone已改为换绑邮箱
    } else {
      wx.navigateTo({ url: '/pages/profile/info/rebind-phone' }) // 首次绑定也用同一页面
    }
  },
  goForgotPassword() { wx.navigateTo({ url: '/pages/profile/info/forgot-password' }) },

  changeAvatar() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const uid = wx.getStorageSync('uid') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL || !uid) { wx.showToast({ title: '未登录或后端未配置', icon: 'none' }); return }
    
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (sel) => {
        const filePath = sel.tempFiles && sel.tempFiles[0] && sel.tempFiles[0].tempFilePath
        if (!filePath) return
        
        wx.showLoading({ title: '上传中...', mask: true })
        wx.uploadFile({
          url: `${BASE_URL}/api/users/${uid}/avatar`,
          name: 'file',
          filePath,
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            wx.hideLoading()
            console.log('头像上传响应:', res.statusCode, res.data)
            let j = {}
            try { j = JSON.parse(res.data) } catch(e){ console.log('解析响应失败:', e) }
            let url = (j && j.data) || ''
            if (url && !/^https?:\/\//.test(url)) { url = `${BASE_URL}${url}` }
            if (url) {
              const ui = Object.assign({}, wx.getStorageSync('userInfo') || {}, { avatarUrl: url })
              try { wx.setStorageSync('userInfo', ui) } catch (e) {}
              this.setData({ userInfo: ui })
              wx.showToast({ title: '已更新头像', icon: 'success' })
            } else {
              console.log('更新失败，返回数据:', j)
              wx.showToast({ title: j.message || '更新失败', icon: 'none' })
            }
          },
          fail: () => {
            wx.hideLoading()
            wx.showToast({ title: '上传失败', icon: 'none' })
          }
        })
      }
    })
  }
})
