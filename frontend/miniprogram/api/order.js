/**
 * order.js
 * 订单相关接口：创建、列表、详情、取消
 */
const { get, post, put } = require('../utils/request.js');

/**
 * 创建订单
 * @param {Object} data - { items, addressId, shippingType, remark }
 * @returns {Promise}
 */
function createOrder(data) {
  return post('/api/order/create', data);
}

/**
 * 订单列表
 * @param {Object} [params] - { page, size, status }
 * @returns {Promise}
 */
function getOrderList(params = {}) {
  return get('/api/order/list', params);
}

/**
 * 订单详情
 * @param {number|string} id - 订单ID
 * @returns {Promise}
 */
function getOrderDetail(id) {
  return get('/api/order/detail/' + id);
}

/** 为待支付订单重新生成支付参数。 */
function payOrder(id) {
  return post('/api/order/pay/' + id);
}

function queryPayment(id) {
  return post('/api/order/payment/query/' + id);
}

/**
 * 取消订单
 * @param {number|string} id - 订单ID
 * @returns {Promise}
 */
function cancelOrder(id) {
  return put('/api/order/cancel/' + id);
}

function requestRefund(id) {
  return post('/api/order/refund/' + id);
}

module.exports = {
  createOrder,
  getOrderList,
  getOrderDetail,
  payOrder,
  queryPayment,
  cancelOrder,
  requestRefund
};
