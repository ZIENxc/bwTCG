/**
 * user.js
 * 用户相关接口：微信登录、获取/更新用户信息
 */
const { get, post, put } = require('../utils/request.js');

/**
 * 微信登录
 * @param {string} code - wx.login 获取的 code
 * @returns {Promise} { token, userInfo }
 */
function wxLogin(code) {
  return post('/api/wx/login', { code }, { skipAuth: true });
}

/**
 * 获取当前用户信息
 * @returns {Promise}
 */
function getUserInfo() {
  return get('/api/user/info');
}

/**
 * 更新用户信息
 * @param {Object} data - { nickname, avatar, gender, ... }
 * @returns {Promise}
 */
function updateUserInfo(data) {
  return put('/api/user/info', data);
}

module.exports = {
  wxLogin,
  getUserInfo,
  updateUserInfo
};
