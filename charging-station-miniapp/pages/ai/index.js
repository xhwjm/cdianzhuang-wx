const { request } = require('../../utils/request')

Page({
  data: {
    messages: [],
    inputValue: '',
    hasInput: false,
    loading: false,
    sessionId: '',
    scrollToView: ''
  },

  onLoad() {
    const sessionId = 'session_' + Date.now()
    this.setData({ sessionId })
    this.addMessage({
      role: 'assistant',
      content: '您好！我是智能客服助手，请问有什么可以帮助您的吗？'
    })
  },

  onInput(e) {
    const value = e.detail.value
    this.setData({
      inputValue: value,
      hasInput: value.trim().length > 0
    })
  },

  async sendMessage() {
    const message = this.data.inputValue.trim()
    if (!message || this.data.loading) return
    this.addMessage({ role: 'user', content: message })
    this.setData({ inputValue: '', loading: true })
    try {
      const res = await request('/miniapp/ai/chat', {
        method: 'POST',
        data: { message, sessionId: this.data.sessionId }
      })
      this.addMessage({
        role: 'assistant',
        content: res.data.reply || res.data.content || '抱歉，我没有理解您的问题。'
      })
    } catch (e) {
      this.addMessage({
        role: 'assistant',
        content: '抱歉，暂时无法回复，请稍后再试。'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  addMessage(message) {
    const messageId = 'msg_' + Date.now() + '_' + Math.random().toString(36).slice(2, 5)
    const messages = this.data.messages
    messages.push({ id: messageId, role: message.role, content: message.content })
    this.setData({ messages, scrollToView: messageId })
  },

  onQuickQuestion(e) {
    const question = e.currentTarget.dataset.question
    this.setData({ inputValue: question })
    this.sendMessage()
  }
})
