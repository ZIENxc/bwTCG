const { request } = require('../../../utils/request.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    activityId: null,
    activity: null,
    activityTime: '',
    prizes: [],
    winners: [],
    eligibility: {
      enrolled: false,
      eligible: false,
      requiredMatchCount: 0,
      currentMatchCount: 0,
      registered: false,
      lotteryDrawn: false,
      prizeName: null,
      message: '加载中...'
    },
    progressPercent: 0,
    statusClass: 'info',
    canRegister: false,
    registerBtnText: '确认参与抽奖',
    isRegistering: false,
    isCanceling: false
  },

  onLoad(options) {
    const activityId = options.activityId;
    if (!activityId) {
      wx.showToast({ title: '参数错误', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }

    // 后端使用 19 位 Long ID，必须以字符串传递，避免 JavaScript Number 精度丢失。
    this.setData({ activityId });
    this.loadActivity();
    this.loadPrizes();
  },

  onShow() {
    if (this.data.activityId) {
      this.loadEligibility();
    }
  },

  async loadActivity() {
    try {
      const res = await request({
        url: `/api/activity/detail/${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200 && res.data) {
        const activity = res.data;
        this.setData({
          activity,
          activityTime: util.formatTime(activity.drawTime || activity.startTime)
        });
      }
    } catch (error) {
      console.error('加载活动信息失败:', error);
    }
  },

  async loadPrizes() {
    try {
      const res = await request({
        url: `/api/lottery/prizes?activityId=${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200) {
        this.setData({ prizes: res.data || [] });
      }
    } catch (error) {
      console.error('加载奖品失败:', error);
    }
  },

  async loadEligibility() {
    try {
      const res = await request({
        url: `/api/lottery/eligibility?activityId=${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200 && res.data) {
        this.applyEligibility(res.data);
        if (res.data.lotteryDrawn) {
          this.loadWinners();
        }
      }
    } catch (error) {
      console.error('加载抽奖资格失败:', error);
    }
  },

  applyEligibility(eligibility) {
    const required = eligibility.requiredMatchCount || 0;
    const current = eligibility.currentMatchCount || 0;
    const progressPercent = required > 0
      ? Math.min(100, Math.round((current / required) * 100))
      : (eligibility.enrolled ? 100 : 0);

    let statusClass = 'info';
    if (!eligibility.enrolled || !eligibility.eligible) {
      statusClass = 'warning';
    } else if (eligibility.lotteryDrawn) {
      statusClass = 'disable';
    } else if (eligibility.registered || eligibility.prizeName) {
      statusClass = 'success';
    }

    const canRegister = eligibility.enrolled
      && eligibility.eligible
      && !eligibility.registered
      && !eligibility.lotteryDrawn;
    let registerBtnText = '确认参与抽奖';
    if (!eligibility.enrolled) {
      registerBtnText = '请先报名活动';
    } else if (!eligibility.eligible) {
      registerBtnText = '参与条件未达成';
    } else if (eligibility.lotteryDrawn) {
      registerBtnText = '本期抽奖已结束';
    } else if (eligibility.registered) {
      registerBtnText = '已加入候选名单';
    }

    this.setData({ eligibility, progressPercent, statusClass, canRegister, registerBtnText });
  },

  async handleRegister() {
    if (!this.data.canRegister || this.data.isRegistering) {
      wx.showToast({ title: this.data.registerBtnText, icon: 'none' });
      return;
    }

    this.setData({ isRegistering: true });
    try {
      const res = await request({
        url: `/api/lottery/register?activityId=${this.data.activityId}`,
        method: 'POST'
      });
      if (res.code === 200) {
        if (res.data) {
          this.applyEligibility(res.data);
        } else {
          await this.loadEligibility();
        }
        wx.showToast({ title: '报名成功', icon: 'success' });
      } else {
        wx.showToast({ title: res.message || '报名失败', icon: 'none' });
      }
    } catch (error) {
      console.error('报名失败:', error);
      wx.showToast({ title: error.message || '网络错误', icon: 'none' });
    } finally {
      this.setData({ isRegistering: false });
    }
  },

  handleCancel() {
    if (this.data.isCanceling) return;
    wx.showModal({
      title: '取消报名',
      content: '确认退出本次抽选吗？',
      confirmText: '确认取消',
      success: async (modal) => {
        if (!modal.confirm) return;
        this.setData({ isCanceling: true });
        try {
          const res = await request({
            url: `/api/lottery/cancel?activityId=${this.data.activityId}`,
            method: 'POST'
          });
          if (res.data) this.applyEligibility(res.data);
          wx.showToast({ title: '已取消报名', icon: 'success' });
        } catch (error) {
          console.error('取消报名失败:', error);
        } finally {
          this.setData({ isCanceling: false });
        }
      }
    });
  },

  async loadWinners() {
    try {
      const res = await request({
        url: `/api/lottery/winners?activityId=${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200) {
        this.setData({ winners: res.data || [] });
      }
    } catch (error) {
      console.error('加载中奖名单失败:', error);
    }
  },

  handleClaim() {
    wx.navigateTo({ url: '/pages/activity/my-prizes/my-prizes' });
  },

  goWinners() {
    wx.pageScrollTo({ selector: '.winners-section', duration: 300 });
  }
});
