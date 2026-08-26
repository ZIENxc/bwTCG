/**
 * detail.js
 * 订单详情页：订单信息、商品明细、地址、金额、操作
 */
const orderApi = require('../../../api/order.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    id: '',
    detail: null,
    loading: true,
    // 格式化字段
    statusText: '',
    createTimeText: '',
    payTimeText: '',
    totalText: '0.00',
    goodsText: '0.00',
    freightText: '0.00',
    shippingTypeText: ''
  },

  onLoad(options) {
    this.setData({ id: options.id || '' });
    this.loadDetail();
    if (options.poll === '1') {
      this.waitForPayment(6);
    }
  },

  /**
   * 加载订单详情
   */
  loadDetail() {
    if (!this.data.id) {
      return;
    }
    this.setData({ loading: true });
    orderApi.getOrderDetail(this.data.id).then((res) => {
      const detail = res.data || {};
      const items = (detail.items || []).map((item) => {
        return Object.assign({}, item, {
          priceText: util.formatPrice(item.price)
        });
      });
      detail.items = items;
      this.setData({
        detail: detail,
        statusText: this.getStatusText(detail.status),
        createTimeText: util.formatTime(detail.createTime),
        payTimeText: detail.payTime ? util.formatTime(detail.payTime) : '',
        totalText: util.formatPrice(detail.totalAmount),
        goodsText: util.formatPrice(detail.goodsAmount),
        freightText: util.formatPrice(detail.freightAmount),
        shippingTypeText: this.getShippingText(detail.shippingType)
      });
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 状态文案
   */
  getStatusText(status) {
    const map = { 0: '已取消', 1: '待付款', 2: '待发货', 3: '待收货', 4: '已完成' };
    return map[status] !== undefined ? map[status] : '未知';
  },

  /**
   * 发货方式文案
   */
  getShippingText(type) {
    const map = { 1: '快递配送', 2: '到店自提' };
    return map[type] || '快递配送';
  },

  /**
   * 取消订单
   */
  onCancel() {
    wx.showModal({
      title: '提示',
      content: '确认取消该订单？',
      confirmColor: '#e6a23c',
      success: (res) => {
        if (res.confirm) {
          orderApi.cancelOrder(this.data.id).then(() => {
            util.toast('已取消', 'success');
            this.loadDetail();
          }).catch(() => {});
        }
      }
    });
  },

  onRefund() {
    wx.showModal({
      title: '申请退款',
      content: '确认申请该订单退款吗？',
      success: (res) => {
        if (!res.confirm) return;
        orderApi.requestRefund(this.data.id).then(() => {
          util.toast('退款申请已提交', 'success');
          this.loadDetail();
        }).catch(() => {});
      }
    });
  },

  onPay() {
    if (!this.data.id || !this.data.detail || Number(this.data.detail.payStatus) === 1) {
      return;
    }
    orderApi.payOrder(this.data.id).then((res) => {
      const data = res.data || {};
      if (data.payParams) {
        this.invokeWxPay(data.payParams);
      } else {
        util.toast(data.message || '支付功能暂未配置');
      }
    }).catch(() => {});
  },

  invokeWxPay(payParams) {
    wx.requestPayment({
      timeStamp: payParams.timeStamp,
      nonceStr: payParams.nonceStr,
      package: payParams.package,
      signType: payParams.signType || 'MD5',
      paySign: payParams.paySign,
      success: () => {
        util.toast('支付已提交，正在确认');
        this.waitForPayment(6);
      },
      fail: () => util.toast('支付已取消')
    });
  },

  waitForPayment(attempts) {
    if (attempts <= 0) {
      util.toast('支付结果确认中，请稍后刷新订单');
      this.loadDetail();
      return;
    }
    setTimeout(() => {
      orderApi.getOrderDetail(this.data.id).then((res) => {
        const detail = res.data || {};
        if (Number(detail.payStatus) === 1) {
          this.loadDetail();
          util.toast('支付成功', 'success');
          return;
        }
        this.waitForPayment(attempts - 1);
      }).catch(() => this.waitForPayment(attempts - 1));
    }, 1000);
  },

  /**
   * 复制订单号
   */
  onCopyNo() {
    wx.setClipboardData({
      data: this.data.detail.orderNo || '',
      success: () => util.toast('已复制', 'success')
    });
  },

  onPullDownRefresh() {
    this.loadDetail();
    wx.stopPullDownRefresh();
  }
});
