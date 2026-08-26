const { getPointsSummary, getPointsRecords } = require('../../api/user.js')
const util = require('../../utils/util.js')

Page({
  data: {
    summary: {
      availablePoints: 0,
      totalPoints: 0,
      expiringSoonCount: 0,
      expiringSoonPoints: 0
    },
    records: [],
    page: 1,
    size: 20,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadSummary()
    this.loadRecords(true)
  },

  async loadSummary() {
    try {
      const res = await getPointsSummary()
      if (res.code === 200) {
        this.setData({ summary: res.data || this.data.summary })
      }
    } catch (error) {
      console.error('加载积分汇总失败:', error)
    }
  },

  async loadRecords(reset = false) {
    if (!reset && (this.data.loading || !this.data.hasMore)) {
      return
    }
    const page = reset ? 1 : this.data.page + 1
    this.setData({ loading: true })
    try {
      const res = await getPointsRecords({ page, size: this.data.size })
      if (res.code === 200) {
        const rows = (res.data.records || []).map((item) => ({
          ...item,
          timeText: this.formatTime(item.createTime),
          expireText: this.isPermanent(item.expireTime)
            ? '永久有效'
            : this.formatTime(item.expireTime),
          sign: item.points > 0 ? '+' : ''
        }))
        this.setData({
          records: reset ? rows : this.data.records.concat(rows),
          page,
          hasMore: page * this.data.size < (res.data.total || 0)
        })
      }
    } catch (error) {
      console.error('加载积分明细失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  formatTime(value) {
    if (!value) return ''
    return String(value).replace('T', ' ').substring(0, 16)
  },

  isPermanent(value) {
    return !value || String(value).indexOf('9999') === 0
  },

  onReachBottom() {
    this.loadRecords(false)
  }
})
