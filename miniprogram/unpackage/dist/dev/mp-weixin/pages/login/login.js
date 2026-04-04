"use strict";
const common_vendor = require("../../common/vendor.js");
const api_auth = require("../../api/auth.js");
const _sfc_main = {
  data() {
    return {
      loading: false
    };
  },
  onLoad() {
    const token = common_vendor.index.getStorageSync("token");
    if (token) {
      console.log("检测到本地缓存 token，自动登录");
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    }
  },
  methods: {
    async handleWechatLogin() {
      console.log("开始登录...");
      this.loading = true;
      try {
        console.log("调用 uni.login...");
        const loginRes = await common_vendor.index.login({ provider: "weixin" });
        console.log("微信登录返回:", loginRes);
        if (loginRes.code) {
          console.log("发送请求到后端，code:", loginRes.code);
          const res = await api_auth.wechatLogin(loginRes.code);
          console.log("后端响应:", res);
          if (res.code === 200 && res.data) {
            const newToken = res.data.token;
            common_vendor.index.setStorageSync("token", newToken);
            common_vendor.index.setStorageSync("userInfo", res.data.userInfo || {});
            console.log("登录成功，token 已保存到本地:", newToken);
            common_vendor.index.showToast({
              title: "登录成功",
              icon: "success"
            });
            setTimeout(() => {
              common_vendor.index.switchTab({
                url: "/pages/index/index"
              });
            }, 1500);
          } else {
            throw new Error(res.message || "登录失败");
          }
        } else {
          throw new Error("微信登录失败");
        }
      } catch (e) {
        console.error("登录失败:", e);
        if (e.message !== "未授权") {
          common_vendor.index.removeStorageSync("token");
          common_vendor.index.removeStorageSync("userInfo");
        }
        common_vendor.index.showToast({
          title: e.message || "登录失败，请重试",
          icon: "none"
        });
      } finally {
        this.loading = false;
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return {
    a: $data.loading,
    b: common_vendor.o((...args) => $options.handleWechatLogin && $options.handleWechatLogin(...args))
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-e4e4508d"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/login/login.vue"]]);
wx.createPage(MiniProgramPage);
