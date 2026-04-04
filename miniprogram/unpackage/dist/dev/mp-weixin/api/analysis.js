"use strict";
const utils_request = require("../utils/request.js");
const getWeeklyAnalysis = (yearWeek) => {
  return utils_request.request({
    url: "/api/analysis/weekly/detail",
    method: "GET",
    params: {
      yearWeek
    }
  });
};
const getMonthlyAnalysis = (yearMonth) => {
  return utils_request.request({
    url: "/api/analysis/monthly/detail",
    method: "GET",
    params: {
      yearMonth
    }
  });
};
const getYearlyAnalysis = (year) => {
  return utils_request.request({
    url: "/api/analysis/yearly/detail",
    method: "GET",
    params: {
      year
    }
  });
};
exports.getMonthlyAnalysis = getMonthlyAnalysis;
exports.getWeeklyAnalysis = getWeeklyAnalysis;
exports.getYearlyAnalysis = getYearlyAnalysis;
