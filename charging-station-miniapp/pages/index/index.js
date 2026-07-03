const { request } = require('../../utils/request')

Page({
  data: {
    stations: [],
    loading: false,
    latitude: 23.1291,
    longitude: 113.2644,
    currentCity: '定位中...'
  },

  onLoad() {
    this.getLocation()
  },

  getLocation() {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        this.setData({
          latitude: res.latitude,
          longitude: res.longitude
        })
        this.loadStations()
        this.getCityName(res.latitude, res.longitude)
      },
      fail: () => {
        this.setData({ currentCity: '广州市' })
        this.loadStations()
      }
    })
  },

  async loadStations() {
    this.setData({ loading: true })
    try {
      console.log('[首页] 加载附近充电站, 坐标:', this.data.longitude, this.data.latitude)
      const res = await request('/miniapp/station/nearby', {
        data: {
          longitude: this.data.longitude,
          latitude: this.data.latitude,
          radius: 10
        }
      })
      console.log('[首页] 充电站数据:', res.data)
      this.setData({
        stations: res.data || [],
        loading: false
      })
    } catch (err) {
      console.error('[首页] 加载失败:', err)
      const msg = err && err.message ? err.message : '加载失败'
      wx.showToast({ title: msg, icon: 'none', duration: 3000 })
      this.setData({ loading: false })
    }
  },

  getCityName() {
    this.setData({ currentCity: '广州市' })
  },

  onPullDownRefresh() {
    this.loadStations().finally(() => {
      wx.stopPullDownRefresh()
    }).catch(() => {})
  },

  onStationTap(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/station/detail?id=${id}`
    })
  },

  onScanCharge() {
    wx.scanCode({
      success: (res) => {
        const result = res.result
        if (result && result.startsWith('charger:')) {
          const id = result.split(':')[1]
          request(`/miniapp/charger/${id}`).then(() => {
            wx.navigateTo({
              url: `/pages/charging/index?chargerId=${id}`
            })
          }).catch(() => {
            wx.showToast({ title: '充电桩不存在', icon: 'none' })
          })
        } else {
          wx.showToast({ title: '无效的充电桩二维码', icon: 'none' })
        }
      }
    })
  },

  onSearchTap() {
    wx.showToast({ title: '搜索功能开发中', icon: 'none' })
  }
})
