const addressApi = require('../../../api/address.js');

Page({
  data: {
    id: '',
    form: {
      receiverName: '',
      receiverPhone: '',
      province: '',
      city: '',
      district: '',
      detailAddress: '',
      isDefault: 0
    },
    region: [],
    regionText: '',
    submitting: false
  },

  onLoad(options) {
    if (!options.id) {
      wx.setNavigationBarTitle({ title: '新增收货地址' });
      return;
    }
    this.setData({ id: options.id });
    this.loadAddress(options.id);
  },

  loadAddress(id) {
    addressApi.getAddressList().then((res) => {
      const address = (res.data || []).find((item) => String(item.id) === String(id));
      if (!address) {
        wx.showToast({ title: '地址不存在', icon: 'none' });
        return;
      }
      this.setData({
        form: address,
        region: [address.province, address.city, address.district],
        regionText: [address.province, address.city, address.district].join(' ')
      });
    }).catch(() => {});
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value });
  },

  onRegionChange(e) {
    const region = e.detail.value;
    this.setData({
      region: region,
      regionText: region.join(' '),
      'form.province': region[0],
      'form.city': region[1],
      'form.district': region[2]
    });
  },

  onDefaultChange(e) {
    this.setData({ 'form.isDefault': e.detail.value ? 1 : 0 });
  },

  submit() {
    if (this.data.submitting) {
      return;
    }
    const form = this.data.form;
    if (!form.receiverName.trim()) {
      this.toast('请输入收货人姓名');
      return;
    }
    if (!/^1\d{10}$/.test(form.receiverPhone.trim())) {
      this.toast('请输入正确的手机号');
      return;
    }
    if (!form.province || !form.city || !form.district) {
      this.toast('请选择所在地区');
      return;
    }
    if (!form.detailAddress.trim()) {
      this.toast('请输入详细地址');
      return;
    }

    const payload = Object.assign({}, form, { id: this.data.id || undefined });
    const request = this.data.id ? addressApi.updateAddress(payload) : addressApi.addAddress(payload);
    this.setData({ submitting: true });
    request.then(() => {
      wx.showToast({ title: '保存成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 500);
    }).catch(() => {}).finally(() => {
      this.setData({ submitting: false });
    });
  },

  toast(title) {
    wx.showToast({ title, icon: 'none' });
  }
});
