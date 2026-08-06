/**
 * storage.js
 * 本地存储封装：统一管理 token、用户信息及通用存取
 */

// 存储键常量
const STORAGE_KEYS = {
  TOKEN: 'tcg_token',
  USER_INFO: 'tcg_user_info'
};

/**
 * 保存 token
 * @param {string} token
 */
function setToken(token) {
  wx.setStorageSync(STORAGE_KEYS.TOKEN, token);
}

/**
 * 读取 token
 * @returns {string}
 */
function getToken() {
  return wx.getStorageSync(STORAGE_KEYS.TOKEN) || '';
}

/**
 * 移除 token
 */
function removeToken() {
  wx.removeStorageSync(STORAGE_KEYS.TOKEN);
}

/**
 * 保存用户信息
 * @param {Object} userInfo
 */
function setUserInfo(userInfo) {
  wx.setStorageSync(STORAGE_KEYS.USER_INFO, userInfo);
}

/**
 * 读取用户信息
 * @returns {Object|null}
 */
function getUserInfo() {
  return wx.getStorageSync(STORAGE_KEYS.USER_INFO) || null;
}

/**
 * 移除用户信息
 */
function removeUserInfo() {
  wx.removeStorageSync(STORAGE_KEYS.USER_INFO);
}

/**
 * 通用存
 * @param {string} key
 * @param {*} value
 */
function set(key, value) {
  wx.setStorageSync(key, value);
}

/**
 * 通用取
 * @param {string} key
 * @returns {*}
 */
function get(key) {
  return wx.getStorageSync(key);
}

/**
 * 通用删
 * @param {string} key
 */
function remove(key) {
  wx.removeStorageSync(key);
}

/**
 * 清除所有登录相关缓存
 */
function clearAuth() {
  removeToken();
  removeUserInfo();
}

module.exports = {
  STORAGE_KEYS,
  setToken,
  getToken,
  removeToken,
  setUserInfo,
  getUserInfo,
  removeUserInfo,
  set,
  get,
  remove,
  clearAuth
};
