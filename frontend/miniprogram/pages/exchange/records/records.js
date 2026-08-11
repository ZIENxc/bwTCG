const exchangeApi = require('../../../api/exchange.js');
const util = require('../../../utils/util.js');

const PAGE_SIZE = 10;

Page({
  data: {
    tabs: [{ value: '', label: '全部' }, { value: 1, label: '待发货' }, { value: 2, label: '已发货' }, { value: 3, label: '已完成' }],
    status: '', list: [], page: 1, loading: false, hasMore: true
  },

  onLoad() { this.loadList(true); },

  changeStatus(e) {
    const status = e.currentTarget.dataset.status;
    if (status === this.data.status) return;
    this.setData({ status });
    this.loadList(true);
  },

  loadList(reset) {
    if (this.data.loading) return;
    const page = reset ? 1 : this.data.page;
    const params = { page, size: PAGE_SIZE };
    if (this.data.status !== '') params.status = this.data.status;
    this.setData({ loading: true });
    exchangeApi.getOrders(params).then((res) => {
      const records = (res.data && res.data.records) || [];
      this.setData({ list: reset ? records : this.data.list.concat(records), page: page + 1, hasMore: records.length >= PAGE_SIZE });
    }).catch(() => {}).finally(() => this.setData({ loading: false }));
  },

  confirmReceipt(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({ title: '确认收货', content: '确认已经收到该积分兑换商品？', confirmColor: '#f2bd5b', success: (res) => {
      if (!res.confirm) return;
      exchangeApi.confirmOrder(id).then(() => { util.toast('确认成功', 'success'); this.loadList(true); }).catch(() => {});
    }});
  },

  statusText(status) {
    return ({ 0: '已取消', 1: '待发货', 2: '已发货', 3: '已完成' })[status] || '未知';
  },

  onReachBottom() { if (this.data.hasMore) this.loadList(false); },
  onPullDownRefresh() { this.loadList(true); wx.stopPullDownRefresh(); }
});
