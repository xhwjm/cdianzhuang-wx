const { request } = require('../../utils/request')

Page({
  data: {
    userInfo: null,
    balance: 0
  },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo')
    this.setData({ userInfo: userInfo || null })
    this.loadBalance()
  },

  loadBalance() {
    request('/miniapp/user/balance')
      .then(res => {
        this.setData({ balance: res.data || 0 })
      })
      .catch(() => {
        this.setData({ balance: 0 })
      })
  },

  onMenuTap(e) {
    const { url, type } = e.currentTarget.dataset
    if (type === 'tab') {
      wx.switchTab({ url })
    } else {
      wx.navigateTo({ url })
    }
  },

  onLoginTap() {
    wx.navigateTo({ url: '/pages/login/index' })
  },

  onLogoutTap() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          wx.reLaunch({ url: '/pages/profile/index' })
        }
      }
    })
  }
})
