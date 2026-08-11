const TAB_ROUTES = [
  'pages/index/index',
  'pages/activity/list/list',
  'pages/product/list/list',
  'pages/profile/profile'
];

Component({
  data: {
    selected: 0,
    switching: false,
    tabs: [
      { text: '首页', path: '/pages/index/index' },
      { text: '活动', path: '/pages/activity/list/list' },
      { text: '商城', path: '/pages/product/list/list' },
      { text: '我的', path: '/pages/profile/profile' }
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
