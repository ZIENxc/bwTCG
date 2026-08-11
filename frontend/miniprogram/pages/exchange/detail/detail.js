const app = getApp();
const exchangeApi = require('../../../api/exchange.js');
const userApi = require('../../../api/user.js');
const util = require('../../../utils/util.js');

Page({
  data: { product: null, balance: 0, quantity: 1, totalPoints: 0, loading: true },

  onLoad(options) {
    if (!app.checkLogin()) return;
    Promise.all([exchangeApi.getProduct(options.id), userApi.getUserInfo()]).then(([productRes, userRes]) => {
      const product = productRes.data;
      const info = userRes.data || {};
      this.setData({ product, balance: info.availablePoints || 0, totalPoints: product.pointsCost, loading: false });
    }).catch(() => this.setData({ loading: false }));
  },

  changeQuantity(e) {
    const delta = Number(e.currentTarget.dataset.delta);
    const product = this.data.product;
    const quantity = Math.max(1, Math.min(product.stock, this.data.quantity + delta));
    this.setData({ quantity, totalPoints: quantity * product.pointsCost });
  },

  goConfirm() {
    if (!this.data.product || this.data.product.stock <= 0) return util.toast('商品已兑完');
    if (this.data.balance < this.data.totalPoints) return util.toast('可用积分不足');
    wx.setStorageSync('exchange_confirm', { product: this.data.product, quantity: this.data.quantity });
    wx.navigateTo({ url: '/pages/exchange/confirm/confirm' });
  }
});
