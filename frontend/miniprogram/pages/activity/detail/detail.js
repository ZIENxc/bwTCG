/**
 * detail.js
 * 活动详情页：完整信息展示、报名按钮
 */
const app = getApp();
const activityApi = require('../../../api/activity.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    id: '',
    detail: null,
    loading: true,
    // 格式化展示字段
    startText: '',
    endText: '',
    feeText: '',
    statusText: '',
    canEnroll: false,
    canceling: false
  },

  onLoad(options) {
    this.setData({ id: options.id || '' });
  },

  onShow() {
    this.loadDetail();
  },

  /**
   * 加载活动详情
   */
  loadDetail() {
    if (!this.data.id) {
      return;
    }
    this.setData({ loading: true });
    activityApi.getActivityDetail(this.data.id).then(async (res) => {
      const detail = res.data || {};
      if (detail.type === 1 && app.globalData.userInfo) {
        const statusRes = await activityApi.getEnrollmentStatus(this.data.id);
        detail.enrolled = !!(statusRes.data && statusRes.data.enrolled);
      }
      detail.coverUrl = detail.coverImage;
      detail.location = detail.address;
      this.setData({
        detail: detail,
        startText: util.formatTime(detail.startTime),
        endText: util.formatTime(detail.endTime),
        feeText: detail.feeCents ? util.formatPrice(detail.feeCents) : '0.00',
        statusText: Number(detail.lotteryDrawn || 0) === 1 ? '已开奖' : this.getStatusText(detail.status),
        canEnroll: Number(detail.lotteryDrawn || 0) !== 1
          && detail.status === 1
          && (detail.type === 2 || !detail.enrolled)
      });
    }).catch(() => {}).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 状态文案
   */
  getStatusText(status) {
    const map = { 0: '已取消', 1: '报名中', 2: '进行中', 3: '已结束' };
    return map[status] || '报名中';
  },

  /**
   * 点击报名
   */
  onEnroll() {
    if (!app.checkLogin()) {
      return;
    }
    if (this.data.detail.type === 2) {
      wx.navigateTo({
        url: '/pages/activity/lottery/lottery?activityId=' + this.data.id
      });
      return;
    }
    if (this.data.detail.enrolled) {
      util.toast('您已报名该活动');
      return;
    }
    wx.navigateTo({
      url: '/pages/activity/enrollment/enrollment?id=' + this.data.id
    });
  },

  onCancelEnrollment() {
    if (this.data.canceling) return;
    wx.showModal({
      title: '取消报名',
      content: '确认取消本次赛事报名吗？',
      confirmText: '确认取消',
      success: (modal) => {
        if (!modal.confirm) return;
        this.setData({ canceling: true });
        activityApi.cancelEnrollment(this.data.id).then(() => {
          util.toast('已取消报名', 'success');
          this.loadDetail();
        }).catch(() => {}).finally(() => this.setData({ canceling: false }));
      }
    });
  },

  /**
   * 查看排行榜
   */
  onRanking() {
    wx.navigateTo({
      url: '/pages/activity/ranking/ranking?activityId=' + this.data.id
    });
  },

  /**
   * 去签到
   */
  onCheckin() {
    if (!app.checkLogin()) {
      return;
    }
    wx.navigateTo({
      url: '/pages/activity/checkin/checkin?id=' + this.data.id
    });
  },

  /**
   * 预览图片
   */
  onPreviewImage(e) {
    const url = e.currentTarget.dataset.url;
    wx.previewImage({ urls: [url] });
  },

  onPullDownRefresh() {
    this.loadDetail();
    wx.stopPullDownRefresh();
  }
});
