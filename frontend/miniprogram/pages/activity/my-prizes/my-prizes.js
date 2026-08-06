// 我的奖品页面
const { request } = require('../../../utils/request.js');

Page({
  data: {
    currentTab: 0, // 0-全部, 1-待领取, 2-已领取, 3-未中奖
    records: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadRecords();
  },

  onShow() {
    this.setData({ page: 1, records: [], hasMore: true });
    this.loadRecords();
  },

  /**
   * 切换标签
   */
  switchTab(e) {
    const tab = Number(e.currentTarget.dataset.tab);
    this.setData({
      currentTab: tab,
      page: 1,
      records: [],
      hasMore: true
    });
    this.loadRecords();
  },

  /**
   * 加载抽奖记录
   */
  async loadRecords() {
    if (this.data.loading || !this.data.hasMore) {
      return;
    }

    this.setData({ loading: true });

    try {
      const params = {
        page: this.data.page,
        size: this.data.size
      };

      // 根据标签筛选
      if (this.data.currentTab === 1) {
        params.status = 1; // 中奖待领取
        params.type = 2;
      } else if (this.data.currentTab === 2) {
        params.status = 2; // 已领取
        params.type = 2;
      } else if (this.data.currentTab === 3) {
        params.status = 3; // 未中奖
        params.type = 2;
      }

      const res = await request({
        url: '/api/lottery/records',
        data: params
      });

      if (res.code === 200) {
        const newRecords = res.data.records || [];
        const total = res.data.total || 0;
        
        // 格式化时间显示
        const formattedRecords = newRecords.map(record => ({
          ...record,
          enrollTime: this.formatTime(record.enrollTime),
          winTime: this.formatTime(record.winTime),
          claimTime: this.formatTime(record.claimTime),
          isWin: record.type === 2
        }));

        const allRecords = [...this.data.records, ...formattedRecords];

        this.setData({
          records: allRecords,
          hasMore: allRecords.length < total,
          loading: false
        });
      }
    } catch (error) {
      console.error('加载奖品记录失败:', error);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    }
  },

  /**
   * 格式化时间
   */
  formatTime(timeStr) {
    if (!timeStr) return '';
    if (typeof timeStr === 'string') {
      return timeStr.replace('T', ' ').substring(0, 16);
    }
    return timeStr;
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ page: this.data.page + 1 });
      this.loadRecords();
    }
  },

  /**
   * 领取奖品
   */
  async claimPrize(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认领取',
      content: '确定要领取这个奖品吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '领取中...' });
            const response = await request({
              url: `/api/lottery/claim/${id}`,
              method: 'POST'
            });

            wx.hideLoading();

            if (response.code === 200) {
              wx.showToast({ title: '领取成功' });
              this.setData({ page: 1, records: [], hasMore: true });
              this.loadRecords();
            } else {
              wx.showToast({
                title: response.message || '领取失败',
                icon: 'none'
              });
            }
          } catch (error) {
            wx.hideLoading();
            console.error('领取奖品失败:', error);
            wx.showToast({
              title: '领取失败',
              icon: 'none'
            });
          }
        }
      }
    });
  },

  /**
   * 返回抽奖页面
   */
  goBack() {
    wx.navigateBack();
  }
});
