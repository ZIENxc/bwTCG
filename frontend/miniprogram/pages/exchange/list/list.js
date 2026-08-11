const app = getApp();
const exchangeApi = require('../../../api/exchange.js');
const userApi = require('../../../api/user.js');

const PAGE_SIZE = 10;

Page({
  data: {
    list: [],
    balance: 0,
    page: 1,
    loading: false,
    hasMore: true
  },

  onLoad() {
    if (!app.checkLogin()) return;
    this.loadData(true);
  },

  onShow() {
    if (app.globalData.isLogin) this.loadBalance();
  },

  loadBalance() {
    userApi.getUserInfo().then((res) => {
      const info = res.data || {};
      app.globalData.userInfo = info;
      this.setData({ balance: info.availablePoints || 0 });
    }).catch(() => {});
  },

  loadData(reset) {
    if (this.data.loading) return;
    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true });
    exchangeApi.getProducts({ page, size: PAGE_SIZE }).then((res) => {
      const records = (res.data && res.data.records) || [];
      this.setData({
        list: reset ? records : this.data.list.concat(records),
        page: page + 1,
        hasMore: records.length >= PAGE_SIZE
      });
    }).catch(() => {}).finally(() => this.setData({ loading: false }));
  },

  goCashMall() {
    wx.switchTab({ url: '/pages/product/list/list' });
  },

  goRecords() {
    wx.navigateTo({ url: '/pages/exchange/records/records' });
  },

  openProduct(e) {
    wx.navigateTo({ url: '/pages/exchange/detail/detail?id=' + e.currentTarget.dataset.id });
  },

  onReachBottom() {
    if (this.data.hasMore) this.loadData(false);
  },

  onPullDownRefresh() {
    Promise.all([this.loadData(true), this.loadBalance()]);
    wx.stopPullDownRefresh();
  }
});
