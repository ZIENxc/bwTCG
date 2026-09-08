/**
 * 小程序环境配置。
 * 体验版/正式版发布前应在微信开发者工具中设置 api_base_url，
 * 或将对应地址替换为已备案的 HTTPS API 域名。
 */
const DEFAULT_URLS = {
  develop: 'http://localhost:8080',
  trial: 'https://bwclub.cn',
  release: 'https://bwclub.cn'
};

function getApiBaseUrl() {
  const override = wx.getStorageSync('api_base_url');
  if (override) {
    return String(override).replace(/\/$/, '');
  }
  let envVersion = 'develop';
  try {
    envVersion = wx.getAccountInfoSync().miniProgram.envVersion || 'develop';
  } catch (e) {
    // 开发者工具旧版本不支持时使用开发环境。
  }
  const url = DEFAULT_URLS[envVersion];
  if (!url) {
    throw new Error('请先配置当前环境的 api_base_url');
  }
  return url;
}

module.exports = { getApiBaseUrl };
