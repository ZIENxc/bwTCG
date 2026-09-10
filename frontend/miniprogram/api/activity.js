/**
 * activity.js
 * 活动相关接口：活动列表、详情、报名、签到、积分排行榜
 */
const { get, post } = require('../utils/request.js');

/**
 * 活动列表
 * @param {Object} [params] - { page, size, status, format, type, activeOnly, keyword }
 * @returns {Promise}
 */
function getActivityList(params = {}) {
  const query = Object.assign({}, params, { current: params.current || params.page || 1 });
  delete query.page;
  return get('/api/activity/list', query);
}

/**
 * 活动详情
 * @param {number|string} id - 活动ID
 * @returns {Promise}
 */
function getActivityDetail(id) {
  return get('/api/activity/detail/' + id);
}

/**
 * 报名活动
 * @param {Object} data - { activityId, realName, phone, ... }
 * @returns {Promise}
 */
function createEnrollment(data) {
  return post('/api/enrollment/create', data);
}

function getEnrollmentStatus(activityId) {
  return get('/api/enrollment/status', { activityId });
}

function cancelEnrollment(activityId) {
  return post('/api/enrollment/cancel', { activityId });
}

function refundEnrollment(activityId) {
  return post('/api/enrollment/refund', { activityId });
}

/**
 * 签到
 * @param {Object} data - { activityId, longitude, latitude }
 * @returns {Promise}
 */
function checkin(data) {
  return post('/api/checkin/verify', data);
}

/**
 * 获取当前用户报名签到信息
 * @param {number|string} activityId - 活动ID
 * @returns {Promise}
 */
function getCheckinInfo(activityId) {
  return get('/api/checkin/info', { activityId });
}

/**
 * 获取当前用户可进入的签到活动
 * @returns {Promise}
 */
function getCheckinActivities() {
  return get('/api/checkin/activities');
}

/**
 * 积分排行榜
 * @param {Object} [params] - { type: 'week'|'month'|'all', activityId }
 * @returns {Promise}
 */
function getRanking(params = {}) {
  return get('/api/activity/ranking', params);
}

module.exports = {
  getActivityList,
  getActivityDetail,
  createEnrollment,
  getEnrollmentStatus,
  cancelEnrollment,
  refundEnrollment,
  checkin,
  getCheckinInfo,
  getCheckinActivities,
  getRanking
};
