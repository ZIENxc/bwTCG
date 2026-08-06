/**
 * ranking.js
 * 积分排行榜：周榜/月榜/总榜切换
 */
const activityApi = require('../../../api/activity.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    // 当前榜单类型
    activeType: 'week',
    // 榜单类型选项
    typeOptions: [
      { value: 'week', label: '周榜' },
      { value: 'month', label: '月榜' },
      { value: 'all', label: '总榜' }
    ],
    // 排行榜列表
    list: [],
    // 当前用户排名
    myRank: null,
    activityId: '',
    loading: false
  },

  onLoad(options) {
    this.setData({ activityId: options.activityId || '' });
    this.loadRanking();
  },

  /**
   * 切换榜单类型
   */
  onTypeChange(e) {
    const type = e.currentTarget.dataset.type;
    if (type === this.data.activeType) {
      return;
    }
    this.setData({ activeType: type });
    this.loadRanking();
  },

  /**
   * 加载排行榜
   */
  loadRanking() {
    this.setData({ loading: true });
    const params = {
      type: this.data.activeType
    };
    if (this.data.activityId) {
      params.activityId = this.data.activityId;
    }
    activityApi.getRanking(params).then((res) => {
      const data = res.data || {};
      const list = data.list || data.records || [];
      this.setData({
        list: list,
        myRank: data.myRank || null
      });
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  onPullDownRefresh() {
    this.loadRanking();
    wx.stopPullDownRefresh();
  }
});
