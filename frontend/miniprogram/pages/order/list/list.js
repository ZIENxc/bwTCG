/**
 * list.js
 * 订单列表页：按状态筛选、分页
 */
const orderApi = require('../../../api/order.js');
const util = require('../../../utils/util.js');

const PAGE_SIZE = 10;

Page({
  data: {
    // 状态标签
    tabs: [
      { value: '', label: '全部' },
      { value: '1', label: '待付款' },
      { value: '2', label: '待发货' },
      { value: '3', label: '待收货' },
      { value: '4', label: '已完成' }
    ],
    activeStatus: '',
    list: [],
    page: 1,
    hasMore: true,
    loading: false,
    loadError: false
  },

  onLoad(options) {
    if (options.status !== undefined && options.status !== '') {
      this.setData({ activeStatus: String(options.status) });
    }
    this.loadList(true);
  },

  /**
   * 切换状态标签
   */
  onTabChange(e) {
    const value = e.currentTarget.dataset.value;
    if (value === this.data.activeStatus) {
      return;
    }
    this.setData({ activeStatus: value });
    this.loadList(true);
  },

  /**
   * 加载订单列表
   */
  loadList(reset = false) {
    if (this.data.loading) {
      return;
    }
    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true, loadError: false });

    const params = {
      page: page,
      size: PAGE_SIZE,
      status: this.data.activeStatus
    };

    orderApi.getOrderList(params).then((res) => {
      const data = res.data || {};
      const records = data.records || data.list || [];
      const newList = records.map((item) => {
        item.items = (item.items || []).map((goods) => Object.assign({}, goods, {
          priceText: util.formatPrice(goods.price)
        }));
        return Object.assign({}, item, {
          totalText: util.formatPrice(item.totalAmount),
          createTimeText: util.formatTime(item.createTime),
          statusText: this.getStatusText(item.status)
        });
      });
      this.setData({
        list: reset ? newList : this.data.list.concat(newList),
        page: page + 1,
        hasMore: newList.length >= PAGE_SIZE
      });
    }).catch(() => {
      this.setData({ loadError: true });
    }).finally(() => {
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
   * 取消订单
   */
  onCancel(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确认取消该订单？',
      confirmColor: '#e6a23c',
      success: (res) => {
        if (res.confirm) {
          orderApi.cancelOrder(id).then(() => {
            util.toast('已取消', 'success');
            this.loadList(true);
          }).catch(() => {});
        }
      }
    });
  },

  /**
   * 去支付（简化：跳订单详情）
   */
  onPay(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/order/detail/detail?id=' + id });
  },

  /**
   * 查看详情
   */
  onDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/order/detail/detail?id=' + id });
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadList(false);
    }
  },

  onPullDownRefresh() {
    this.loadList(true);
    wx.stopPullDownRefresh();
  }
});
