const { request } = require('../../../utils/request.js')

Page({
  data: {
    scanning: false,
    result: null
  },

  onScan() {
    if (this.data.scanning) return
    this.setData({ scanning: true })
    wx.scanCode({
      onlyFromCamera: true,
      success: (res) => {
        this.submitCode(res.result || '')
      },
      fail: () => {
        this.setData({ scanning: false })
      }
    })
  },

  async submitCode(code) {
    try {
      const res = await request({
        url: '/api/match/record-by-code',
        method: 'POST',
        data: { code }
      })
      if (res.code === 200) {
        this.setData({
          result: res.data,
          scanning: false
        })
        wx.showToast({ title: '参赛次数已记录', icon: 'success' })
      } else {
        this.setData({ scanning: false })
      }
    } catch (error) {
      this.setData({ scanning: false })
    }
  }
})
