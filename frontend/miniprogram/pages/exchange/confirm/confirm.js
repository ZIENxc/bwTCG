const exchangeApi = require('../../../api/exchange.js');
const addressApi = require('../../../api/address.js');
const userApi = require('../../../api/user.js');
const util = require('../../../utils/util.js');

Page({
  data: { product: null, quantity: 1, totalPoints: 0, balance: 0, address: null, remark: '', submitting: false, requestNo: '' },

  onLoad() {
    const data = wx.getStorageSync('exchange_confirm');
    if (!data || !data.product) {
      util.toast('兑换商品信息已失效');
      return setTimeout(() => wx.navigateBack(), 800);
    }
    this.setData({
      product: data.product,
      quantity: data.quantity || 1,
      totalPoints: data.product.pointsCost * (data.quantity || 1),
      requestNo: this.createRequestNo()
    });
    this.loadAccount();
  },

  loadAccount() {
    Promise.all([addressApi.getAddressList(), userApi.getUserInfo()]).then(([addressRes, userRes]) => {
      const addresses = addressRes.data || [];
      const address = addresses.find((item) => item.isDefault === 1) || addresses[0] || null;
      this.setData({ address, balance: (userRes.data && userRes.data.availablePoints) || 0 });
    }).catch(() => {});
  },

  chooseAddress() {
    wx.chooseAddress({
      success: (res) => {
        addressApi.addAddress({
          receiverName: res.userName,
          receiverPhone: res.telNumber,
          province: res.provinceName,
          city: res.cityName,
          district: res.countyName,
          detailAddress: res.detailInfo,
          isDefault: 1
        }).then(() => {
          util.toast('地址已保存', 'success');
          this.loadAccount();
        }).catch(() => {});
      },
      fail: (err) => {
        if (err && err.errMsg && err.errMsg.indexOf('cancel') !== -1) return;
        util.toast('未能获取收货地址');
      }
    });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  submit() {
    if (!this.data.address) return util.toast('请先选择收货地址');
    if (this.data.balance < this.data.totalPoints) return util.toast('可用积分不足');
    if (this.data.submitting) return;
    this.setData({ submitting: true });
    exchangeApi.createOrder({
      productId: this.data.product.id,
      quantity: this.data.quantity,
      addressId: this.data.address.id,
      requestNo: this.data.requestNo,
      remark: this.data.remark
    }).then(() => {
      wx.removeStorageSync('exchange_confirm');
      util.toast('兑换成功', 'success');
      setTimeout(() => wx.redirectTo({ url: '/pages/exchange/records/records' }), 700);
    }).catch(() => {}).finally(() => this.setData({ submitting: false }));
  },

  createRequestNo() {
    return 'MP' + Date.now() + Math.random().toString(36).slice(2, 10);
  }
});
