/**
 * util.js
 * 通用工具函数：时间格式化、价格格式化、距离格式化等
 */

/**
 * 时间戳格式化为字符串
 * @param {number} timestamp - 毫秒时间戳
 * @param {string} [format='YYYY-MM-DD HH:mm'] - 格式
 * @returns {string}
 */
function formatTime(timestamp, format = 'YYYY-MM-DD HH:mm') {
  if (!timestamp) {
    return '';
  }
  const date = new Date(timestamp);
  const map = {
    'YYYY': date.getFullYear(),
    'MM': padZero(date.getMonth() + 1),
    'DD': padZero(date.getDate()),
    'HH': padZero(date.getHours()),
    'mm': padZero(date.getMinutes()),
    'ss': padZero(date.getSeconds())
  };
  let result = format;
  Object.keys(map).forEach((key) => {
    result = result.replace(key, map[key]);
  });
  return result;
}

/**
 * 补零
 * @param {number} n
 * @returns {string}
 */
function padZero(n) {
  return n < 10 ? '0' + n : '' + n;
}

/**
 * 价格格式化（分 → 元，保留两位小数）
 * @param {number} cents - 金额（分）
 * @returns {string}
 */
function formatPrice(cents) {
  if (cents === null || cents === undefined || isNaN(cents)) {
    return '0.00';
  }
  return (cents / 100).toFixed(2);
}

/**
 * 价格分转元数字
 * @param {number} cents
 * @returns {number}
 */
function centToYuan(cents) {
  if (!cents) {
    return 0;
  }
  return Number((cents / 100).toFixed(2));
}

/**
 * 元转分
 * @param {number} yuan
 * @returns {number}
 */
function yuanToCent(yuan) {
  if (!yuan) {
    return 0;
  }
  return Math.round(yuan * 100);
}

/**
 * 距离格式化（米 → km/m）
 * @param {number} meters - 距离（米）
 * @returns {string}
 */
function formatDistance(meters) {
  if (!meters && meters !== 0) {
    return '--';
  }
  if (meters < 1000) {
    return Math.round(meters) + 'm';
  }
  return (meters / 1000).toFixed(1) + 'km';
}

/**
 * 计算两点间距离（Haversine 公式，单位米）
 * @param {number} lon1
 * @param {number} lat1
 * @param {number} lon2
 * @param {number} lat2
 * @returns {number}
 */
function getDistance(lon1, lat1, lon2, lat2) {
  const EARTH_RADIUS = 6371000; // 地球半径（米）
  const toRad = (d) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLon = toRad(lon2 - lon1);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) *
    Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Math.round(EARTH_RADIUS * c);
}

/**
 * 手机号脱敏
 * @param {string} phone
 * @returns {string}
 */
function maskPhone(phone) {
  if (!phone || phone.length < 11) {
    return phone || '';
  }
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
}

/**
 * 显示加载
 * @param {string} [title='加载中']
 */
function showLoading(title = '加载中') {
  wx.showLoading({ title, mask: true });
}

/**
 * 隐藏加载
 */
function hideLoading() {
  wx.hideLoading();
}

/**
 * 轻提示
 * @param {string} title
 * @param {string} [icon='none']
 */
function toast(title, icon = 'none') {
  wx.showToast({ title, icon, duration: 2000 });
}

module.exports = {
  formatTime,
  padZero,
  formatPrice,
  centToYuan,
  yuanToCent,
  formatDistance,
  getDistance,
  maskPhone,
  showLoading,
  hideLoading,
  toast
};
