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

/**
 * 获取积分汇总
 * @returns {Promise}
 */
function getPointsSummary() {
  return get('/api/user/points/summary');
}

/**
 * 获取积分明细
 * @param {Object} [params] - { page, size }
 * @returns {Promise}
 */
function getPointsRecords(params = {}) {
  return get('/api/user/points/records', params);
}

module.exports = {
  wxLogin,
  getUserInfo,
  updateUserInfo,
  getPointsSummary,
  getPointsRecords
};
