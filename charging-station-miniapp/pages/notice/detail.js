const { request } = require('../../utils/request')

Page({
  data: {
    notice: {}
  },

  onLoad(options) {
    if (options.id) {
      request(`/miniapp/notice/${options.id}`)
        .then(res => {
          this.setData({ notice: res.data || {} })
        })
        .catch(() => {
          wx.showToast({ title: '获取公告失败', icon: 'none' })
        })
    } else {
      wx.showToast({ title: '缺少公告信息', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
    }
  }
})
