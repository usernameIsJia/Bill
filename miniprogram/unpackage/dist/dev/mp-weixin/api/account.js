"use strict";
const utils_request = require("../utils/request.js");
const getAccountList = () => {
  return utils_request.request({
    url: "/account/list",
    method: "GET"
  });
};
const getAccountDetail = (id) => {
  return utils_request.request({
    url: `/account/${id}`,
    method: "GET"
  });
};
const createAccount = (data) => {
  return utils_request.request({
    url: "/account",
    method: "POST",
    data
  });
};
const updateAccount = (id, data) => {
  return utils_request.request({
    url: `/account/${id}`,
    method: "PUT",
    data
  });
};
const deleteAccount = (id) => {
  return utils_request.request({
    url: `/account/${id}`,
    method: "DELETE"
  });
};
exports.createAccount = createAccount;
exports.deleteAccount = deleteAccount;
exports.getAccountDetail = getAccountDetail;
exports.getAccountList = getAccountList;
exports.updateAccount = updateAccount;
