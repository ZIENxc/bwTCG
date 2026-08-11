// 活动抽奖报名页面
const { request } = require('../../../utils/request.js');

Page({
  data: {
    activityId: null,
    activity: null,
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
    registerBtnText: '立即报名',
    isRegistering: false
  },

  onLoad(options) {
    const activityId = options.activityId;
    if (activityId) {
      // 后端使用 19 位 Long ID，必须以字符串传递，避免 JavaScript Number 精度丢失。
      this.setData({ activityId });
      this.loadActivity();
      this.loadPrizes();
      this.loadEligibility();
    } else {
      wx.showToast({ title: '参数错误', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
    }
  },

  onShow() {
    if (this.data.activityId) {
      this.loadEligibility();
      if (this.data.eligibility.lotteryDrawn) {
        this.loadWinners();
      }
    }
  },

  // 加载活动信息
  async loadActivity() {
    try {
      const res = await request({
        url: `/api/activity/detail/${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200 && res.data) {
        this.setData({ activity: res.data });
      }
    } catch (error) {
      console.error('加载活动信息失败:', error);
    }
  },

  // 加载奖品列表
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

  // 加载达标状态
  async loadEligibility() {
    try {
      const res = await request({
        url: `/api/lottery/eligibility?activityId=${this.data.activityId}`,
        method: 'GET'
      });
      if (res.code === 200 && res.data) {
        const eligibility = res.data;
        
        // 进度百分比
        const required = eligibility.requiredMatchCount || 0;
        const current = eligibility.currentMatchCount || 0;
        let percent = 0;
        if (required > 0) {
          percent = Math.min(100, Math.round((current / required) * 100));
        } else if (eligibility.enrolled) {
          percent = 100;
        }

        // 状态样式
        let statusClass = 'info';
        if (!eligibility.enrolled) {
          statusClass = 'warning';
        } else if (eligibility.registered) {
          statusClass = 'success';
        } else if (eligibility.lotteryDrawn) {
          statusClass = eligibility.prizeName ? 'success' : 'disable';
        } else if (eligibility.eligible) {
          statusClass = 'success';
        } else {
          statusClass = 'warning';
        }

        // 是否可报名
        const canRegister = eligibility.enrolled && eligibility.eligible && !eligibility.registered && !eligibility.lotteryDrawn;
        let registerBtnText = '立即报名';
        if (!eligibility.enrolled) {
          registerBtnText = '请先报名活动';
        } else if (!eligibility.eligible) {
          registerBtnText = '场次未达标';
        } else if (eligibility.registered) {
          registerBtnText = '已报名';
        } else if (eligibility.lotteryDrawn) {
          registerBtnText = '活动已开奖';
        }

        this.setData({
          eligibility,
          progressPercent: percent,
          statusClass,
          canRegister,
          registerBtnText
        });

        // 如果已开奖，加载中奖名单
        if (eligibility.lotteryDrawn && this.data.winners.length === 0) {
          this.loadWinners();
        }
      }
    } catch (error) {
      console.error('加载达标状态失败:', error);
    }
  },

  // 用户报名
  async handleRegister() {
    if (!this.data.canRegister || this.data.isRegistering) {
      wx.showToast({
        title: this.data.registerBtnText,
        icon: 'none'
      });
      return;
    }

    this.setData({ isRegistering: true });

    try {
      const res = await request({
        url: `/api/lottery/register?activityId=${this.data.activityId}`,
        method: 'POST'
      });

      if (res.code === 200) {
        wx.showToast({
          title: '报名成功',
          icon: 'success'
        });
        setTimeout(() => {
          this.loadEligibility();
        }, 1500);
      } else {
        wx.showToast({
          title: res.message || '报名失败',
          icon: 'none'
        });
      }
    } catch (error) {
      console.error('报名失败:', error);
      wx.showToast({
        title: error.message || '网络错误',
        icon: 'none'
      });
    } finally {
      this.setData({ isRegistering: false });
    }
  },

  // 加载中奖名单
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

  // 去领取奖品
  handleClaim() {
    wx.navigateTo({
      url: '/pages/activity/my-prizes/my-prizes'
    });
  },

  // 查看完整中奖名单
  goWinners() {
    wx.pageScrollTo({ selector: '.winners-section', duration: 300 });
  }
});
