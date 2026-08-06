/**
 * activity-card.js
 * 活动卡片组件：展示活动摘要信息，点击跳转详情
 */
const util = require('../../utils/util.js');

Component({
  properties: {
    // 活动数据对象
    item: {
      type: Object,
      value: {}
    }
  },

  data: {
    // 格式化后的展示字段
    startTimeText: '',
    distanceText: ''
  },

  observers: {
    'item': function (item) {
      if (!item) {
        return;
      }
      this.setData({
        startTimeText: util.formatTime(item.startTime, 'MM-DD HH:mm'),
        distanceText: util.formatDistance(item.distance)
      });
    }
  },

  methods: {
    /**
     * 点击卡片，跳转活动详情
     */
    onTap() {
      const id = this.data.item.id;
      if (!id) {
        return;
      }
      wx.navigateTo({
        url: '/pages/activity/detail/detail?id=' + id
      });
    }
  }
});
