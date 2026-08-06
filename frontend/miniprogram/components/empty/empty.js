/**
 * empty.js
 * 空状态组件：列表无数据时展示占位
 */
Component({
  properties: {
    // 提示文案
    text: {
      type: String,
      value: '暂无数据'
    },
    // 图标类型（预留扩展）
    type: {
      type: String,
      value: 'default'
    }
  }
});
