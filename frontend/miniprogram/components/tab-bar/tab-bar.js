/**
 * tab-bar.js
 * 自定义底部导航栏组件（可选）
 * 当原生 tabBar 无法满足需求时可在页面中引入使用
 */
Component({
  properties: {
    // 当前选中的索引
    current: {
      type: Number,
      value: 0
    }
  },

  data: {
    // 导航项配置（文本式导航，无图标资源）
    tabs: [
      { text: '首页', path: '/pages/index/index', icon: '/images/icons/nav-home.png' },
      { text: '活动', path: '/pages/activity/list/list', icon: '/images/icons/nav-activity.png' },
      { text: '购物车', path: '/pages/cart/cart', icon: '/images/icons/nav-cart.png' },
      { text: '我的', path: '/pages/profile/profile', icon: '/images/icons/nav-profile.png' }
    ]
  },

  methods: {
    /**
     * 切换 tab
     */
    onSwitch(e) {
      const index = e.currentTarget.dataset.index;
      const tab = this.data.tabs[index];
      if (index === this.data.current) {
        return;
      }
      wx.switchTab({ url: tab.path });
    }
  }
});
