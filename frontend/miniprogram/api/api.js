/**
 * api.js
 * API 统一出口：汇总各模块接口，便于页面按需引入
 */
const user = require('./user.js');
const activity = require('./activity.js');
const product = require('./product.js');
const cart = require('./cart.js');
const order = require('./order.js');
const address = require('./address.js');

module.exports = {
  user,
  activity,
  product,
  cart,
  order,
  address
};
