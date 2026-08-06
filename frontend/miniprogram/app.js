/**
 * app.js
 * 小程序入口文件
 * 负责全局数据管理（token、userInfo）及登录状态检查
 */
const storage = require('./utils/storage.js');
const userApi = require('./api/user.js');

App({
  globalData: {
    // 用户 token（JWT）
    token: '',
    // 用户信息
    userInfo: null,
    // 是否已登录
    isLogin: false,
    // 主题色配置
    theme: {
      bgPrimary: '#1a1a1a',
      bgCard: '#2d2d2d',
      borderColor: '#3a3a3a',
      accent: '#e6a23c',
      textPrimary: '#ffffff',
      textSecondary: '#999999',
      textMinor: '#666666'
    }
  },

  /**
   * 小程序启动时执行
   * 从本地存储恢复登录态
   */
  onLaunch() {
    // 从本地存储读取 token 与用户信息
    const token = storage.getToken();
    const userInfo = storage.getUserInfo();
    if (token) {
      this.globalData.token = token;
      this.globalData.userInfo = userInfo;
      this.globalData.isLogin = true;
      // 静默刷新用户信息
      this.silentRefreshUserInfo();
    }
  },

  /**
   * 静默刷新用户信息
   * 用于启动时同步最新用户数据，失败不阻塞
   */
  silentRefreshUserInfo() {
    userApi.getUserInfo().then((res) => {
      if (res && res.code === 200) {
        this.globalData.userInfo = res.data;
        storage.setUserInfo(res.data);
      }
    }).catch(() => {
      // 静默失败，不阻塞启动流程
    });
  },

  /**
   * 设置登录态
   * @param {string} token - JWT token
   * @param {Object} userInfo - 用户信息
   */
  setLoginState(token, userInfo) {
    this.globalData.token = token;
    this.globalData.userInfo = userInfo;
    this.globalData.isLogin = true;
    storage.setToken(token);
    storage.setUserInfo(userInfo);
  },

  /**
   * 清除登录态
   */
  clearLoginState() {
    this.globalData.token = '';
    this.globalData.userInfo = null;
    this.globalData.isLogin = false;
    storage.removeToken();
    storage.removeUserInfo();
  },

  /**
   * 检查登录状态，未登录则跳转登录页
   * @returns {boolean} 是否已登录
   */
  checkLogin() {
    if (!this.globalData.isLogin) {
      wx.navigateTo({
        url: '/pages/login/login'
      });
      return false;
    }
    return true;
  }
});
