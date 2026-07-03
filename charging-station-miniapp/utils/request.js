// 后端接口地址配置
// 微信开发者工具模拟器推荐使用 localhost 或 127.0.0.1
// 如果使用真机调试/预览，请改为电脑的局域网IP，例如 http://192.168.1.x:8080/api
const BASE_URL = 'http://localhost:8080/api'

const request = (url, options = {}) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token') || ''
    const fullUrl = BASE_URL + url
    console.log('[请求]', options.method || 'GET', fullUrl, options.data || {})

    wx.request({
      url: fullUrl,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? 'Bearer ' + token : ''
      },
      timeout: 10000,
      success: (res) => {
        console.log('[响应]', fullUrl, '状态码:', res.statusCode, '数据:', res.data)
        if (res.statusCode === 401) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          wx.redirectTo({ url: '/pages/login/index' })
          reject(new Error('登录已过期'))
          return
        }
        if (res.data && res.data.code === 200) {
          resolve(res.data)
        } else {
          const msg = res.data && res.data.msg ? res.data.msg : '请求失败(' + res.statusCode + ')'
          wx.showToast({ title: msg, icon: 'none' })
          reject(new Error(msg))
        }
      },
      fail: (err) => {
        console.error('[请求失败]', fullUrl, err)
        const errMsg = err && err.errMsg ? err.errMsg : '网络请求失败'
        let userMsg = '网络错误'
        if (errMsg.indexOf('timeout') !== -1) {
          userMsg = '请求超时，请检查后端是否启动'
        } else if (errMsg.indexOf('connect') !== -1 || errMsg.indexOf('refuse') !== -1) {
          userMsg = '无法连接服务器，请检查网络或后端地址'
        } else if (errMsg.indexOf('domain') !== -1) {
          userMsg = '域名错误，请开启"不校验合法域名"'
        }
        wx.showToast({ title: userMsg, icon: 'none', duration: 3000 })
        reject(new Error(userMsg))
      }
    })
  })
}

module.exports = { request }
