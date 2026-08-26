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
    enrollStartText: '',
    enrollEndText: '',
    feeText: '',
    formatText: '',
    capacityText: '',
    statusText: '',
    statusType: 'enrolling',
    canEnroll: false,
    canceling: false,
    primaryActionText: '立即报名',
    primaryDisabled: true,
    loadError: false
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
      this.setData({ loading: false });
      return;
    }
    this.setData({ loading: true, loadError: false });
    return activityApi.getActivityDetail(this.data.id).then(async (res) => {
      const detail = res.data || {};
      if (detail.type === 1 && app.globalData.userInfo) {
        try {
          const statusRes = await activityApi.getEnrollmentStatus(this.data.id);
          const enrollmentStatus = statusRes.data || {};
          detail.enrolled = !!(enrollmentStatus.enrolled
            && Number(enrollmentStatus.paymentStatus) === 1);
          detail.paymentPending = !!(enrollmentStatus.enrolled
            && Number(enrollmentStatus.paymentStatus) === 0
            && Number(enrollmentStatus.enrollmentStatus) !== 0);
        } catch (e) {
          detail.enrolled = false;
        }
      }
      detail.coverUrl = detail.coverImage;
      detail.location = detail.address;
      const lotteryDrawn = Number(detail.lotteryDrawn || 0) === 1;
      const canEnroll = !lotteryDrawn && Number(detail.status) === 1
        && (Number(detail.type) === 2 || !detail.enrolled);
      const action = this.getPrimaryAction(detail, canEnroll, lotteryDrawn);
      this.setData({
        detail: detail,
        startText: util.formatTime(detail.drawTime || detail.startTime, 'YYYY-MM-DD HH:mm'),
        endText: util.formatTime(detail.endTime, 'YYYY-MM-DD HH:mm'),
        enrollStartText: util.formatTime(detail.enrollStartTime, 'YYYY-MM-DD HH:mm'),
        enrollEndText: util.formatTime(detail.enrollEndTime, 'YYYY-MM-DD HH:mm'),
        feeText: detail.feeCents ? util.formatPrice(detail.feeCents) : '0.00',
        formatText: Number(detail.type) === 2 ? '抽选活动' : this.getFormatText(detail.format),
        capacityText: Number(detail.maxParticipants || 0) > 0
          ? (Number(detail.currentParticipants || 0) + '/' + detail.maxParticipants)
          : (Number(detail.currentParticipants || 0) + '/不限'),
        statusText: lotteryDrawn ? '已开奖' : this.getStatusText(detail.status),
        statusType: lotteryDrawn ? 'ended' : this.getStatusType(detail.status),
        canEnroll: canEnroll,
        primaryActionText: action.text,
        primaryDisabled: action.disabled
      });
    }).catch(() => {
      this.setData({ detail: null, loadError: true });
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  getFormatText(format) {
    return ({ 1: '瑞士制', 2: '淘汰赛', 3: '混合赛制' })[Number(format)] || '赛事活动';
  },

  /**
   * 状态文案
   */
  getStatusText(status) {
    const map = { 0: '已取消', 1: '报名中', 2: '进行中', 3: '已结束' };
    return map[status] || '报名中';
  },

  getStatusType(status) {
    return ({ 0: 'canceled', 1: 'enrolling', 2: 'ongoing', 3: 'ended' })[Number(status)] || 'enrolling';
  },

  getPrimaryAction(detail, canEnroll, lotteryDrawn) {
    if (Number(detail.type) === 2) {
      if (lotteryDrawn) return { text: '查看开奖结果', disabled: false };
      return canEnroll
        ? { text: '参与抽选', disabled: false }
        : { text: '暂不可参与', disabled: true };
    }
    if (detail.paymentPending) return { text: '继续支付', disabled: false };
    if (detail.enrolled) return { text: '已加入报名', disabled: true };
    if (canEnroll) return { text: '立即报名', disabled: false };
    const textMap = { 0: '活动已取消', 2: '活动进行中', 3: '活动已结束' };
    return { text: textMap[Number(detail.status)] || '报名已截止', disabled: true };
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
      title: '申请退款',
      content: '确认申请本次赛事报名退款吗？',
      confirmText: '确认退款',
      success: (modal) => {
        if (!modal.confirm) return;
        this.setData({ canceling: true });
        activityApi.refundEnrollment(this.data.id).then(() => {
          util.toast('退款申请已提交', 'success');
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
    if (!url) return;
    wx.previewImage({ urls: [url] });
  },

  onPullDownRefresh() {
    const request = this.loadDetail();
    if (request && typeof request.finally === 'function') {
      request.finally(() => wx.stopPullDownRefresh());
    } else {
      wx.stopPullDownRefresh();
    }
  },

  onRetry() {
    this.loadDetail();
  }
});
