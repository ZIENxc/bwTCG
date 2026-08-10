/**
 * request.js
 * 封装 wx.request：自动携带 Token、统一错误处理、401 自动跳转登录
 * 所有页面禁止直接调用 wx.request，统一走此模块
 */
const storage = require('./storage.js');
const { getApiBaseUrl } = require('../config.js');

// 后端基础地址按小程序环境解析，也可通过本地存储 api_base_url 覆盖。
const BASE_URL = getApiBaseUrl();

// 业务成功码
const SUCCESS_CODE = 200;
// 未授权码
const UNAUTHORIZED_CODE = 401;

// 是否正在跳转登录（避免重复跳转）
let isRedirectingLogin = false;

/**
 * 跳转登录页（带防抖）
 */
function redirectToLogin() {
  if (isRedirectingLogin) {
    return;
  }
  isRedirectingLogin = true;
  const app = getApp();
  if (app && typeof app.clearLoginState === 'function') {
    app.clearLoginState();
  }
  wx.reLaunch({
    url: '/pages/login/login',
    complete() {
      isRedirectingLogin = false;
    }
  });
}

/**
 * 核心请求方法
 * @param {Object} options - 请求配置
 * @param {string} options.url - 接口路径（不含 BASE_URL）
 * @param {string} [options.method='GET'] - 请求方法
 * @param {Object} [options.data] - 请求参数
 * @param {Object} [options.header] - 额外请求头
 * @param {boolean} [options.skipAuth=false] - 是否跳过自动鉴权（登录接口用）
 * @returns {Promise<Object>} 返回后端统一响应体
 */
function request(options) {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    skipAuth = false
  } = options;

  // 拼装请求头
  const reqHeader = Object.assign(
    {
      'Content-Type': 'application/json'
    },
    header
  );

  // 自动携带 Token
  if (!skipAuth) {
    const token = storage.getToken();
    if (token) {
      reqHeader['Authorization'] = 'Bearer ' + token;
    }
  }

  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      header: reqHeader,
      timeout: 15000,
      success(res) {
        // HTTP 状态码处理
        if (res.statusCode === UNAUTHORIZED_CODE) {
          redirectToLogin();
          reject({ code: UNAUTHORIZED_CODE, message: '登录已过期，请重新登录' });
          return;
        }
        if (res.statusCode < 200 || res.statusCode >= 300) {
          const msg = '网络请求失败(' + res.statusCode + ')';
          showError(msg);
          reject({ code: res.statusCode, message: msg });
          return;
        }
        // 业务响应处理
        const body = res.data || {};
        if (body.code === SUCCESS_CODE) {
          resolve(body);
        } else if (body.code === UNAUTHORIZED_CODE) {
          redirectToLogin();
          reject(body);
        } else {
          showError(body.message || '操作失败');
          reject(body);
        }
      },
      fail(err) {
        const msg = '网络异常，请检查网络连接';
        showError(msg);
        reject({ code: -1, message: msg, error: err });
      }
    });
  });
}

/**
 * 错误提示（防抖，避免连续弹窗）
 */
let lastErrorTime = 0;
function showError(message) {
  const now = Date.now();
  // 1.5 秒内的重复提示只弹一次
  if (now - lastErrorTime < 1500) {
    lastErrorTime = now;
    return;
  }
  lastErrorTime = now;
  wx.showToast({
    title: message,
    icon: 'none',
    duration: 2000
  });
}

// 便捷方法
function get(url, data, options = {}) {
  return request(Object.assign({ url, method: 'GET', data }, options));
}

function post(url, data, options = {}) {
  return request(Object.assign({ url, method: 'POST', data }, options));
}

function put(url, data, options = {}) {
  return request(Object.assign({ url, method: 'PUT', data }, options));
}

function del(url, data, options = {}) {
  return request(Object.assign({ url, method: 'DELETE', data }, options));
}

module.exports = {
  BASE_URL,
  request,
  get,
  post,
  put,
  del
};
