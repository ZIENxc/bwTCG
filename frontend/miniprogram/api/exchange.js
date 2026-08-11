/** 积分商城接口。 */
const { get, post, put } = require('../utils/request.js');

function getProducts(params) {
  return get('/api/exchange/products', params);
}

function getProduct(id) {
  return get('/api/exchange/products/' + id);
}

function createOrder(data) {
  return post('/api/exchange/orders', data);
}

function getOrders(params) {
  return get('/api/exchange/orders', params);
}

function confirmOrder(id) {
  return put('/api/exchange/orders/' + id + '/confirm');
}

module.exports = { getProducts, getProduct, createOrder, getOrders, confirmOrder };
