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
    loadError: false,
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
    activeFilter: '',
    skeletonItems: [1, 2, 3],
    filterLabels: {
      status: '状态',
      format: '赛制',
      distance: '距离'
    }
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
    this.setData({ loading: true, loadError: false });

    const params = Object.assign({
      page: page,
      size: PAGE_SIZE
    }, this.data.filters);

    return activityApi.getActivityList(params).then((res) => {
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
    }).catch(() => {
      this.setData({ loadError: true });
    }).finally(() => {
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
    const filterLabels = Object.assign({}, this.data.filterLabels);
    filters[type] = value;
    const options = this.data[type + 'Options'] || [];
    const selected = options.find((item) => String(item.value) === String(value));
    const defaults = { status: '状态', format: '赛制', distance: '距离' };
    filterLabels[type] = value && selected ? selected.label : defaults[type];
    this.setData({
      filters: filters,
      filterLabels: filterLabels,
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
    const map = { 0: 'canceled', 1: 'enrolling', 2: 'ongoing', 3: 'ended' };
    return map[status] || 'enrolling';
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
    const request = this.loadList(true);
    if (request && typeof request.finally === 'function') {
      request.finally(() => wx.stopPullDownRefresh());
    } else {
      wx.stopPullDownRefresh();
    }
  },

  onRetry() {
    this.loadList(true);
  }
});
