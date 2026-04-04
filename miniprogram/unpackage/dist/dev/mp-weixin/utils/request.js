"use strict";
const common_vendor = require("../common/vendor.js");
const BASE_URL = "http://localhost:8080/api";
const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = common_vendor.index.getStorageSync("token");
    const skipAuthUrls = ["/auth/login", "/auth/wechat"];
    if (!token && !skipAuthUrls.includes(options.url)) {
      console.log("未检测到 token，跳转到登录页");
      common_vendor.index.reLaunch({
        url: "/pages/login/login"
      });
      reject(new Error("未登录"));
      return;
    }
    let requestData = {};
    if (options.method === "GET") {
      requestData = options.params || {};
    } else {
      requestData = options.data || {};
    }
    common_vendor.index.request({
      url: BASE_URL + options.url,
      method: options.method || "GET",
      data: requestData,
      header: {
        "Content-Type": "application/json",
        "Authorization": token ? `Bearer ${token}` : ""
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data);
        } else if (res.statusCode === 401) {
          console.log("token 已过期或无效，清除缓存并跳转到登录页");
          common_vendor.index.removeStorageSync("token");
          common_vendor.index.removeStorageSync("userInfo");
          common_vendor.index.showToast({
            title: "登录已过期，请重新登录",
            icon: "none",
            duration: 2e3
          });
          setTimeout(() => {
            common_vendor.index.reLaunch({
              url: "/pages/login/login"
            });
          }, 2e3);
          reject(new Error("未授权"));
        } else {
          common_vendor.index.showToast({
            title: res.data.message || "请求失败",
            icon: "none"
          });
          reject(new Error(res.data.message || "请求失败"));
        }
      },
      fail: (err) => {
        common_vendor.index.showToast({
          title: "网络错误",
          icon: "none"
        });
        reject(err);
      }
    });
  });
};
exports.request = request;
