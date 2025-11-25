Page({
  data: {
    userInfo: null,
    username: '',
    nickname: '',
    phone: '',
    maskedPhone: '',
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
          const phone = data.phone || ''
          const masked = phone ? phone.replace(/(\\d{3})\\d{4}(\\d{4})/, '$1****$2') : ''
          const pwdSet = !!(data && data.passwordHash)
          const avatar = data.avatarUrl || ''
          const fullAvatar = avatar ? (avatar.startsWith('http') ? avatar : `${BASE_URL}${avatar}`) : ''
          const merged = Object.assign({}, data, fullAvatar ? { avatarUrl: fullAvatar } : {})
          try { wx.setStorageSync('userInfo', merged) } catch (e) {}
          this.setData({ userInfo: merged, username: merged.username || merged.nickName || '', nickname: merged.nickname || '', phone, maskedPhone: masked, passwordSet: pwdSet })
        },
        fail: () => this._loadLocal()
      })
    } else {
      this._loadLocal()
    }
  },
  _loadLocal() {
    const ui = wx.getStorageSync('userInfo') || {}
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const phone = ui.phone || ''
    const masked = phone ? phone.replace(/(\\d{3})\\d{4}(\\d{4})/, '$1****$2') : ''
    const pwdSetLocal = !!(ui && (ui.passwordHash || ui.password))
    const avatar = ui.avatarUrl || ''
    const fullAvatar = avatar ? (avatar.startsWith('http') ? avatar : `${BASE_URL}${avatar}`) : ''
    const merged = Object.assign({}, ui, fullAvatar ? { avatarUrl: fullAvatar } : {})
    this.setData({ userInfo: merged, username: merged.username || merged.nickName || '', nickname: merged.nickname || merged.nickName || '', phone, maskedPhone: masked, passwordSet: pwdSetLocal })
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
  goChangePassword() { wx.navigateTo({ url: '/pages/profile/info/change-password' }) },
  goRebindPhone() { wx.navigateTo({ url: '/pages/profile/info/rebind-phone' }) },
  goForgotPassword() { wx.navigateTo({ url: '/pages/profile/info/forgot-password' }) }
  ,
  changeAvatar() {
    const BASE_URL = wx.getStorageSync('BASE_URL') || ''
    const uid = wx.getStorageSync('uid') || ''
    const token = wx.getStorageSync('satoken') || wx.getStorageSync('token') || ''
    if (!BASE_URL || !uid) { wx.showToast({ title: '未登录或后端未配置', icon: 'none' }); return }
    wx.chooseImage({
      count: 1,
      success: (sel) => {
        const filePath = (sel.tempFilePaths && sel.tempFilePaths[0]) || (sel.tempFiles && sel.tempFiles[0] && sel.tempFiles[0].path) || ''
        if (!filePath) return
        wx.uploadFile({
          url: `${BASE_URL}/api/users/${uid}/avatar`,
          name: 'file',
          filePath,
          header: token ? { satoken: token, Authorization: `Bearer ${token}` } : {},
          success: (res) => {
            let j = {}
            try { j = JSON.parse(res.data) } catch(e){}
            let url = (j && j.data) || ''
            if (url && !/^https?:\/\//.test(url)) { url = `${BASE_URL}${url}` }
            if (url) {
              const ui = Object.assign({}, wx.getStorageSync('userInfo') || {}, { avatarUrl: url })
              try { wx.setStorageSync('userInfo', ui) } catch (e) {}
              this.setData({ userInfo: ui })
              wx.showToast({ title: '已更新头像', icon: 'success' })
            } else {
              wx.showToast({ title: '更新失败', icon: 'none' })
            }
          },
          fail: () => wx.showToast({ title: '上传失败', icon: 'none' })
        })
      }
    })
  }
})
