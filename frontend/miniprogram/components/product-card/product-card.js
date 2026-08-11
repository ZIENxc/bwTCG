/**
 * product-card.js
 * 商品卡片组件：展示商品摘要，点击跳转详情
 */
Component({
  data: {
    navigating: false
  },

  properties: {
    // 商品数据对象
    item: {
      type: Object,
      value: {}
    }
  },

  methods: {
    /**
     * 点击卡片跳转商品详情
     */
    onTap() {
      const id = this.data.item.id;
      if (!id || this.data.navigating) {
        return;
      }
      this.setData({ navigating: true });
      wx.navigateTo({
        url: '/pages/product/detail/detail?id=' + id,
        success: () => {
          setTimeout(() => this.setData({ navigating: false }), 400);
        },
        fail: () => {
          this.setData({ navigating: false });
        }
      });
    }
  }
});
