"use strict";
const common_vendor = require("../../common/vendor.js");
const api_bill = require("../../api/bill.js");
const api_auth = require("../../api/auth.js");
const _sfc_main = {
  data() {
    return {
      todayData: {
        totalExpense: 0,
        expenseCount: 0,
        incomeCount: 0
      },
      monthlySalary: 0,
      monthlyBudget: 0,
      monthExpense: 0,
      monthSurplus: 0,
      showSetSalaryModal: false,
      showSetBudgetModal: false,
      tempSalary: "",
      tempBudget: "",
      Math
      // 引入 Math 对象供模板使用
    };
  },
  computed: {
    // 预算百分比
    budgetPercentage() {
      if (this.monthlyBudget <= 0)
        return 0;
      const percentage = this.monthExpense / this.monthlyBudget * 100;
      return Math.min(percentage, 100);
    },
    // 进度条颜色
    progressColor() {
      if (this.budgetPercentage < 80) {
        return "#10B981";
      } else if (this.budgetPercentage < 100) {
        return "#F59E0B";
      } else {
        return "#EF4444";
      }
    }
  },
  onLoad() {
    this.loadTodayStats();
    this.loadMonthlyData();
  },
  onShow() {
    this.loadTodayStats();
    this.loadMonthlyData();
  },
  methods: {
    async loadTodayStats() {
      try {
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          return;
        }
        const res = await api_bill.getTodayStats();
        if (res.code === 200 && res.data) {
          this.todayData = {
            totalExpense: res.data.totalExpense || 0,
            expenseCount: res.data.expenseCount || 0,
            incomeCount: res.data.incomeCount || 0
          };
        }
      } catch (e) {
        console.error("加载今日统计失败:", e);
      }
    },
    async loadMonthlyData() {
      try {
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          return;
        }
        const userInfo = common_vendor.index.getStorageSync("userInfo");
        if (userInfo && userInfo.monthlySalary) {
          this.monthlySalary = parseFloat(userInfo.monthlySalary);
        }
        if (userInfo && userInfo.monthlyBudget) {
          this.monthlyBudget = parseFloat(userInfo.monthlyBudget);
        }
        const res = await api_bill.getMonthStats();
        if (res.code === 200 && res.data) {
          this.monthExpense = parseFloat(res.data.totalExpense || 0);
          this.monthSurplus = this.monthlySalary - this.monthExpense;
        }
      } catch (e) {
        console.error("加载月度数据失败:", e);
      }
    },
    saveMonthlySalary() {
      const salary = parseFloat(this.tempSalary);
      if (!salary || salary <= 0) {
        common_vendor.index.showToast({ title: "请输入有效的月薪金额", icon: "none" });
        return;
      }
      const userInfo = common_vendor.index.getStorageSync("userInfo") || {};
      userInfo.monthlySalary = salary;
      common_vendor.index.setStorageSync("userInfo", userInfo);
      this.monthlySalary = salary;
      this.monthSurplus = salary - this.monthExpense;
      this.showSetSalaryModal = false;
      this.tempSalary = "";
      common_vendor.index.showToast({ title: "设置成功", icon: "success" });
    },
    saveMonthlyBudget() {
      const budget = parseFloat(this.tempBudget);
      if (!budget || budget <= 0) {
        common_vendor.index.showToast({ title: "请输入有效的预算金额", icon: "none" });
        return;
      }
      api_auth.updateMonthlyBudget(budget).then((res) => {
        if (res.code === 200) {
          const userInfo = common_vendor.index.getStorageSync("userInfo") || {};
          userInfo.monthlyBudget = budget;
          common_vendor.index.setStorageSync("userInfo", userInfo);
          this.monthlyBudget = budget;
          this.showSetBudgetModal = false;
          this.tempBudget = "";
          common_vendor.index.showToast({ title: "设置成功", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.message || "设置失败", icon: "none" });
        }
      }).catch((err) => {
        console.error("保存预算失败:", err);
        common_vendor.index.showToast({ title: "设置失败，请重试", icon: "none" });
      });
    },
    goToBillList() {
      common_vendor.index.switchTab({
        url: "/pages/bill-list/bill-list"
      });
    },
    goToAccountList() {
      common_vendor.index.switchTab({
        url: "/pages/account-list/account-list"
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.t($data.todayData.totalExpense.toFixed(2)),
    b: common_vendor.t($data.todayData.expenseCount),
    c: common_vendor.t($data.todayData.incomeCount),
    d: common_vendor.t($data.monthlySalary.toFixed(2)),
    e: common_vendor.t($data.monthlyBudget.toFixed(2)),
    f: common_vendor.t($data.monthExpense.toFixed(2)),
    g: $data.monthlyBudget > 0
  }, $data.monthlyBudget > 0 ? {
    h: $options.budgetPercentage + "%",
    i: $options.progressColor,
    j: common_vendor.t($options.budgetPercentage.toFixed(1)),
    k: common_vendor.t($data.monthExpense.toFixed(2)),
    l: common_vendor.t($data.monthlyBudget.toFixed(2))
  } : {}, {
    m: common_vendor.t(Math.abs($data.monthSurplus).toFixed(2)),
    n: common_vendor.n($data.monthSurplus >= 0 ? "positive" : "negative"),
    o: common_vendor.t($data.monthlySalary > 0 ? "修改月薪" : "设置月薪"),
    p: common_vendor.o(($event) => $data.showSetSalaryModal = true),
    q: common_vendor.t($data.monthlyBudget > 0 ? "修改预算" : "设置预算"),
    r: common_vendor.o(($event) => $data.showSetBudgetModal = true),
    s: common_vendor.o((...args) => $options.goToBillList && $options.goToBillList(...args)),
    t: common_vendor.o((...args) => $options.goToAccountList && $options.goToAccountList(...args)),
    v: $data.showSetSalaryModal
  }, $data.showSetSalaryModal ? {
    w: $data.tempSalary,
    x: common_vendor.o(($event) => $data.tempSalary = $event.detail.value),
    y: common_vendor.o(($event) => $data.showSetSalaryModal = false),
    z: common_vendor.o((...args) => $options.saveMonthlySalary && $options.saveMonthlySalary(...args)),
    A: common_vendor.o(() => {
    }),
    B: common_vendor.o(($event) => $data.showSetSalaryModal = false)
  } : {}, {
    C: $data.showSetBudgetModal
  }, $data.showSetBudgetModal ? {
    D: $data.tempBudget,
    E: common_vendor.o(($event) => $data.tempBudget = $event.detail.value),
    F: common_vendor.o(($event) => $data.showSetBudgetModal = false),
    G: common_vendor.o((...args) => $options.saveMonthlyBudget && $options.saveMonthlyBudget(...args)),
    H: common_vendor.o(() => {
    }),
    I: common_vendor.o(($event) => $data.showSetBudgetModal = false)
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1cf27b2a"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/index/index.vue"]]);
wx.createPage(MiniProgramPage);
