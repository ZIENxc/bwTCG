/**
 * cart.js
 * 购物车相关接口：列表、添加、更新数量、删除
 */
const { get, post, put, del } = require('../utils/request.js');

/**
 * 购物车列表
 * @returns {Promise}
 */
function getCartList() {
  return get('/api/cart/list');
}

/**
 * 添加购物车
 * @param {Object} data - { productId, specId, quantity }
 * @returns {Promise}
 */
function addCart(data) {
  return post('/api/cart/add', data);
}

/**
 * 更新购物车数量
 * @param {Object} data - { id, quantity }
 * @returns {Promise}
 */
function updateCart(data) {
  return put('/api/cart/update', data);
}

/**
 * 删除购物车项
 * @param {number|string} id - 购物车项ID
 * @returns {Promise}
 */
function deleteCart(id) {
  return del('/api/cart/' + id);
}

module.exports = {
  getCartList,
  addCart,
  updateCart,
  deleteCart
};
