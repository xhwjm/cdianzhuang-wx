const { request } = require('../../utils/request')

Page({
  data: {
    phone: '',
    code: '',
    counting: false,
    count: 60,
    timer: null
  },

  onInputPhone(e) {
    this.setData({ phone: e.detail.value })
  },

  onInputCode(e) {
    this.setData({ code: e.detail.value })
  },

  sendCode() {
    if (this.data.counting) return
    const phone = this.data.phone
    if (!phone || phone.length !== 11) {
      wx.showToast({ title: '请输入11位手机号', icon: 'none' })
      return
    }
    this.setData({ counting: true, count: 60 })
    wx.showToast({ title: '验证码已发送', icon: 'success' })
    const timer = setInterval(() => {
      const count = this.data.count - 1
      if (count <= 0) {
        clearInterval(timer)
        this.setData({ counting: false, count: 60, timer: null })
      } else {
        this.setData({ count })
      }
    }, 1000)
    this.setData({ timer })
  },

  async handleLogin() {
    const { phone, code } = this.data
    if (!phone || !code) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }
    wx.showLoading({ title: '登录中...' })
    try {
      console.log('[登录] 开始请求, phone:', phone)
      const res = await request('/miniapp/user/login', {
        method: 'POST',
        data: { phone, code }
      })
      console.log('[登录] 响应成功:', res)
      wx.hideLoading()
      if (res.data && res.data.token) {
        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data.userInfo)
        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' })
        }, 1000)
      } else {
        wx.showToast({ title: '登录响应异常', icon: 'none' })
      }
    } catch (e) {
      wx.hideLoading()
      console.error('[登录] 失败:', e)
      const msg = e && e.message ? e.message : '登录失败'
      wx.showToast({ title: msg, icon: 'none', duration: 3000 })
    }
  },

  onUnload() {
    if (this.data.timer) {
      clearInterval(this.data.timer)
    }
  }
})
