/**
 * enrollment.js
 * 报名确认页：填写报名信息并支付
 */
const app = getApp();
const activityApi = require('../../../api/activity.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    activityId: '',
    detail: null,
    // 报名表单
    form: {
      realName: '',
      phone: ''
    },
    feeText: '0.00',
    submitting: false,
    loading: true,
    loadError: false
  },

  onLoad(options) {
    this.setData({ activityId: options.id || '' });
    this.loadDetail();
  },

  /**
   * 加载活动信息（用于展示费用等）
   */
  loadDetail() {
    if (!this.data.activityId) {
      this.setData({ loading: false, loadError: true });
      return;
    }
    this.setData({ loading: true, loadError: false });
    return activityApi.getActivityDetail(this.data.activityId).then((res) => {
      const detail = res.data || {};
      detail.coverUrl = detail.coverImage;
      detail.location = detail.address;
      this.setData({
        detail: detail,
        feeText: detail.feeCents ? util.formatPrice(detail.feeCents) : '0.00',
        'form.realName': (app.globalData.userInfo && app.globalData.userInfo.nickname) || ''
      });
    }).catch(() => {
      this.setData({ loadError: true });
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 输入姓名
   */
  onNameInput(e) {
    this.setData({ 'form.realName': e.detail.value });
  },

  /**
   * 输入手机号
   */
  onPhoneInput(e) {
    this.setData({ 'form.phone': e.detail.value });
  },

  /**
   * 提交报名
   */
  onSubmit() {
    const { realName, phone } = this.data.form;
    if (!realName || !realName.trim()) {
      util.toast('请输入姓名');
      return;
    }
    if (!/^1\d{10}$/.test(phone)) {
      util.toast('请输入正确手机号');
      return;
    }
    if (this.data.submitting) {
      return;
    }
    this.setData({ submitting: true });

    const payload = {
      activityId: this.data.activityId,
      realName: realName.trim(),
      phone: phone
    };

    activityApi.createEnrollment(payload).then((res) => {
      const data = res.data || {};
      // 若返回支付参数则拉起支付
      if (data.payParams) {
        this.invokeWxPay(data.payParams, data.enrollmentId);
      } else if (data.paymentStatus === 0) {
        util.toast(data.message || '支付功能未配置，请稍后重试');
      } else {
        util.toast('报名成功', 'success');
        setTimeout(() => wx.navigateBack(), 1000);
      }
    }).catch(() => {}).finally(() => {
      this.setData({ submitting: false });
    });
  },

  /**
   * 拉起微信支付
   */
  invokeWxPay(payParams, enrollmentId) {
    wx.requestPayment({
      timeStamp: payParams.timeStamp,
      nonceStr: payParams.nonceStr,
      package: payParams.package,
      signType: payParams.signType || 'MD5',
      paySign: payParams.paySign,
      success: () => {
        util.toast('支付已提交，正在确认');
        this.waitForPayment(enrollmentId, 6);
      },
      fail: () => {
        util.toast('支付已取消');
      }
    });
  },

  waitForPayment(enrollmentId, attempts) {
    if (attempts <= 0) {
      util.toast('支付结果确认中，请稍后在活动详情查看');
      return;
    }
    setTimeout(() => {
      activityApi.getEnrollmentStatus(this.data.activityId).then((res) => {
        const data = res.data || {};
        if (Number(data.paymentStatus) === 1 && Number(data.enrollmentStatus) !== 0) {
          util.toast('报名成功', 'success');
          setTimeout(() => wx.navigateBack(), 800);
          return;
        }
        this.waitForPayment(enrollmentId, attempts - 1);
      }).catch(() => this.waitForPayment(enrollmentId, attempts - 1));
    }, 1000);
  },

  onRetry() {
    this.loadDetail();
  }
});
