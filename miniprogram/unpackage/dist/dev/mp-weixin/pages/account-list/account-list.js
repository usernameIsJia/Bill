"use strict";
const common_vendor = require("../../common/vendor.js");
const api_account = require("../../api/account.js");
const _sfc_main = {
  data() {
    return {
      accountList: [],
      totalBalance: 0,
      loading: false
    };
  },
  onLoad() {
    this.loadData();
  },
  onShow() {
    this.refreshData();
  },
  onPullDownRefresh() {
    this.refreshData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const res = await api_account.getAccountList();
        if (res.code === 200 && res.data) {
          this.accountList = res.data;
          this.totalBalance = this.accountList.reduce((sum, acc) => {
            return sum + parseFloat(acc.balance || 0);
          }, 0);
        }
      } catch (e) {
        console.error("加载失败:", e);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      } finally {
        this.loading = false;
        common_vendor.index.stopPullDownRefresh();
      }
    },
    refreshData() {
      this.loadData();
    },
    getAccountIcon(type) {
      const icons = {
        "微信": "💚",
        "支付宝": "💙",
        "股票": "📈",
        "银行卡": "🏦",
        "现金": "💵",
        "其他": "💰"
      };
      return icons[type] || "💰";
    },
    // 将账户类型从英文转换为中文
    getAccountTypeText(type) {
      const typeMap = {
        "wechat": "微信",
        "alipay": "支付宝",
        "stock": "股票",
        "bank": "银行卡",
        "cash": "现金",
        "other": "其他"
      };
      return typeMap[type] || type;
    },
    formatTime(timeStr) {
      if (!timeStr)
        return "-";
      const date = new Date(timeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hour = String(date.getHours()).padStart(2, "0");
      const minute = String(date.getMinutes()).padStart(2, "0");
      return `${year}-${month}-${day} ${hour}:${minute}`;
    },
    goToCreate() {
      common_vendor.index.navigateTo({ url: "/pages/account-form/account-form?type=create" });
    },
    goToDetail(id) {
      common_vendor.index.navigateTo({ url: `/pages/account-form/account-form?id=${id}` });
    },
    deleteAccount(account) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要删除这个账户吗？删除后无法恢复。",
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await api_account.deleteAccount(account.id);
              if (result.code === 200) {
                common_vendor.index.showToast({ title: "删除成功", icon: "success" });
                this.refreshData();
              }
            } catch (e) {
              console.error("删除失败:", e);
              common_vendor.index.showToast({ title: "删除失败", icon: "none" });
            }
          }
        }
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.t($data.totalBalance.toFixed(2)),
    b: common_vendor.t($data.accountList.length),
    c: common_vendor.f($data.accountList, (account, k0, i0) => {
      return {
        a: common_vendor.t($options.getAccountIcon(account.type)),
        b: common_vendor.t($options.getAccountTypeText(account.type)),
        c: common_vendor.t(parseFloat(account.balance).toFixed(2)),
        d: common_vendor.t($options.formatTime(account.updateTime)),
        e: `/pages/account-form/account-form?id=${account.id}`,
        f: common_vendor.o(($event) => $options.deleteAccount(account), account.id),
        g: account.id,
        h: common_vendor.o(($event) => $options.goToDetail(account.id), account.id)
      };
    }),
    d: $data.accountList.length === 0
  }, $data.accountList.length === 0 ? {
    e: common_vendor.o((...args) => $options.goToCreate && $options.goToCreate(...args))
  } : {}, {
    f: common_vendor.o((...args) => $options.goToCreate && $options.goToCreate(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-babc4371"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/account-list/account-list.vue"]]);
wx.createPage(MiniProgramPage);
