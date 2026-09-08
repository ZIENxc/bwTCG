/** 调用微信小程序原生支付。 */
function requestPayment(paymentParams) {
  return new Promise((resolve, reject) => {
    wx.requestPayment(Object.assign({}, paymentParams, {
      success: resolve,
      fail: reject
    }));
  });
}

module.exports = { requestPayment };
