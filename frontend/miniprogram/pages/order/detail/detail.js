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
