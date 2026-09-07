/**
 * confirm.js
 * 订单确认页：地址选择、发货方式、提交订单
 */
const app = getApp();
const orderApi = require('../../../api/order.js');
const addressApi = require('../../../api/address.js');
const userApi = require('../../../api/user.js');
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
    availablePoints: 0,
    optionalPoints: 0,
    requiredPoints: 0,
    maxOptionalPoints: 0,
    submitting: false,
    from: ''
  },

  onLoad(options) {
    this.setData({ from: options.from || '' });
    this.loadItems();
    this.loadDefaultAddress();
    this.loadPoints();
  },

  loadPoints() {
    userApi.getPointsSummary().then((res) => {
      const data = res.data || {};
      this.setData({ availablePoints: Number(data.availablePoints || 0) });
      this.recalc();
    }).catch(() => {});
  },

  onPointsInput(e) {
    const value = Math.max(0, Math.min(Number(e.detail.value || 0), this.data.maxOptionalPoints));
    this.setData({ optionalPoints: Math.floor(value) });
    this.recalc();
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
    this.applyShippingOptions();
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
    if (!this.data.shippingOptions.some((item) => item.value === shippingType)) {
      util.toast('当前商品不支持该配送方式');
      return;
    }
    this.setData({ shippingType: shippingType });
    this.recalc();
  },

  applyShippingOptions() {
    const items = this.data.items || [];
    if (!items.length) {
      return;
    }
    const supportExpress = items.every((item) => item.supportExpress !== false);
    const supportPickup = items.every((item) => item.supportPickup !== false);
    const shippingOptions = [];
    if (supportExpress) {
      shippingOptions.push({ value: SHIPPING_EXPRESS, label: '快递配送' });
    }
    if (supportPickup) {
      shippingOptions.push({ value: SHIPPING_PICKUP, label: '到店自提' });
    }
    const current = shippingOptions.some((item) => item.value === this.data.shippingType)
      ? this.data.shippingType
      : (shippingOptions[0] ? shippingOptions[0].value : 0);
    this.setData({ shippingOptions, shippingType: current });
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
    const items = this.data.items || [];
    const requiredPoints = items.reduce((sum, item) => sum + (Number(item.pointsPaymentMode) === 2
      ? Number(item.maxPointsPerItem || 0) * Number(item.quantity || 0) : 0), 0);
    const cashGoods = items.reduce((sum, item) => sum + (Number(item.pointsPaymentMode) === 2
      ? 0 : Number(item.price || 0) * Number(item.quantity || 0)), 0);
    const configuredOptional = items.reduce((sum, item) => sum + (Number(item.pointsPaymentMode) === 1
      ? Math.min(Number(item.maxPointsPerItem || 0) * Number(item.quantity || 0),
        Number(item.price || 0) * Number(item.quantity || 0)) : 0), 0);
    const availableForOptional = Math.max(0, this.data.availablePoints - requiredPoints);
    const maxOptionalPoints = Math.min(configuredOptional, availableForOptional);
    const optionalPoints = Math.min(this.data.optionalPoints, maxOptionalPoints);
    const totalCents = cashGoods - optionalPoints + freightCents;
    this.setData({
      freightCents: freightCents,
      freightText: util.formatPrice(freightCents),
      totalCents: totalCents,
      totalText: util.formatPrice(totalCents),
      requiredPoints,
      maxOptionalPoints,
      optionalPoints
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
    if (this.data.requiredPoints > this.data.availablePoints) {
      util.toast('可用积分不足，无法兑换所选商品');
      return;
    }
    this.setData({ submitting: true });

    const payload = {
      items: this.buildOrderItems(),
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
      } else if (Number(data.paymentStatus) === 0) {
        util.toast(data.message || '订单已创建，请稍后完成支付');
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail/detail?id=' + (data.orderId || '') });
        }, 800);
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

  buildOrderItems() {
    let remaining = this.data.optionalPoints;
    return this.data.items.map((item) => {
      let pointsToUse = 0;
      if (Number(item.pointsPaymentMode) === 1) {
        const limit = Math.min(Number(item.maxPointsPerItem || 0) * Number(item.quantity || 0),
          Number(item.price || 0) * Number(item.quantity || 0));
        pointsToUse = Math.min(limit, remaining);
        remaining -= pointsToUse;
      }
      return { productId: item.productId, specId: item.specId, quantity: item.quantity,
        cartId: item.cartId, pointsToUse };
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
        util.toast('支付已提交，正在确认');
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail/detail?id=' + orderId + '&poll=1' });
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
