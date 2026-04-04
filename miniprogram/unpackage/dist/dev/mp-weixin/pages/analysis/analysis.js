"use strict";
const api_analysis = require("../../api/analysis.js");
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      currentTab: "weekly",
      timeOptions: [],
      selectedTimeIndex: 0,
      selectedTimeLabel: "",
      overview: {
        totalExpense: 0,
        totalIncome: 0,
        balance: 0,
        changePercent: 0
      },
      sourceData: [],
      accountData: [],
      Math
    };
  },
  onLoad() {
    this.initTimeOptions();
    this.loadAnalysisData();
  },
  methods: {
    switchTab(tab) {
      this.currentTab = tab;
      this.selectedTimeIndex = 0;
      this.initTimeOptions();
      this.loadAnalysisData();
    },
    initTimeOptions() {
      const now = /* @__PURE__ */ new Date();
      const options = [];
      if (this.currentTab === "weekly") {
        for (let i = 0; i < 12; i++) {
          const date = new Date(now.getFullYear(), now.getMonth(), now.getDate() - i * 7);
          const year = date.getFullYear();
          const week = this.getWeekNumber(date);
          const label = `${year}年 第${week.toString().padStart(2, "0")}周`;
          options.push({
            label,
            value: `${year}-W${week.toString().padStart(2, "0")}`
          });
        }
      } else if (this.currentTab === "monthly") {
        for (let i = 0; i < 12; i++) {
          const year = now.getFullYear() - Math.floor((now.getMonth() - i) / 12);
          const month = ((now.getMonth() - i) % 12 + 12) % 12 + 1;
          const label = `${year}年${month}月`;
          options.push({
            label,
            value: `${year}-${month.toString().padStart(2, "0")}`
          });
        }
      } else {
        for (let i = 0; i < 5; i++) {
          const year = now.getFullYear() - i;
          options.push({
            label: `${year}年`,
            value: year.toString()
          });
        }
      }
      this.timeOptions = options;
      this.selectedTimeLabel = options[0].label;
    },
    onTimeChange(e) {
      this.selectedTimeIndex = e.detail.value;
      this.selectedTimeLabel = this.timeOptions[this.selectedTimeIndex].label;
      this.loadAnalysisData();
    },
    async loadAnalysisData() {
      try {
        const timeValue = this.timeOptions[this.selectedTimeIndex].value;
        let res;
        if (this.currentTab === "weekly") {
          res = await api_analysis.getWeeklyAnalysis(timeValue);
        } else if (this.currentTab === "monthly") {
          res = await api_analysis.getMonthlyAnalysis(timeValue);
        } else {
          res = await api_analysis.getYearlyAnalysis(timeValue);
        }
        if (res.code === 200 && res.data) {
          this.overview = {
            totalExpense: res.data.totalExpense || 0,
            totalIncome: res.data.totalIncome || 0,
            balance: (res.data.totalIncome || 0) - (res.data.totalExpense || 0),
            changePercent: res.data.changePercent || 0
          };
          this.sourceData = res.data.bySource || [];
          this.accountData = res.data.byAccount || [];
        }
      } catch (e) {
        console.error("加载分析数据失败:", e);
      }
    },
    getWeekNumber(date) {
      const firstDayOfYear = new Date(date.getFullYear(), 0, 1);
      const pastDays = Math.floor((date - firstDayOfYear) / 864e5);
      return Math.ceil((pastDays + firstDayOfYear.getDay() + 1) / 7);
    },
    getSourceColor(index) {
      const colors = ["#10B981", "#3B82F6", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899"];
      return colors[index % colors.length];
    },
    getAccountColor(index) {
      const colors = ["#10B981", "#3B82F6", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899"];
      return colors[index % colors.length];
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return {
    a: common_vendor.n($data.currentTab === "weekly" ? "active" : ""),
    b: common_vendor.o(($event) => $options.switchTab("weekly")),
    c: common_vendor.n($data.currentTab === "monthly" ? "active" : ""),
    d: common_vendor.o(($event) => $options.switchTab("monthly")),
    e: common_vendor.n($data.currentTab === "yearly" ? "active" : ""),
    f: common_vendor.o(($event) => $options.switchTab("yearly")),
    g: common_vendor.t($data.selectedTimeLabel),
    h: $data.timeOptions,
    i: common_vendor.o((...args) => $options.onTimeChange && $options.onTimeChange(...args)),
    j: common_vendor.t($data.overview.totalExpense.toFixed(2)),
    k: common_vendor.t($data.overview.totalIncome.toFixed(2)),
    l: common_vendor.t(Math.abs($data.overview.balance).toFixed(2)),
    m: common_vendor.n($data.overview.balance >= 0 ? "positive" : "negative"),
    n: common_vendor.t($data.overview.changePercent >= 0 ? "+" : ""),
    o: common_vendor.t($data.overview.changePercent.toFixed(1)),
    p: common_vendor.n($data.overview.changePercent >= 0 ? "up" : "down"),
    q: common_vendor.f($data.sourceData, (item, index, i0) => {
      return {
        a: common_vendor.t(item.source),
        b: common_vendor.t(item.amount.toFixed(2)),
        c: item.percentage + "%",
        d: $options.getSourceColor(index),
        e: common_vendor.t(item.percentage.toFixed(1)),
        f: index
      };
    }),
    r: common_vendor.f($data.accountData, (item, index, i0) => {
      return {
        a: common_vendor.t(item.accountName),
        b: common_vendor.t(item.amount.toFixed(2)),
        c: item.percentage + "%",
        d: $options.getAccountColor(index),
        e: common_vendor.t(item.percentage.toFixed(1)),
        f: index
      };
    })
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/analysis/analysis.vue"]]);
wx.createPage(MiniProgramPage);
