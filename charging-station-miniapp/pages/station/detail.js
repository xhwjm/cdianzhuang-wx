const { request } = require('../../utils/request');

Page({
  data: {
    station: {},
    pileList: [],
    loading: true
  },

  async onLoad(options) {
    if (!options.id) {
      wx.showToast({
        title: '缺少站点ID',
        icon: 'none'
      });
      this.setData({ loading: false });
      return;
    }

    try {
      const res = await request(`/miniapp/station/${options.id}`);
      this.setData({
        station: res.data.station || {},
        pileList: res.data.pileList || [],
        loading: false
      });
    } catch (err) {
      wx.showToast({
        title: err.message || '加载失败',
        icon: 'none'
      });
      this.setData({ loading: false });
    }
  },

  onPileTap(e) {
    const id = e.currentTarget.dataset.id;
    const stationId = this.data.station.id;
    wx.navigateTo({
      url: `/pages/charging/index?pileId=${id}&stationId=${stationId}`
    });
  }
});
