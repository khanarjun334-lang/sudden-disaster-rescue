Component({
  data: {
    selected: 0,
    tabs: [
      { pagePath: '/pages/index/index', text: '首页', icon: '🏠' },
      { pagePath: '/pages/requests/requests', text: '上报反馈', icon: '📝' },
      { pagePath: '/pages/tasks/tasks', text: '救援任务', icon: '🧭' },
      { pagePath: '/pages/profile/profile', text: '我的', icon: '👤' }
    ]
  },
  methods: {
    onTap(e) {
      const idx = Number(e.currentTarget.dataset.index || 0)
      const target = this.data.tabs[idx]
      if (target) { wx.switchTab({ url: target.pagePath }) }
    }
  }
})
