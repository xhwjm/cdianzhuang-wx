const { request } = require('../../utils/request');

Page({
  data: {
    chargerInfo: {},
    isCharging: false,
    chargingTime: 0,
    formattedTime: '00:00:00',
    electricity: 0,
    amount: 0,
    orderId: null,
    loading: false
  },

  timer: null,

  async onLoad(options) {
    const id = options.chargerId || options.pileId;
    if (!id) {
      wx.showToast({
        title: '缺少充电桩ID',
        icon: 'none'
      });
      return;
    }

    this.setData({ loading: true });
    try {
      const res = await request(`/miniapp/charger/${id}`);
      this.setData({
        chargerInfo: res.data || {},
        loading: false
      });
    } catch (err) {
      wx.showToast({
        title: err.message || '获取充电桩信息失败',
        icon: 'none'
      });
      this.setData({ loading: false });
    }
  },

  async startCharging() {
    const chargerId = this.data.chargerInfo.id;
    const gunId = this.data.chargerInfo.gunId || chargerId;

    if (!chargerId) {
      wx.showToast({
        title: '充电桩信息异常',
        icon: 'none'
      });
      return;
    }

    try {
      const res = await request('/miniapp/order/start', {
        method: 'POST',
        data: {
          chargerId,
          gunId
        }
      });

      this.setData({
        isCharging: true,
        orderId: res.data.orderId || res.data.id,
        chargingTime: 0,
        formattedTime: '00:00:00',
        electricity: 0,
        amount: 0
      });

      this.startTimer();
    } catch (err) {
      wx.showToast({
        title: err.message || '启动充电失败',
        icon: 'none'
      });
    }
  },

  startTimer() {
    if (this.timer) {
      clearInterval(this.timer);
    }

    this.timer = setInterval(() => {
      const chargingTime = this.data.chargingTime + 1;
      const formattedTime = this.formatTime(chargingTime);
      this.setData({
        chargingTime,
        formattedTime
      });
      this.updateChargingInfo();
    }, 1000);
  },

  async updateChargingInfo() {
    const orderId = this.data.orderId;
    if (!orderId) return;

    try {
      const res = await request(`/miniapp/order/charging-status?orderId=${orderId}`);
      const data = res.data || {};
      this.setData({
        electricity: data.electricity || 0,
        amount: data.amount || 0
      });
    } catch (err) {
      console.error('更新充电状态失败', err);
    }
  },

  stopCharging() {
    wx.showModal({
      title: '确认结束',
      content: '确定要结束充电吗？',
      success: async (res) => {
        if (res.confirm) {
          if (this.timer) {
            clearInterval(this.timer);
            this.timer = null;
          }

          const orderId = this.data.orderId;
          if (orderId) {
            try {
              await request('/miniapp/order/stop', {
                method: 'POST',
                data: { orderId }
              });

              wx.showToast({
                title: '充电已结束',
                icon: 'success'
              });

              setTimeout(() => {
                wx.redirectTo({
                  url: `/pages/order/detail?id=${orderId}`
                });
              }, 1500);
            } catch (err) {
              wx.showToast({
                title: err.message || '结束充电失败',
                icon: 'none'
              });
            }
          }
        }
      }
    });
  },

  formatTime(seconds) {
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    return [
      h.toString().padStart(2, '0'),
      m.toString().padStart(2, '0'),
      s.toString().padStart(2, '0')
    ].join(':');
  },

  onUnload() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }
});
