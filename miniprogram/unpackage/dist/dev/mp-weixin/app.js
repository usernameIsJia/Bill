"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
if (!Math) {
  "./pages/login/login.js";
  "./pages/index/index.js";
  "./pages/bill-list/bill-list.js";
  "./pages/bill-form/bill-form.js";
  "./pages/account-list/account-list.js";
  "./pages/account-form/account-form.js";
  "./pages/analysis/analysis.js";
}
const _sfc_main = {
  onLaunch: function() {
    console.log("App Launch");
    this.checkLoginStatus();
  },
  onShow: function() {
    console.log("App Show");
  },
  onHide: function() {
    console.log("App Hide");
  },
  methods: {
    // 检查登录状态
    checkLoginStatus() {
      const token = common_vendor.index.getStorageSync("token");
      if (token) {
        console.log("已登录，token 存在");
      } else {
        console.log("未登录，需要跳转到登录页");
      }
    }
  }
};
const App = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/App.vue"]]);
function createApp() {
  const app = common_vendor.createSSRApp(App);
  return {
    app
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
