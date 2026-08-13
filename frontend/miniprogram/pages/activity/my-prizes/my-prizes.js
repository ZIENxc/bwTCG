// 我的奖品页面
const { request } = require('../../../utils/request.js');

Page({
  data: {
    currentTab: 0, // 0-全部, 1-已中奖, 2-未中奖
    records: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.requestSerial = 0;
    this.loadRecords(true);
  },

  /**
   * 切换标签
   */
  switchTab(e) {
    const tab = Number(e.currentTarget.dataset.tab);
    if (tab === this.data.currentTab) {
      return;
    }
    this.setData({
      currentTab: tab,
      page: 1,
      hasMore: true,
      refreshing: true
    });
    this.loadRecords(true);
  },

  /**
   * 加载抽奖记录
   */
  async loadRecords(reset = false) {
    if (!reset && (this.data.loading || !this.data.hasMore)) {
      return;
    }

    const requestId = ++this.requestSerial;
    const currentTab = this.data.currentTab;
    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true, refreshing: reset });

    try {
      const params = {
        page,
        size: this.data.size
      };

      // 根据标签筛选
      if (currentTab === 1) {
        // 已中奖包含待领取和已领取记录。
        params.type = 2;
      } else if (currentTab === 2) {
        params.status = 3; // 未中奖
      }

      const res = await request({
        url: '/api/lottery/records',
        data: params
      });

      if (res.code === 200) {
        if (requestId !== this.requestSerial) {
          return;
        }
        const newRecords = res.data.records || [];
        const total = res.data.total || 0;
        
        // 格式化时间显示
        const filteredRecords = newRecords.filter((record) => {
          const recordType = Number(record.type);
          const recordStatus = Number(record.status);
          if (currentTab === 1) {
            return recordStatus !== 3 && (record.isWin === true || recordType === 2);
          }
          if (currentTab === 2) {
            return recordStatus === 3;
          }
          return true;
        });
        const formattedRecords = filteredRecords.map(record => ({
          ...record,
          enrollTime: this.formatTime(record.enrollTime),
          winTime: this.formatTime(record.winTime),
          claimTime: this.formatTime(record.claimTime),
          isWin: Number(record.status) !== 3
            && (record.isWin === true || Number(record.type) === 2)
        }));

        const allRecords = reset ? formattedRecords : [...this.data.records, ...formattedRecords];

        this.setData({
          records: allRecords,
          page,
          hasMore: page * this.data.size < total,
          loading: false,
          refreshing: false
        });
      }
    } catch (error) {
      if (requestId !== this.requestSerial) {
        return;
      }
      console.error('加载奖品记录失败:', error);
      this.setData({ loading: false, refreshing: false });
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
      this.loadRecords(false);
    }
  },

  onReachBottom() {
    this.loadMore();
  },

  /**
   * 领取奖品
   */
  async claimPrize(e) {
    wx.showModal({
      title: '到店核销',
      content: '请到店出示中奖记录，由商家工作人员核销领取。',
      showCancel: false
    });
  },

  /**
   * 返回抽奖页面
   */
  goBack() {
    wx.navigateBack();
  }
});
