/**
 * product.js
 * 商城商品相关接口：商品列表、商品详情
 */
const { get } = require('../utils/request.js');

/**
 * 商品列表
 * @param {Object} [params] - { page, size, categoryId, keyword, sort }
 * @returns {Promise}
 */
function getProductList(params = {}) {
  const query = Object.assign({}, params, { current: params.current || params.page || 1 });
  delete query.page;
  return get('/api/product/list', query);
}

/**
 * 商品详情
 * @param {number|string} id - 商品ID
 * @returns {Promise}
 */
function getProductDetail(id) {
  return get('/api/product/detail/' + id);
}

module.exports = {
  getProductList,
  getProductDetail
};
