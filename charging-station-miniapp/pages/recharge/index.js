const { request } = require('../../utils/request')

Page({
  data: {
    balance: 0,
    selectedAmount: null,
    customAmount: '',
    rechargeAmount: 0
  },

  presetAmounts: [10, 30, 50, 100, 200],

  onLoad() {
    this.fetchBalance()
  },

  onShow() {
    this.fetchBalance()
  },

  fetchBalance() {
    request('/miniapp/user/balance')
      .then(res => {
        this.setData({ balance: res.data || 0 })
      })
      .catch(() => {
        this.setData({ balance: 0 })
      })
  },

  onPresetTap(e) {
    const amount = e.currentTarget.dataset.amount
    this.setData({
      selectedAmount: amount,
      customAmount: '',
      rechargeAmount: amount
    })
  },

  onCustomInput(e) {
    let value = e.detail.value
    value = value.replace(/[^\d]/g, '')
    const amount = parseInt(value) || 0
    this.setData({
      customAmount: value,
      selectedAmount: null,
      rechargeAmount: amount
    })
  },

  onRecharge() {
    const amount = this.data.rechargeAmount
    if (amount <= 0) {
      wx.showToast({ title: '请选择或输入充值金额', icon: 'none' })
      return
    }
    request('/miniapp/recharge', {
      method: 'POST',
      data: { amount, payType: 'WECHAT_PAY' }
    })
      .then(() => {
        wx.showToast({ title: '充值成功', icon: 'success' })
        setTimeout(() => {
          wx.navigateBack()
        }, 1000)
      })
      .catch(() => {
        wx.showToast({ title: '充值失败', icon: 'none' })
      })
  }
})
