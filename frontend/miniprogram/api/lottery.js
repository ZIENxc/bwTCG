// 抽奖相关 API 封装
const { request } = require('../utils/request.js');

/**
 * 获取活动奖品列表
 * @param {number} activityId - 活动ID
 * @returns {Promise} 奖品列表
 */
const getPrizes = (activityId) => {
  return request({
    url: '/api/lottery/prizes',
    data: { activityId }
  });
};

/**
 * 获取我的抽奖记录
 * @param {Object} params - 查询参数
 * @param {number} [params.activityId] - 活动ID(可选)
 * @param {number} [params.page=1] - 页码
 * @param {number} [params.size=10] - 每页数量
 * @param {number} [params.status] - 状态筛选(可选)
 * @returns {Promise} 抽奖记录分页
 */
const getMyRecords = (params) => {
  return request({
    url: '/api/lottery/records',
    data: params
  });
};

module.exports = {
  getPrizes,
  getMyRecords
};
