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
    endTimeText: '',
    distanceText: '',
    navigating: false
  },

  observers: {
    'item': function (item) {
      if (!item) {
        return;
      }
      this.setData({
        startTimeText: util.formatTime(
          item.enrollStartTime || item.startTime,
          'YYYY-MM-DD HH:mm'
        ),
        endTimeText: util.formatTime(
          item.enrollEndTime || item.drawTime || item.endTime,
          'YYYY-MM-DD HH:mm'
        ),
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
      if (!id || this.data.navigating) {
        return;
      }
      this.setData({ navigating: true });
      wx.navigateTo({
        url: '/pages/activity/detail/detail?id=' + id,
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
