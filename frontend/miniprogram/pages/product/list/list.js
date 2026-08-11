/**
 * list.js
 * 商品列表页：分类筛选、搜索、分页
 */
const productApi = require('../../../api/product.js');
const util = require('../../../utils/util.js');

const PAGE_SIZE = 12;

Page({
  data: {
    list: [],
    page: 1,
    hasMore: true,
    loading: false,
    keyword: '',
    // 分类筛选
    categoryId: '',
    categories: [
      { id: '', name: '全部' },
      { id: '1', name: '单卡' },
      { id: '2', name: '卡组' },
      { id: '3', name: '配件' },
      { id: '4', name: '周边' }
    ],
    // 排序
    sort: ''
  },

  goPointsMall() {
    const app = getApp();
    if (!app.checkLogin()) return;
    wx.navigateTo({ url: '/pages/exchange/list/list' });
  },

  onLoad(options) {
    if (options.keyword) {
      this.setData({ keyword: options.keyword });
    }
    this.loadList(true);
  },

  onShow() {
    this.syncTabBar();
  },

  syncTabBar() {
    if (typeof this.getTabBar !== 'function') {
      return;
    }
    const tabBar = this.getTabBar();
    if (tabBar) {
      tabBar.setData({ selected: 2, switching: false });
    }
  },

  /**
   * 加载商品列表
   */
  loadList(reset = false) {
    if (this.data.loading) {
      return;
    }
    const page = reset ? 1 : this.data.page;
    this.setData({ loading: true });

    const params = {
      page: page,
      size: PAGE_SIZE,
      keyword: this.data.keyword,
      categoryId: this.data.categoryId,
      sort: this.data.sort
    };

    productApi.getProductList(params).then((res) => {
      const data = res.data || {};
      const records = data.records || data.list || [];
      const newList = records.map((item) => {
        return Object.assign({}, item, {
          priceText: util.formatPrice(item.basePrice)
        });
      });
      this.setData({
        list: reset ? newList : this.data.list.concat(newList),
        page: page + 1,
        hasMore: newList.length >= PAGE_SIZE
      });
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  /**
   * 确认搜索
   */
  onSearchConfirm() {
    this.loadList(true);
  },

  /**
   * 选择分类
   */
  onCategoryTap(e) {
    const id = e.currentTarget.dataset.id;
    if (id === this.data.categoryId) {
      return;
    }
    this.setData({ categoryId: id });
    this.loadList(true);
  },

  /**
   * 切换排序
   */
  onSortChange(e) {
    const sort = e.currentTarget.dataset.sort;
    if (sort === this.data.sort) {
      return;
    }
    this.setData({ sort: sort });
    this.loadList(true);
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
