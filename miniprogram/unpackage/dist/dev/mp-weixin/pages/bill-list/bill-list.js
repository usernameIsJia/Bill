"use strict";
const common_vendor = require("../../common/vendor.js");
const api_bill = require("../../api/bill.js");
const _sfc_main = {
  data() {
    return {
      billList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      hasMore: true,
      loading: false,
      typeIndex: 0,
      filterType: null,
      startDate: "",
      endDate: "",
      typeOptions: [
        { label: "全部", value: null },
        { label: "支出", value: 1 },
        { label: "收入", value: 2 }
      ]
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
  onReachBottom() {
    this.loadMore();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        };
        if (this.filterType !== null && this.filterType !== void 0) {
          params.type = this.filterType;
        }
        if (this.startDate) {
          params.startDate = this.startDate;
        }
        if (this.endDate) {
          params.endDate = this.endDate;
        }
        console.log("查询参数:", params);
        const res = await api_bill.getBillPage(params);
        console.log("查询结果:", res);
        if (res.code === 200 && res.data) {
          if (this.pageNum === 1) {
            this.billList = res.data.list || [];
          } else {
            this.billList = [...this.billList, ...res.data.list || []];
          }
          this.total = res.data.total || 0;
          this.hasMore = this.billList.length < this.total;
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
      this.pageNum = 1;
      this.billList = [];
      this.hasMore = true;
      this.loadData();
    },
    searchData() {
      this.refreshData();
    },
    loadMore() {
      if (!this.loading && this.hasMore) {
        this.pageNum++;
        this.loadData();
      }
    },
    resetFilter() {
      this.typeIndex = 0;
      this.filterType = null;
      this.startDate = "";
      this.endDate = "";
      this.refreshData();
    },
    onTypeChange(e) {
      this.typeIndex = e.detail.value;
      const selectedValue = this.typeOptions[this.typeIndex].value;
      this.filterType = selectedValue === null ? null : selectedValue;
      console.log("类型选择:", {
        typeIndex: this.typeIndex,
        selectedValue,
        filterType: this.filterType
      });
      this.searchData();
    },
    onStartDateChange(e) {
      this.startDate = e.detail.value;
      console.log("开始日期:", this.startDate);
      this.searchData();
    },
    onEndDateChange(e) {
      this.endDate = e.detail.value;
      console.log("结束日期:", this.endDate);
      this.searchData();
    },
    getSourceName(bill) {
      if (bill.source === "其他" && bill.sourceCustom) {
        return bill.sourceCustom;
      }
      return bill.source || "-";
    },
    getAccountName(bill) {
      const accountTypeMap = {
        "wechat": "微信",
        "alipay": "支付宝",
        "stock": "股票",
        "bank": "银行卡",
        "cash": "现金",
        "other": "其他"
      };
      if (bill.accountName) {
        if (accountTypeMap[bill.accountName]) {
          return accountTypeMap[bill.accountName];
        }
        return bill.accountName;
      }
      if (!bill.accountId) {
        return "未关联";
      }
      return `账户${bill.accountId}`;
    },
    formatTime(timeStr) {
      if (!timeStr)
        return "";
      const date = new Date(timeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hour = String(date.getHours()).padStart(2, "0");
      const minute = String(date.getMinutes()).padStart(2, "0");
      return `${year}-${month}-${day} ${hour}:${minute}`;
    },
    goToCreate() {
      common_vendor.index.navigateTo({ url: "/pages/bill-form/bill-form?type=create" });
    },
    goToDetail(id) {
      common_vendor.index.navigateTo({ url: `/pages/bill-form/bill-form?id=${id}` });
    },
    deleteBill(bill) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要删除这条账单吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await api_bill.deleteBill(bill.id);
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
    a: common_vendor.t($data.typeOptions[$data.typeIndex].label),
    b: $data.typeOptions,
    c: common_vendor.o((...args) => $options.onTypeChange && $options.onTypeChange(...args)),
    d: common_vendor.t($data.startDate || "开始日期"),
    e: $data.startDate,
    f: common_vendor.o((...args) => $options.onStartDateChange && $options.onStartDateChange(...args)),
    g: common_vendor.t($data.endDate || "结束日期"),
    h: $data.endDate,
    i: common_vendor.o((...args) => $options.onEndDateChange && $options.onEndDateChange(...args)),
    j: common_vendor.o((...args) => $options.resetFilter && $options.resetFilter(...args)),
    k: common_vendor.o((...args) => $options.searchData && $options.searchData(...args)),
    l: $data.loading
  }, $data.loading ? {} : $data.billList.length === 0 ? {} : common_vendor.e({
    n: common_vendor.f($data.billList, (bill, k0, i0) => {
      return common_vendor.e({
        a: common_vendor.t($options.getSourceName(bill)),
        b: common_vendor.t(bill.type === 1 ? "支出" : "收入"),
        c: common_vendor.n(bill.type === 1 ? "bill-expense" : "bill-income"),
        d: common_vendor.t($options.getAccountName(bill)),
        e: common_vendor.t(bill.type === 1 ? "-" : "+"),
        f: common_vendor.t(parseFloat(bill.amount).toFixed(2)),
        g: common_vendor.n(bill.type === 1 ? "text-danger" : "text-success"),
        h: bill.remark
      }, bill.remark ? {
        i: common_vendor.t(bill.remark)
      } : {}, {
        j: common_vendor.t($options.formatTime(bill.createTime)),
        k: `/pages/bill-form/bill-form?id=${bill.id}`,
        l: common_vendor.o(($event) => $options.deleteBill(bill), bill.id),
        m: bill.id,
        n: common_vendor.o(($event) => $options.goToDetail(bill.id), bill.id)
      });
    }),
    o: $data.hasMore
  }, $data.hasMore ? {} : {}), {
    m: $data.billList.length === 0,
    p: common_vendor.o((...args) => $options.loadMore && $options.loadMore(...args)),
    q: common_vendor.o((...args) => $options.goToCreate && $options.goToCreate(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-9ae13bdf"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/bill-list/bill-list.vue"]]);
wx.createPage(MiniProgramPage);
