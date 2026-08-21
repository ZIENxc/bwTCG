/**
 * profile.js
 * 我的页面：个人信息、积分、快捷入口
 */
const app = getApp();
const userApi = require('../../api/user.js');
const util = require('../../utils/util.js');

Page({
  data: {
    isLogin: false,
    userInfo: null,
    // 积分
    points: 0,
    // 订单快捷入口
    orderEntries: [
      { status: 0, icon: '/images/icons/order-payment.png', tone: 'gold', text: '待付款' },
      { status: 1, icon: '/images/icons/order-shipping.png', tone: 'blue', text: '待发货' },
      { status: 2, icon: '/images/icons/order-receiving.png', tone: 'purple', text: '待收货' },
      { status: 3, icon: '/images/icons/order-completed.png', tone: 'green', text: '已完成' }
    ],
    // 功能入口
    funcEntries: [
      { icon: '/images/icons/feature-event.png', text: '我的报名', desc: '查看已报名的赛事', path: '/pages/activity/list/list' },
      { icon: '/images/icons/nav-home.png', text: '参赛扫码', desc: '扫描商家动态码记录参赛次数', path: '/pages/match/scan/scan' },
      { icon: '/images/icons/order-receiving.png', text: '我的订单', desc: '管理购买与配送', path: '/pages/order/list/list' },
      { icon: '/images/icons/nav-home.png', text: '我的地址', desc: '管理收货人与配送地址', path: '/pages/address/list/list' },
      { icon: '/images/icons/feature-points.png', text: '我的奖品', desc: '查看抽选结果与领奖进度', path: '/pages/activity/my-prizes/my-prizes' },
      { icon: '/images/icons/feature-points.png', text: '积分明细', desc: '查看积分获取与消耗记录', path: '/pages/points/points' },
      { icon: '/images/icons/feature-points.png', text: '兑换记录', desc: '查看积分好礼进度', path: '/pages/exchange/records/records' }
    ]
  },

  onLoad() {
    this.refreshLoginState();
  },

  onShow() {
    this.syncTabBar();
    this.refreshLoginState();
    if (this.data.isLogin) {
      this.loadUserInfo();
    }
  },

  syncTabBar() {
    if (typeof this.getTabBar !== 'function') {
      return;
    }
    const tabBar = this.getTabBar();
    if (tabBar) {
      tabBar.setData({ selected: 3, switching: false });
    }
  },

  /**
   * 刷新登录态
   */
  refreshLoginState() {
    const isLogin = app.globalData.isLogin;
    const userInfo = app.globalData.userInfo;
    this.setData({
      isLogin,
      userInfo,
      points: (userInfo && userInfo.availablePoints) || 0
    });
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    userApi.getUserInfo().then((res) => {
      const info = res.data;
      app.globalData.userInfo = info;
      this.setData({
        userInfo: info,
        points: (info && info.availablePoints) || 0
      });
    }).catch(() => {});
  },

  /**
   * 点击头像/登录
   */
  onLoginTap() {
    if (this.data.isLogin) {
      return;
    }
    wx.navigateTo({ url: '/pages/login/login' });
  },

  /**
   * 点击订单快捷入口
   */
  onOrderEntry(e) {
    if (!this.checkLogin()) {
      return;
    }
    const status = e.currentTarget.dataset.status;
    wx.navigateTo({
      url: '/pages/order/list/list?status=' + status
    });
  },

  goPointsMall() {
    if (!this.checkLogin()) {
      return;
    }
    wx.navigateTo({ url: '/pages/exchange/list/list' });
  },

  /**
   * 点击功能入口
   */
  onFuncEntry(e) {
    if (!this.checkLogin()) {
      return;
    }
    const path = e.currentTarget.dataset.path;
    const tabPaths = ['/pages/index/index', '/pages/activity/list/list', '/pages/cart/cart', '/pages/profile/profile'];
    if (tabPaths.indexOf(path) > -1) {
      wx.switchTab({ url: path });
    } else {
      wx.navigateTo({ url: path });
    }
  },

  /**
   * 全部订单
   */
  goAllOrders() {
    if (!this.checkLogin()) {
      return;
    }
    wx.navigateTo({ url: '/pages/order/list/list' });
  },

  /**
   * 登录校验
   */
  checkLogin() {
    return app.checkLogin();
  },

  /**
   * 退出登录
   */
  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确认退出登录？',
      confirmColor: '#e6a23c',
      success: (res) => {
        if (res.confirm) {
          app.clearLoginState();
          this.refreshLoginState();
          util.toast('已退出登录');
        }
      }
    });
  }
});
