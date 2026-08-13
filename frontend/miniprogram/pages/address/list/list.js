const addressApi = require('../../../api/address.js');

Page({
  data: {
    addresses: [],
    loading: true,
    selectMode: false
  },

  onLoad(options) {
    this.setData({ selectMode: options.select === '1' });
  },

  onShow() {
    this.loadAddresses();
  },

  loadAddresses() {
    this.setData({ loading: true });
    addressApi.getAddressList().then((res) => {
      this.setData({ addresses: res.data || [] });
    }).catch(() => {
      this.setData({ addresses: [] });
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  selectAddress(e) {
    if (!this.data.selectMode) {
      return;
    }
    const index = Number(e.currentTarget.dataset.index);
    wx.setStorageSync('selected_delivery_address', this.data.addresses[index]);
    wx.navigateBack();
  },

  addAddress() {
    wx.navigateTo({ url: '/pages/address/edit/edit' });
  },

  editAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/address/edit/edit?id=' + id });
  },

  setDefault(e) {
    const id = e.currentTarget.dataset.id;
    addressApi.setDefault(id).then(() => {
      wx.showToast({ title: '已设为默认地址', icon: 'success' });
      this.loadAddresses();
    }).catch(() => {});
  },

  deleteAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '删除地址',
      content: '确定删除这个收货地址吗？',
      confirmColor: '#ff6b6b',
      success: (result) => {
        if (!result.confirm) {
          return;
        }
        addressApi.deleteAddress(id).then(() => {
          wx.showToast({ title: '已删除', icon: 'success' });
          this.loadAddresses();
        }).catch(() => {});
      }
    });
  }
});
