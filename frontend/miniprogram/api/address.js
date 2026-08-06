/**
 * address.js
 * 收货地址相关接口：列表、新增、更新、删除、设默认
 */
const { get, post, put, del } = require('../utils/request.js');

/**
 * 地址列表
 * @returns {Promise}
 */
function getAddressList() {
  return get('/api/address/list');
}

/**
 * 新增地址
 * @param {Object} data - { receiver, phone, province, city, district, detail, isDefault }
 * @returns {Promise}
 */
function addAddress(data) {
  return post('/api/address/add', data);
}

/**
 * 更新地址
 * @param {Object} data - 含 id 的地址信息
 * @returns {Promise}
 */
function updateAddress(data) {
  return put('/api/address/update', data);
}

/**
 * 删除地址
 * @param {number|string} id - 地址ID
 * @returns {Promise}
 */
function deleteAddress(id) {
  return del('/api/address/' + id);
}

/**
 * 设为默认地址
 * @param {number|string} id - 地址ID
 * @returns {Promise}
 */
function setDefault(id) {
  return put('/api/address/' + id + '/default');
}

module.exports = {
  getAddressList,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefault
};
