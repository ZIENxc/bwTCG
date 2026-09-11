/**
 * detail.js
 * 商品详情：图片轮播、多规格选择、加入购物车
 */
const app = getApp();
const productApi = require('../../../api/product.js');
const cartApi = require('../../../api/cart.js');
const util = require('../../../utils/util.js');

Page({
  data: {
    id: '',
    detail: null,
    loading: true,
    // 当前轮播索引
    current: 0,
    // 规格选择
    specs: [],          // 规格组列表
    selectedSpecs: {},  // 已选规格 { specId: optionId }
    loadError: false,
    selectedSpecText: '',
    quantity: 1,
    priceText: '0.00',
    // 弹窗控制：1加入购物车 2立即购买
    showSpecPanel: false,
    panelMode: 0
  },

  onLoad(options) {
    this.setData({ id: options.id || '' });
    this.loadDetail();
  },

  /**
   * 加载商品详情
   */
  loadDetail() {
    if (!this.data.id) {
      return;
    }
    this.setData({ loading: true, loadError: false });
    productApi.getProductDetail(this.data.id).then((res) => {
      const detail = res.data || {};
      this.showDetailAfterImageReady(detail);
    }).catch(() => {
      this.setData({ loading: false, loadError: true });
    });
  },

  /**
   * 首图解码完成后再一次性展示详情，避免底栏早于主体内容出现。
   */
  showDetailAfterImageReady(detail) {
    const images = Array.isArray(detail.images) && detail.images.length > 0
      ? detail.images.filter((image) => image && (image.url || image))
      : [detail.coverImage].filter(Boolean);
    detail.images = images;
    const firstImage = images.length > 0 ? (images[0].url || images[0]) : '';
    let completed = false;
    const showDetail = () => {
      if (completed) {
        return;
      }
      completed = true;
      if (this.imageReadyTimer) {
        clearTimeout(this.imageReadyTimer);
        this.imageReadyTimer = null;
      }
      this.setData({
        detail: detail,
        specs: detail.specs || [],
        priceText: util.formatPrice(detail.basePrice),
        loading: false
      });
    };

    if (!firstImage) {
      showDetail();
      return;
    }

    this.imageReadyTimer = setTimeout(showDetail, 800);
    wx.getImageInfo({
      src: firstImage,
      success: showDetail,
      fail: showDetail
    });
  },

  /**
   * 轮播切换
   */
  onSwiperChange(e) {
    this.setData({ current: e.detail.current });
  },

  /**
   * 预览图片
   */
  onPreviewImage(e) {
    const urls = (this.data.detail.images || []).map((img) => img.url || img);
    wx.previewImage({ current: e.currentTarget.dataset.url, urls: urls });
  },

  /**
   * 点击加入购物车
   */
  onAddCart() {
    if (!app.checkLogin()) {
      return;
    }
    this.setData({ showSpecPanel: true, panelMode: 1 });
  },

  /**
   * 点击立即购买
   */
  onBuyNow() {
    if (!app.checkLogin()) {
      return;
    }
    this.setData({ showSpecPanel: true, panelMode: 2 });
  },

  /**
   * 选择规格项
   */
  onSpecSelect(e) {
    const { specId, optionId } = e.currentTarget.dataset;
    const selectedSpecs = Object.assign({}, this.data.selectedSpecs, {
      [specId]: optionId
    });
    const optionIds = Object.keys(selectedSpecs).map((key) => String(selectedSpecs[key]));
    const sku = (this.data.detail.skuList || []).find((item) => {
      return optionIds.every((id) => (item.specOptionIds || []).map(String).indexOf(id) > -1);
    });
    this.setData({
      selectedSpecs: selectedSpecs,
      selectedSpecText: this.buildSpecText(selectedSpecs),
      priceText: util.formatPrice(sku ? sku.price : this.data.detail.basePrice)
    });
  },

  /**
   * 构建已选规格文案
   */
  buildSpecText(selectedSpecs) {
    const parts = [];
    this.data.specs.forEach((spec) => {
      const optId = selectedSpecs[spec.id];
      if (optId) {
        const opt = (spec.options || []).find((o) => o.id === optId);
        if (opt) {
          parts.push(opt.name || opt.value);
        }
      }
    });
    return parts.length ? parts.join(' / ') : '请选择规格';
  },

  /**
   * 数量减少
   */
  onMinus() {
    if (this.data.quantity <= 1) {
      return;
    }
    this.setData({ quantity: this.data.quantity - 1 });
  },

  /**
   * 数量增加
   */
  onPlus() {
    const detail = this.data.detail || {};
    const selectedSku = this.getSelectedSku();
    const maxStock = selectedSku ? selectedSku.stock : (detail.totalStock || 0);
    let max = maxStock;
    if (detail.purchaseLimit > 0) {
      max = Math.min(max, detail.purchaseLimit);
    }
    if (this.data.quantity >= max) {
      util.toast(max > 0 ? '已达购买上限' : '库存不足');
      return;
    }
    this.setData({ quantity: this.data.quantity + 1 });
  },

  /**
   * 数量输入
   */
  onQuantityInput(e) {
    let val = parseInt(e.detail.value, 10) || 1;
    if (val < 1) {
      val = 1;
    }
    this.setData({ quantity: val });
  },

  /**
   * 关闭规格弹窗
   */
  onClosePanel() {
    this.setData({ showSpecPanel: false, panelMode: 0 });
  },

  /**
   * 确认（加入购物车或立即购买）
   */
  onConfirm() {
    if (!this.checkSpecSelected()) {
      util.toast('请选择完整规格');
      return;
    }
    if (this.data.panelMode === 1) {
      this.doAddCart();
    } else if (this.data.panelMode === 2) {
      this.doBuyNow();
    }
  },

  /**
   * 校验规格是否选全
   */
  checkSpecSelected() {
    return this.data.specs.every((spec) => this.data.selectedSpecs[spec.id]);
  },

  /**
   * 获取当前选中规格ID
   */
  getSelectedSpecId() {
    const sku = this.getSelectedSku();
    return sku ? sku.id : '';
  },

  /**
   * 获取当前选中的 SKU。
   */
  getSelectedSku() {
    const detail = this.data.detail;
    if (!detail.skuList || !detail.skuList.length) {
      return null;
    }
    const keys = Object.keys(this.data.selectedSpecs).map((key) => String(this.data.selectedSpecs[key]));
    return detail.skuList.find((sku) => {
      const optionIds = (sku.specOptionIds || []).map(String);
      return keys.every((key) => optionIds.indexOf(key) > -1);
    });
  },

  /**
   * 加入购物车
   */
  doAddCart() {
    const specId = this.getSelectedSpecId();
    cartApi.addCart({
      productId: this.data.id,
      specId: specId,
      quantity: this.data.quantity
    }).then(() => {
      util.toast('已加入购物车', 'success');
      this.setData({ showSpecPanel: false, panelMode: 0 });
    }).catch(() => {});
  },

  /**
   * 立即购买
   */
  doBuyNow() {
    const selectedSku = this.getSelectedSku();
    const specId = selectedSku ? selectedSku.id : '';
    const detail = this.data.detail;
    const item = {
      productId: detail.id,
      specId: specId,
      quantity: this.data.quantity,
      name: detail.name,
      coverUrl: detail.coverUrl,
      price: selectedSku ? selectedSku.price : detail.basePrice,
      specText: this.data.selectedSpecText,
      supportExpress: detail.supportExpress !== 0,
      supportPickup: detail.supportPickup !== 0,
      pointsPaymentMode: detail.pointsPaymentMode || 0,
      maxPointsPerItem: detail.maxPointsPerItem || 0
    };
    // 通过缓存传递给订单确认页
    wx.setStorageSync('confirm_items', [item]);
    this.setData({ showSpecPanel: false, panelMode: 0 });
    wx.navigateTo({ url: '/pages/order/confirm/confirm?from=buyNow' });
  },

  onPullDownRefresh() {
    this.loadDetail();
    wx.stopPullDownRefresh();
  },

  onUnload() {
    if (this.imageReadyTimer) {
      clearTimeout(this.imageReadyTimer);
      this.imageReadyTimer = null;
    }
  }
});
