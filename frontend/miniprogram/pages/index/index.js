/**
 * index.js
 * 首页：推荐活动、热门商品、快速入口
 */
const app = getApp();
const activityApi = require('../../api/activity.js');
const productApi = require('../../api/product.js');
const util = require('../../utils/util.js');

Page({
  data: {
    // 推荐活动列表
    activityList: [],
    // 热门商品列表
    productList: [],
    skeletonItems: [1, 2],
    // 快速入口
    quickEntries: [
      { icon: '赛', tone: 'gold', text: '赛事活动', path: '/pages/activity/list/list' },
      { icon: '商', tone: 'blue', text: '卡牌商城', path: '/pages/product/list/list' },
      { icon: '榜', tone: 'purple', text: '积分排行', path: '/pages/activity/ranking/ranking' },
      { icon: '签', tone: 'green', text: '活动签到', path: '/pages/activity/checkin/checkin' }
    ],
    loading: false
  },

  onLoad() {
    this.loadHomeData();
  },

  onShow() {
    this.syncTabBar();
    // 刷新登录态展示
    this.setData({
      // 触发视图刷新用户态
    });
  },

  syncTabBar() {
    if (typeof this.getTabBar !== 'function') {
      return;
    }
    const tabBar = this.getTabBar();
    if (tabBar) {
      tabBar.setData({ selected: 0, switching: false });
    }
  },

  /**
   * 加载首页数据：活动 + 商品
   */
  loadHomeData() {
    this.setData({ loading: true });
    // 并行加载活动与商品
    Promise.all([
      activityApi.getActivityList({ page: 1, size: 4 }),
      productApi.getProductList({ page: 1, size: 6 })
    ]).then(([actRes, prodRes]) => {
      const activityList = this.formatActivities(actRes.data);
      const productList = this.formatProducts(prodRes.data);
      this.setData({ activityList, productList });
    }).catch(() => {
      // 错误已在 request 层提示
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 格式化活动列表数据
   */
  formatActivities(data) {
    const list = (data && data.records) || (data && data.list) || [];
    return list.map((item) => {
      return Object.assign({}, item, {
        feeText: item.fee ? util.formatPrice(item.fee) : '0.00',
        statusText: this.getStatusText(item.status),
        statusType: this.getStatusType(item.status),
        formatText: item.format || '标准赛'
      });
    });
  },

  /**
   * 格式化商品列表数据
   */
  formatProducts(data) {
    const list = (data && data.records) || (data && data.list) || [];
    return list.map((item) => {
      return Object.assign({}, item, {
        priceText: util.formatPrice(item.basePrice)
      });
    });
  },

  /**
   * 活动状态文案
   */
  getStatusText(status) {
    const map = { 0: '待开始', 1: '报名中', 2: '进行中', 3: '已结束' };
    return map[status] || '报名中';
  },

  /**
   * 活动状态类型（用于样式）
   */
  getStatusType(status) {
    const map = { 0: 'default', 1: 'default', 2: 'default', 3: 'ended' };
    return map[status] || 'default';
  },

  /**
   * 点击快速入口
   */
  onQuickEntry(e) {
    const path = e.currentTarget.dataset.path;
    // tabBar 页面用 switchTab，其余用 navigateTo
    const tabPaths = ['/pages/index/index', '/pages/activity/list/list', '/pages/product/list/list', '/pages/profile/profile'];
    if (tabPaths.indexOf(path) > -1) {
      wx.switchTab({ url: path });
    } else {
      // 需要登录的页面先校验
      if (!app.checkLogin()) {
        return;
      }
      wx.navigateTo({ url: path });
    }
  },

  /**
   * 查看更多活动
   */
  goActivityList() {
    wx.switchTab({ url: '/pages/activity/list/list' });
  },

  /**
   * 查看更多商品
   */
  goProductList() {
    wx.switchTab({ url: '/pages/product/list/list' });
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadHomeData();
    wx.stopPullDownRefresh();
  }
});
