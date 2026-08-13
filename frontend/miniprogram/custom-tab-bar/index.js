const TAB_ROUTES = [
  'pages/index/index',
  'pages/activity/list/list',
  'pages/cart/cart',
  'pages/profile/profile'
];

Component({
  data: {
    selected: 0,
    switching: false,
    tabs: [
      { text: '首页', path: '/pages/index/index', icon: '/images/icons/nav-home.png' },
      { text: '活动', path: '/pages/activity/list/list', icon: '/images/icons/nav-activity.png' },
      { text: '购物车', path: '/pages/cart/cart', icon: '/images/icons/nav-cart.png' },
      { text: '我的', path: '/pages/profile/profile', icon: '/images/icons/nav-profile.png' }
    ]
  },

  lifetimes: {
    attached() {
      this.syncSelected();
    }
  },

  pageLifetimes: {
    show() {
      this.syncSelected();
    }
  },

  methods: {
    syncSelected() {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const selected = currentPage ? TAB_ROUTES.indexOf(currentPage.route) : -1;
      if (selected >= 0) {
        this.setData({ selected: selected, switching: false });
      }
    },

    onSwitch(e) {
      const index = Number(e.currentTarget.dataset.index);
      if (index === this.data.selected || this.data.switching) {
        return;
      }
      this.setData({ switching: true });
      wx.switchTab({
        url: this.data.tabs[index].path,
        complete: () => {
          this.setData({ switching: false });
        }
      });
    }
  }
});
