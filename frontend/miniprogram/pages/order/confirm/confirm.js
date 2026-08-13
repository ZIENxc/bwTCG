/**
 * confirm.js
 * 订单确认页：地址选择、发货方式、提交订单
 */
const app = getApp();
const orderApi = require('../../../api/order.js');
const addressApi = require('../../../api/address.js');
const util = require('../../../utils/util.js');

// 发货方式：1快递 2自提
const SHIPPING_EXPRESS = 1;
const SHIPPING_PICKUP = 2;

Page({
  data: {
    // 待结算商品（来自缓存）
    items: [],
    // 收货地址
    address: null,
    // 发货方式
    shippingType: SHIPPING_EXPRESS,
    shippingOptions: [
      { value: SHIPPING_EXPRESS, label: '快递配送' },
      { value: SHIPPING_PICKUP, label: '到店自提' }
    ],
    remark: '',
    // 金额
    goodsCents: 0,
    freightCents: 0,
    totalCents: 0,
    goodsText: '0.00',
    freightText: '0.00',
    totalText: '0.00',
    submitting: false,
    from: ''
  },

  onLoad(options) {
    this.setData({ from: options.from || '' });
    this.loadItems();
    this.loadDefaultAddress();
  },

  onShow() {
    const selectedAddress = wx.getStorageSync('selected_delivery_address');
    if (selectedAddress) {
      wx.removeStorageSync('selected_delivery_address');
      this.setData({ address: selectedAddress });
      this.recalc();
    }
  },

  /**
   * 从缓存读取待结算商品
   */
  loadItems() {
    const items = wx.getStorageSync('confirm_items') || [];
    const list = items.map((item) => {
      return Object.assign({}, item, {
        priceText: util.formatPrice(item.price)
      });
    });
    let goodsCents = 0;
    items.forEach((item) => {
      goodsCents += item.price * item.quantity;
    });
    this.setData({
      items: list,
      goodsCents: goodsCents,
      goodsText: util.formatPrice(goodsCents)
    });
    this.recalc();
  },

  /**
   * 加载默认收货地址
   */
  loadDefaultAddress() {
    addressApi.getAddressList().then((res) => {
      const list = res.data || [];
      const def = list.find((a) => a.isDefault) || list[0] || null;
      this.setData({ address: def });
      this.recalc();
    }).catch(() => {});
  },

  /**
   * 切换发货方式
   */
  onShippingChange(e) {
    const shippingType = e.currentTarget.dataset.value;
    this.setData({ shippingType: shippingType });
    this.recalc();
  },

  onChooseAddress() {
    wx.navigateTo({ url: '/pages/address/list/list?select=1' });
  },

  /**
   * 备注输入
   */
  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  /**
   * 重新计算金额（自提免运费）
   */
  recalc() {
    const freightCents = this.data.shippingType === SHIPPING_EXPRESS ? 800 : 0;
    const totalCents = this.data.goodsCents + freightCents;
    this.setData({
      freightCents: freightCents,
      freightText: util.formatPrice(freightCents),
      totalCents: totalCents,
      totalText: util.formatPrice(totalCents)
    });
  },

  /**
   * 提交订单
   */
  onSubmit() {
    if (this.data.shippingType === SHIPPING_EXPRESS && !this.data.address) {
      util.toast('请选择收货地址');
      return;
    }
    if (this.data.submitting) {
      return;
    }
    this.setData({ submitting: true });

    const payload = {
      items: this.data.items.map((item) => {
        return {
          productId: item.productId,
          specId: item.specId,
          quantity: item.quantity,
          cartId: item.cartId
        };
      }),
      addressId: this.data.address ? this.data.address.id : '',
      shippingType: this.data.shippingType,
      remark: this.data.remark
    };

    orderApi.createOrder(payload).then((res) => {
      const data = res.data || {};
      // 清理购物车缓存
      wx.removeStorageSync('confirm_items');
      if (data.payParams) {
        this.invokeWxPay(data.payParams, data.orderId);
      } else {
        util.toast('下单成功', 'success');
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail/detail?id=' + (data.orderId || '') });
        }, 800);
      }
    }).catch(() => {}).finally(() => {
      this.setData({ submitting: false });
    });
  },

  /**
   * 拉起微信支付
   */
  invokeWxPay(payParams, orderId) {
    wx.requestPayment({
      timeStamp: payParams.timeStamp,
      nonceStr: payParams.nonceStr,
      package: payParams.package,
      signType: payParams.signType || 'MD5',
      paySign: payParams.paySign,
      success: () => {
        util.toast('支付成功', 'success');
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail/detail?id=' + orderId });
        }, 800);
      },
      fail: () => {
        util.toast('支付已取消');
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail/detail?id=' + orderId });
        }, 800);
      }
    });
  }
});
