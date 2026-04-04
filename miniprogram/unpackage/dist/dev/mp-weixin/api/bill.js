"use strict";
const utils_request = require("../utils/request.js");
const getBillPage = (params) => {
  return utils_request.request({
    url: "/bill/page",
    method: "GET",
    params
  });
};
const getBillDetail = (id) => {
  return utils_request.request({
    url: `/bill/${id}`,
    method: "GET"
  });
};
const createBill = (data) => {
  return utils_request.request({
    url: "/bill",
    method: "POST",
    data
  });
};
const updateBill = (id, data) => {
  return utils_request.request({
    url: `/bill/${id}`,
    method: "PUT",
    data
  });
};
const deleteBill = (id) => {
  return utils_request.request({
    url: `/bill/${id}`,
    method: "DELETE"
  });
};
const getTodayStats = () => {
  return utils_request.request({
    url: "/bill/today-stats",
    method: "GET"
  });
};
const getMonthStats = () => {
  return utils_request.request({
    url: "/bill/month-stats",
    method: "GET"
  });
};
exports.createBill = createBill;
exports.deleteBill = deleteBill;
exports.getBillDetail = getBillDetail;
exports.getBillPage = getBillPage;
exports.getMonthStats = getMonthStats;
exports.getTodayStats = getTodayStats;
exports.updateBill = updateBill;
