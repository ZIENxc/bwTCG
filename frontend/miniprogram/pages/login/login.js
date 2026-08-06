/**
 * login.js
 * 登录授权页：wx.login 获取 code，调用后端换取 token
 */
const app = getApp();
const userApi = require('../../api/user.js');
const util = require('../../utils/util.js');

Page({
  data: {
    // 是否登录中
    loading: false,
    // 协议勾选
    agreed: false
  },

  /**
   * 勾选协议
   */
  onAgreeChange(e) {
    this.setData({ agreed: e.detail.value.length > 0 });
  },

  /**
   * 微信一键登录
   * 流程：wx.login -> code -> 后端换 token
   */
  onWxLogin() {
    if (!this.data.agreed) {
      util.toast('请先阅读并同意用户协议');
      return;
    }
    if (this.data.loading) {
      return;
    }
    this.setData({ loading: true });

    wx.login({
      success: (loginRes) => {
        if (!loginRes.code) {
          util.toast('微信登录失败');
          this.setData({ loading: false });
          return;
        }
        // 调用后端登录接口
        userApi.wxLogin(loginRes.code).then((res) => {
          const data = res.data || {};
          app.setLoginState(data.token, data.userInfo || null);
          util.toast('登录成功', 'success');
          // 延迟返回上一页或首页
          setTimeout(() => {
            this.navigateBack();
          }, 800);
        }).catch(() => {
          // 错误已在 request 层提示
        }).finally(() => {
          this.setData({ loading: false });
        });
      },
      fail: () => {
        util.toast('微信登录失败');
        this.setData({ loading: false });
      }
    });
  },

  /**
   * 登录后返回：有上一页则返回，否则跳首页
   */
  navigateBack() {
    const pages = getCurrentPages();
    if (pages.length > 1) {
      wx.navigateBack();
    } else {
      wx.switchTab({ url: '/pages/index/index' });
    }
  },

  /**
   * 暂不登录，返回首页
   */
  onSkip() {
    wx.switchTab({ url: '/pages/index/index' });
  }
});
