/**
 * checkin.js
 * 签到页：展示报名二维码、获取位置进行签到
 */
const app = getApp();
const activityApi = require('../../../api/activity.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    activityId: '',
    // 签到码（用于生成二维码展示，被商户扫描）
    checkinCode: '',
    // 二维码图片地址（后端生成）
    qrCodeUrl: '',
    // 签到状态：0未签到 1已签到
    checkinStatus: 0,
    submitting: false,
    locationText: '',
    checkInPoints: 0,
    loading: true,
    loadError: false
  },

  onLoad(options) {
    this.setData({
      activityId: options.id || '',
      // 模拟生成签到码（实际由后端返回）
      checkinCode: 'TCG-' + (options.id || '') + '-' + Date.now()
    });
    this.loadCheckinInfo();
  },

  /**
   * 加载签到信息（二维码、状态）
   * 复用活动详情接口中的签到相关字段
   */
  loadCheckinInfo() {
    if (!this.data.activityId) {
      this.setData({ loading: false, loadError: true });
      return;
    }
    this.setData({ loading: true, loadError: false });
    return activityApi.getActivityDetail(this.data.activityId).then((res) => {
      const data = res.data || {};
      this.setData({
        qrCodeUrl: data.qrCodeUrl || '',
        checkinStatus: data.checkinStatus || 0,
        checkInPoints: Number(data.checkInPoints || 0)
      });
    }).catch(() => {
      this.setData({ loadError: true });
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  /**
   * 位置签到：获取定位并提交校验
   */
  onLocationCheckin() {
    if (!app.checkLogin()) {
      return;
    }
    if (this.data.submitting) {
      return;
    }
    this.setData({ submitting: true });

    // 先获取授权与定位
    wx.getLocation({
      type: 'gcj02',
      success: (locRes) => {
        const { longitude, latitude } = locRes;
        this.setData({
          locationText: longitude.toFixed(4) + ', ' + latitude.toFixed(4)
        });
        // 提交签到校验
        activityApi.checkin({
          activityId: this.data.activityId,
          longitude: longitude,
          latitude: latitude
        }).then((res) => {
          this.setData({ checkinStatus: 1 });
          util.toast('签到成功', 'success');
        }).catch(() => {}).finally(() => {
          this.setData({ submitting: false });
        });
      },
      fail: (error) => {
        if (error && String(error.errMsg).indexOf('auth deny') > -1) {
          wx.showModal({
            title: '需要位置权限',
            content: '现场签到需要获取当前位置，请在设置中允许使用位置信息。',
            confirmText: '去设置',
            success: (result) => {
              if (result.confirm) wx.openSetting();
            }
          });
        } else {
          util.toast('定位失败，请到开阔处重试');
        }
        this.setData({ submitting: false });
      }
    });
  },

  /**
   * 长按二维码保存到相册
   */
  onSaveQrCode() {
    if (!this.data.qrCodeUrl) {
      return;
    }
    wx.saveImageToPhotosAlbum({
      filePath: this.data.qrCodeUrl,
      success: () => util.toast('已保存', 'success'),
      fail: () => util.toast('保存失败')
    });
  },

  onRetry() {
    this.loadCheckinInfo();
  }
});
