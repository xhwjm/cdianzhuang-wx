const { request } = require('../../utils/request')

Page({
  data: {
    types: [
      { label: '充电桩故障', value: '1' },
      { label: '支付问题', value: '2' },
      { label: '其他', value: '3' }
    ],
    selectedType: '',
    selectedLabel: '',
    description: '',
    contact: ''
  },

  onTypeChange(e) {
    const index = parseInt(e.detail.value)
    const selected = this.data.types[index]
    this.setData({
      selectedType: selected.value,
      selectedLabel: selected.label
    })
  },

  onDescriptionInput(e) {
    this.setData({ description: e.detail.value })
  },

  onContactInput(e) {
    this.setData({ contact: e.detail.value })
  },

  onSubmit() {
    const { selectedType, description, contact } = this.data
    if (!selectedType) {
      wx.showToast({ title: '请选择反馈类型', icon: 'none' })
      return
    }
    if (!description.trim()) {
      wx.showToast({ title: '请描述您遇到的问题', icon: 'none' })
      return
    }
    if (description.trim().length < 10) {
      wx.showToast({ title: '问题描述至少10个字', icon: 'none' })
      return
    }
    if (!contact.trim()) {
      wx.showToast({ title: '请填写联系方式', icon: 'none' })
      return
    }
    request('/miniapp/feedback', {
      method: 'POST',
      data: {
        type: selectedType,
        description: description.trim(),
        contact: contact.trim()
      }
    })
      .then(() => {
        wx.showToast({ title: '提交成功', icon: 'success' })
        setTimeout(() => {
          wx.navigateBack()
        }, 1000)
      })
      .catch(() => {
        wx.showToast({ title: '提交失败', icon: 'none' })
      })
  }
})
