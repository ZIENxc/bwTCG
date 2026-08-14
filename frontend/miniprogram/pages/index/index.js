/**
 * index.js
 * 首页：推荐活动、热门商品、快速入口
 */
const app = getApp();
const activityApi = require('../../api/activity.js');
const productApi = require('../../api/product.js');
const util = require('../../utils/util.js');

const PRODUCT_PAGE_SIZE = 10;

Page({
  data: {
    bannerList: [
      { image: '/images/banners/storefront.jpg', title: '欢迎来到 BLACKWOOD', desc: '专业 TCG 门店 · 正版卡牌与周边' },
      { image: '/images/banners/showroom.jpg', title: '精选卡牌陈列', desc: '到店选购 · 发现更多收藏好物' },
      { image: '/images/banners/play-area.jpg', title: '沉浸式对战空间', desc: '赛事活动 · 牌友交流 · 日常练习' }
    ],
    currentBanner: 0,
    // 推荐活动列表
    activityList: [],
    // 热门商品列表
    productList: [],
    skeletonItems: [1, 2, 3],
    productPage: 1,
    productHasMore: true,
    productLoading: false,
    homeError: false,
    // 快速入口
    quickEntries: [
      { icon: '/images/icons/feature-event.png', tone: 'gold', text: '赛事活动', path: '/pages/activity/list/list' },
      { icon: '/images/icons/feature-shop.png', tone: 'blue', text: '卡牌商城', path: '/pages/product/list/list' },
      { icon: '/images/icons/feature-points.png', tone: 'purple', text: '积分好礼', path: '/pages/exchange/list/list' },
      { icon: '/images/icons/feature-checkin.png', tone: 'green', text: '活动签到', path: '/pages/activity/checkin/checkin' }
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

  onBannerChange(e) {
    this.setData({ currentBanner: e.detail.current });
  },

  previewBanner(e) {
    const current = e.currentTarget.dataset.image;
    wx.previewImage({
      current,
      urls: this.data.bannerList.map((item) => item.image)
    });
  },

  /**
   * 加载首页数据：活动 + 商品
   */
  loadHomeData() {
    this.setData({ loading: true, productLoading: true, homeError: false });
    return Promise.all([
      activityApi.getActivityList({ page: 1, size: 10, type: 2, activeOnly: true }),
      productApi.getProductList({ page: 1, size: PRODUCT_PAGE_SIZE })
    ]).then(([actRes, prodRes]) => {
      const activityList = this.formatActivities(actRes.data);
      const productList = this.formatProducts(prodRes.data);
      this.setData({
        activityList,
        productList,
        productPage: 2,
        productHasMore: this.hasMoreProducts(prodRes.data, productList.length)
      });
    }).catch(() => {
      this.setData({ homeError: true });
    }).finally(() => {
      this.setData({ loading: false, productLoading: false });
    });
  },

  loadMoreProducts() {
    if (this.data.productLoading || !this.data.productHasMore) {
      return;
    }
    const page = this.data.productPage;
    this.setData({ productLoading: true });
    productApi.getProductList({ page, size: PRODUCT_PAGE_SIZE }).then((res) => {
      const products = this.formatProducts(res.data);
      this.setData({
        productList: this.data.productList.concat(products),
        productPage: page + 1,
        productHasMore: this.hasMoreProducts(res.data, products.length)
      });
    }).catch(() => {}).finally(() => {
      this.setData({ productLoading: false });
    });
  },

  hasMoreProducts(data, loadedCount) {
    if (data && data.pages !== undefined && data.current !== undefined) {
      return Number(data.current) < Number(data.pages);
    }
    return loadedCount >= PRODUCT_PAGE_SIZE;
  },

  /**
   * 格式化活动列表数据
   */
  formatActivities(data) {
    const list = (data && data.records) || (data && data.list) || [];
    return list.filter((item) => {
      const deadline = item.drawTime || item.endTime;
      const deadlineTime = deadline ? new Date(String(deadline).replace(/-/g, '/')).getTime() : 0;
      return Number(item.lotteryDrawn || 0) !== 1
        && Number(item.status) !== 0
        && Number(item.status) !== 3
        && (!deadlineTime || deadlineTime > Date.now());
    }).map((item) => {
      return Object.assign({}, item, {
        coverUrl: item.coverImage,
        location: item.address,
        feeText: item.feeCents ? util.formatPrice(item.feeCents) : '0.00',
        statusText: this.getStatusText(item.status),
        statusType: this.getStatusType(item.status),
        activityStartTimeText: util.formatTime(
          item.enrollStartTime || item.startTime,
          'MM-DD HH:mm'
        ),
        activityEndTimeText: util.formatTime(
          item.enrollEndTime || item.drawTime || item.endTime,
          'MM-DD HH:mm'
        ),
        formatText: '抽选活动'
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
    const map = { 0: 'canceled', 1: 'enrolling', 2: 'ongoing', 3: 'ended' };
    return map[status] || 'enrolling';
  },

  /**
   * 点击快速入口
   */
  onQuickEntry(e) {
    const path = e.currentTarget.dataset.path;
    // tabBar 页面用 switchTab，其余用 navigateTo
    const tabPaths = ['/pages/index/index', '/pages/activity/list/list', '/pages/cart/cart', '/pages/profile/profile'];
    if (tabPaths.indexOf(path) > -1) {
      wx.switchTab({ url: path });
    } else if (path === '/pages/product/list/list') {
      wx.navigateTo({ url: path });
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
    wx.navigateTo({ url: '/pages/product/list/list' });
  },

  openProduct(e) {
    wx.navigateTo({ url: '/pages/product/detail/detail?id=' + e.currentTarget.dataset.id });
  },

  openActivity(e) {
    wx.navigateTo({ url: '/pages/activity/detail/detail?id=' + e.currentTarget.dataset.id });
  },

  onRetryHome() {
    this.loadHomeData();
  },

  onReachBottom() {
    this.loadMoreProducts();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadHomeData().finally(() => wx.stopPullDownRefresh());
  }
});
