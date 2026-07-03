const { request } = require('../../utils/request');

Page({
  data: {
    orderList: [],
    page: 1,
    size: 10,
    loading: false,
    hasMore: true
  },

  onLoad() {
    this.fetchOrderList(true);
  },

  async fetchOrderList(reset = false) {
    if (this.data.loading) return;

    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true });

    try {
      const res = await request('/miniapp/order/list', {
        data: {
          page,
          size: this.data.size
        }
      });

      const result = res.data || {};
      const records = result.records || [];
      const total = result.total || 0;

      const processedRecords = records.map(order => {
        const statusMap = {
          0: { text: '待支付', class: 'status-pending' },
          1: { text: '充电中', class: 'status-charging' },
          2: { text: '已完成', class: 'status-completed' },
          3: { text: '已取消', class: 'status-cancelled' }
        };
        const statusInfo = statusMap[order.status] || { text: '未知', class: 'status-unknown' };
        return {
          ...order,
          statusText: statusInfo.text,
          statusClass: statusInfo.class
        };
      });

      this.setData({
        orderList: reset ? processedRecords : [...this.data.orderList, ...processedRecords],
        page: page + 1,
        hasMore: this.data.orderList.length + processedRecords.length < total,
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

  onOrderTap(e) {
    const order = e.currentTarget.dataset.order;
    const orderStr = JSON.stringify(order);
    wx.navigateTo({
      url: `/pages/order/detail?order=${encodeURIComponent(orderStr)}`
    });
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.fetchOrderList(false);
    }
  },

  onPullDownRefresh() {
    this.fetchOrderList(true).finally(() => {
      wx.stopPullDownRefresh();
    });
  }
});
