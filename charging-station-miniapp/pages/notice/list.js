const { request } = require('../../utils/request')

Page({
  data: {
    notices: [],
    page: 1,
    size: 10,
    loading: false,
    hasMore: true
  },

  onLoad() {
    this.fetchNotices(true)
  },

  onPullDownRefresh() {
    this.fetchNotices(true).finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.fetchNotices(false)
    }
  },

  fetchNotices(reset = false) {
    if (this.data.loading) return Promise.resolve()
    const page = reset ? 1 : this.data.page
    this.setData({ loading: true })
    return request('/miniapp/notice/list', {
      data: { page, size: this.data.size }
    })
      .then(res => {
        const records = res.data.records || []
        const total = res.data.total || 0
        const notices = reset ? records : this.data.notices.concat(records)
        this.setData({
          notices,
          page: page + 1,
          hasMore: notices.length < total,
          loading: false
        })
      })
      .catch(() => {
        this.setData({ loading: false })
      })
  },

  onNoticeTap(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  }
})
