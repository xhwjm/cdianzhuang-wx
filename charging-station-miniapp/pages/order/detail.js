const { request } = require('../../utils/request');

Page({
  data: {
    order: {},
    loading: false
  },

  async onLoad(options) {
    if (options.order) {
      try {
        const order = JSON.parse(decodeURIComponent(options.order));
        const info = this.getStatusInfo(order.status);
        order.statusText = info.text;
        order.statusClass = info.class;
        this.setData({ order });
      } catch (e) {
        console.error('解析订单数据失败', e);
        if (options.id) {
          this.fetchOrderDetail(options.id);
        }
      }
    } else if (options.id) {
      this.fetchOrderDetail(options.id);
    } else {
      wx.showToast({
        title: '缺少订单信息',
        icon: 'none'
      });
    }
  },

  async fetchOrderDetail(id) {
    this.setData({ loading: true });
    try {
      const res = await request(`/miniapp/order/${id}`);
      const order = res.data || {};
      const info = this.getStatusInfo(order.status);
      order.statusText = info.text;
      order.statusClass = info.class;
      this.setData({
        order: order,
        loading: false
      });
    } catch (err) {
      wx.showToast({
        title: err.message || '获取订单详情失败',
        icon: 'none'
      });
      this.setData({ loading: false });
    }
  },

  getStatusInfo(status) {
    const statusMap = {
      0: { text: '待支付', class: 'status-pending' },
      1: { text: '充电中', class: 'status-charging' },
      2: { text: '已完成', class: 'status-completed' },
      3: { text: '已取消', class: 'status-cancelled' }
    };
    return statusMap[status] || { text: '未知', class: 'status-unknown' };
  }
});
