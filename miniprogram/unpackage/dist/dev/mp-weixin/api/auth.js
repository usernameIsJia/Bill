"use strict";
const utils_request = require("../utils/request.js");
const wechatLogin = (code) => {
  return utils_request.request({
    url: "/auth/wechat",
    method: "POST",
    data: { code }
  });
};
const updateMonthlyBudget = (monthlyBudget) => {
  return utils_request.request({
    url: "/auth/budget",
    method: "POST",
    data: { monthlyBudget }
  });
};
exports.updateMonthlyBudget = updateMonthlyBudget;
exports.wechatLogin = wechatLogin;
