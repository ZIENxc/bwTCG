/**
 * cart.js
 * 购物车页：列表、数量增减、删除、全选、结算
 */
const app = getApp();
const cartApi = require('../../api/cart.js');
const util = require('../../utils/util.js');

Page({
  data: {
    list: [],
    // 全选状态
    allChecked: false,
    // 合计金额（分）
    totalCents: 0,
    // 选中数量
    checkedCount: 0,
    totalText: '0.00',
    loading: false,
    // 编辑模式
    editMode: false
  },

  onShow() {
    this.syncTabBar();
    if (!app.checkLogin()) {
      return;
    }
    this.loadCart();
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
   * 加载购物车
   */
  loadCart() {
    this.setData({ loading: true });
    cartApi.getCartList().then((res) => {
      const list = (res.data || []).map((item) => {
        return Object.assign({}, item, {
          priceText: util.formatPrice(item.price),
          checked: false
        });
      });
      this.setData({ list: list });
      this.recalc();
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 勾选/取消勾选
   */
  onToggleCheck(e) {
    const index = e.currentTarget.dataset.index;
    const list = this.data.list;
    list[index].checked = !list[index].checked;
    this.setData({ list: list });
    this.recalc();
  },

  /**
   * 全选/取消全选
   */
  onToggleAll() {
    const allChecked = !this.data.allChecked;
    const list = this.data.list.map((item) => {
      item.checked = allChecked;
      return item;
    });
    this.setData({ list: list, allChecked: allChecked });
    this.recalc();
  },

  /**
   * 数量减少
   */
  onMinus(e) {
    const index = e.currentTarget.dataset.index;
    const item = this.data.list[index];
    if (item.quantity <= 1) {
      return;
    }
    this.updateQuantity(item.id, item.quantity - 1, index);
  },

  /**
   * 数量增加
   */
  onPlus(e) {
    const index = e.currentTarget.dataset.index;
    const item = this.data.list[index];
    this.updateQuantity(item.id, item.quantity + 1, index);
  },

  /**
   * 调用接口更新数量
   */
  updateQuantity(id, quantity, index) {
    cartApi.updateCart({ id: id, quantity: quantity }).then(() => {
      const list = this.data.list;
      list[index].quantity = quantity;
      this.setData({ list: list });
      this.recalc();
    }).catch(() => {});
  },

  /**
   * 删除购物车项
   */
  onDelete(e) {
    const index = e.currentTarget.dataset.index;
    const item = this.data.list[index];
    wx.showModal({
      title: '提示',
      content: '确认删除该商品？',
      confirmColor: '#e6a23c',
      success: (res) => {
        if (res.confirm) {
          cartApi.deleteCart(item.id).then(() => {
            const list = this.data.list;
            list.splice(index, 1);
            this.setData({ list: list });
            this.recalc();
            util.toast('已删除', 'success');
          }).catch(() => {});
        }
      }
    });
  },

  /**
   * 切换编辑模式（批量删除）
   */
  onToggleEdit() {
    this.setData({ editMode: !this.data.editMode });
  },

  /**
   * 批量删除选中项
   */
  onBatchDelete() {
    const ids = this.data.list.filter((i) => i.checked).map((i) => i.id);
    if (!ids.length) {
      util.toast('请选择商品');
      return;
    }
    wx.showModal({
      title: '提示',
      content: '确认删除选中商品？',
      confirmColor: '#e6a23c',
      success: (res) => {
        if (!res.confirm) {
          return;
        }
        // 串行删除
        const tasks = ids.map((id) => cartApi.deleteCart(id));
        Promise.all(tasks).then(() => {
          const list = this.data.list.filter((i) => !i.checked);
          this.setData({ list: list, editMode: false });
          this.recalc();
          util.toast('已删除', 'success');
        }).catch(() => {});
      }
    });
  },

  /**
   * 重新计算合计与全选状态
   */
  recalc() {
    let totalCents = 0;
    let checkedCount = 0;
    this.data.list.forEach((item) => {
      if (item.checked) {
        totalCents += item.price * item.quantity;
        checkedCount++;
      }
    });
    const allChecked = this.data.list.length > 0 && checkedCount === this.data.list.length;
    this.setData({
      totalCents: totalCents,
      totalText: util.formatPrice(totalCents),
      checkedCount: checkedCount,
      allChecked: allChecked
    });
  },

  /**
   * 去结算
   */
  onCheckout() {
    const selected = this.data.list.filter((i) => i.checked);
    if (!selected.length) {
      util.toast('请选择商品');
      return;
    }
    if (!app.checkLogin()) {
      return;
    }
    const items = selected.map((i) => {
      return {
        productId: i.productId,
        specId: i.specId,
        cartId: i.id,
        quantity: i.quantity,
        name: i.name,
        coverUrl: i.coverUrl,
        price: i.price,
        specText: i.specText,
        supportExpress: i.supportExpress !== 0,
        supportPickup: i.supportPickup !== 0,
        pointsPaymentMode: i.pointsPaymentMode || 0,
        maxPointsPerItem: i.maxPointsPerItem || 0
      };
    });
    wx.setStorageSync('confirm_items', items);
    wx.navigateTo({ url: '/pages/order/confirm/confirm?from=cart' });
  }
});
