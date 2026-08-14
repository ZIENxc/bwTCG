/**
 * list.js
 * 活动列表页：支持时间、赛制、距离筛选，分页加载
 */
const app = getApp();
const activityApi = require('../../../api/activity.js');
const util = require('../../../utils/util.js');

// 分页常量
const PAGE_SIZE = 10;

Page({
  data: {
    list: [],
    page: 1,
    hasMore: true,
    loading: false,
    // 筛选项
    filters: {
      status: '',     // 时间/状态筛选
      format: '',     // 赛制
      distance: ''    // 距离
    },
    // 筛选选项
    statusOptions: [
      { value: '', label: '全部' },
      { value: '1', label: '报名中' },
      { value: '2', label: '进行中' },
      { value: '3', label: '已结束' }
    ],
    formatOptions: [
      { value: '', label: '全部' },
      { value: '1', label: '瑞士制' },
      { value: '2', label: '淘汰赛' },
      { value: '3', label: '混合赛制' }
    ],
    distanceOptions: [
      { value: '', label: '全部' },
      { value: '5', label: '5km内' },
      { value: '20', label: '20km内' },
      { value: '100', label: '100km内' }
    ],
    // 当前展开的筛选类型
    activeFilter: ''
  },

  onLoad() {
    this.loadList(true);
  },

  onShow() {
    this.syncTabBar();
  },

  syncTabBar() {
    if (typeof this.getTabBar !== 'function') {
      return;
    }
    const tabBar = this.getTabBar();
    if (tabBar) {
      tabBar.setData({ selected: 1, switching: false });
    }
  },

  /**
   * 加载活动列表
   * @param {boolean} reset - 是否重置为第一页
   */
  loadList(reset = false) {
    if (this.data.loading) {
      return;
    }
    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true });

    const params = Object.assign({
      page: page,
      size: PAGE_SIZE
    }, this.data.filters);

    activityApi.getActivityList(params).then((res) => {
      const data = res.data || {};
      const records = data.records || data.list || [];
      const newList = records.map((item) => {
        return Object.assign({}, item, {
          coverUrl: item.coverImage,
          location: item.address,
          feeText: item.feeCents ? util.formatPrice(item.feeCents) : '0.00',
          statusText: Number(item.lotteryDrawn || 0) === 1 ? '已开奖' : this.getStatusText(item.status),
          statusType: Number(item.lotteryDrawn || 0) === 1 ? 'ended' : this.getStatusType(item.status),
          formatText: Number(item.type) === 2
            ? '抽选活动'
            : (({ 1: '瑞士制', 2: '淘汰赛', 3: '混合赛制' })[item.format] || '瑞士制'),
          distanceText: util.formatDistance(item.distance)
        });
      });
      this.setData({
        list: reset ? newList : this.data.list.concat(newList),
        page: page + 1,
        hasMore: newList.length >= PAGE_SIZE
      });
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 切换筛选面板展开
   */
  toggleFilter(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({
      activeFilter: this.data.activeFilter === type ? '' : type
    });
  },

  /**
   * 选择筛选项
   */
  onFilterSelect(e) {
    const { type, value } = e.currentTarget.dataset;
    const filters = Object.assign({}, this.data.filters);
    filters[type] = value;
    this.setData({
      filters: filters,
      activeFilter: ''
    });
    this.loadList(true);
  },

  /**
   * 状态文案
   */
  getStatusText(status) {
    const map = { 0: '已取消', 1: '报名中', 2: '进行中', 3: '已结束' };
    return map[status] || '报名中';
  },

  /**
   * 状态类型
   */
  getStatusType(status) {
    const map = { 0: 'default', 1: 'default', 2: 'default', 3: 'ended' };
    return map[status] || 'default';
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadList(false);
    }
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadList(true);
    wx.stopPullDownRefresh();
  }
});
