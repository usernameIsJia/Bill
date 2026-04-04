"use strict";
const common_vendor = require("../../common/vendor.js");
const api_bill = require("../../api/bill.js");
const api_account = require("../../api/account.js");
const _sfc_main = {
  data() {
    return {
      id: null,
      isEdit: false,
      loading: false,
      typeIndex: 0,
      form: {
        type: "expense",
        source: "",
        sourceCustom: "",
        accountId: "",
        amount: "",
        remark: ""
      },
      sourceOptions: [
        { label: "餐饮", value: "餐饮" },
        { label: "交通", value: "交通" },
        { label: "购物", value: "购物" },
        { label: "娱乐", value: "娱乐" },
        { label: "医疗", value: "医疗" },
        { label: "房租", value: "房租" },
        { label: "水费", value: "水费" },
        { label: "电费", value: "电费" },
        { label: "其他", value: "其他" }
      ],
      sourceIndex: 0,
      showCustomSource: false,
      accountList: [],
      selectedAccount: null
    };
  },
  onLoad(options) {
    if (options.type === "create") {
      this.isEdit = false;
    } else if (options.id) {
      this.id = options.id;
      this.isEdit = true;
      this.loadBillDetail();
    }
    this.loadAccountList();
  },
  methods: {
    handleThemeChange(data) {
      const { themeKey, theme } = data;
      this.currentTheme = themeKey;
      this.applyTheme(themeKey);
    },
    applyTheme(themeKey) {
      const app = getApp();
      const theme = app.globalData.themes[themeKey];
      if (theme) {
        this.themeStyles = `
          page {
            --bg-primary: ${theme.bgDark};
            --bg-card: ${theme.bgCard};
            --text-primary: ${theme.textPrimary};
            --text-secondary: ${theme.textSecondary};
            --color-primary: ${theme.primary};
          }
        `;
      }
    },
    async loadBillDetail() {
      try {
        const res = await api_bill.getBillDetail(this.id);
        if (res.code === 200 && res.data) {
          const bill = res.data;
          this.form.type = bill.type;
          this.form.amount = String(bill.amount);
          this.form.remark = bill.remark || "";
          this.form.accountId = bill.accountId;
          const sourceIdx = this.sourceOptions.findIndex((item) => item.value === bill.source);
          if (sourceIdx >= 0) {
            this.sourceIndex = sourceIdx;
            this.form.source = bill.source;
            this.showCustomSource = bill.source === "其他";
            if (this.showCustomSource) {
              this.form.sourceCustom = bill.sourceCustom || "";
            }
          }
          if (bill.accountId) {
            const account = this.accountList.find((a) => a.id === bill.accountId);
            if (account) {
              this.selectedAccount = account;
            }
          }
        }
      } catch (e) {
        console.error("加载详情失败:", e);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      }
    },
    async loadAccountList() {
      try {
        const res = await api_account.getAccountList();
        if (res.code === 200 && res.data) {
          this.accountList = res.data.map((acc) => ({
            ...acc,
            name: `${acc.type} (余额：¥${parseFloat(acc.balance).toFixed(2)})`
          }));
          if (this.accountList.length === 0 && !this.isEdit) {
            common_vendor.index.showModal({
              title: "提示",
              content: "暂无可用账户，请先创建账户后再添加账单",
              showCancel: false,
              success: () => {
                common_vendor.index.navigateBack();
              }
            });
          }
        }
      } catch (e) {
        console.error("加载账户列表失败:", e);
      }
    },
    onSourceChange(e) {
      this.sourceIndex = e.detail.value;
      const selected = this.sourceOptions[this.sourceIndex];
      this.form.source = selected.value;
      this.showCustomSource = selected.value === "其他";
      if (!this.showCustomSource) {
        this.form.sourceCustom = "";
      }
    },
    onAccountChange(e) {
      const index = e.detail.value;
      this.selectedAccount = this.accountList[index];
      this.form.accountId = this.selectedAccount.id;
    },
    async handleSubmit() {
      if (!this.form.amount || parseFloat(this.form.amount) <= 0) {
        common_vendor.index.showToast({ title: "请输入有效金额", icon: "none" });
        return;
      }
      if (!this.form.accountId) {
        common_vendor.index.showToast({ title: "请选择关联账户", icon: "none" });
        return;
      }
      if (this.form.source === "其他" && !this.form.sourceCustom) {
        common_vendor.index.showToast({ title: "请输入自定义来源", icon: "none" });
        return;
      }
      this.loading = true;
      try {
        const submitData = {
          type: this.form.type,
          source: this.form.source,
          sourceCustom: this.form.source === "其他" ? this.form.sourceCustom : "",
          accountId: parseInt(this.form.accountId),
          amount: parseFloat(this.form.amount),
          remark: this.form.remark
        };
        let result;
        if (this.isEdit) {
          result = await api_bill.updateBill(this.id, submitData);
        } else {
          result = await api_bill.createBill(submitData);
        }
        if (result.code === 200) {
          common_vendor.index.showToast({
            title: this.isEdit ? "修改成功" : "添加成功",
            icon: "success"
          });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 1500);
        }
      } catch (e) {
        console.error("提交失败:", e);
        common_vendor.index.showToast({ title: "操作失败", icon: "none" });
      } finally {
        this.loading = false;
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.n($data.form.type === 1 ? "text-white" : "text-danger"),
    b: common_vendor.n($data.form.type === 1 ? "text-white" : "text-danger"),
    c: common_vendor.n($data.form.type === 1 ? "type-btn-active" : ""),
    d: common_vendor.o(($event) => $data.form.type = 1),
    e: common_vendor.n($data.form.type === 2 ? "text-white" : "text-success"),
    f: common_vendor.n($data.form.type === 2 ? "text-white" : "text-success"),
    g: common_vendor.n($data.form.type === 2 ? "type-btn-active" : ""),
    h: common_vendor.o(($event) => $data.form.type = 2),
    i: common_vendor.t($data.sourceOptions[$data.sourceIndex].label),
    j: $data.sourceOptions,
    k: common_vendor.o((...args) => $options.onSourceChange && $options.onSourceChange(...args)),
    l: $data.showCustomSource
  }, $data.showCustomSource ? {
    m: $data.form.sourceCustom,
    n: common_vendor.o(($event) => $data.form.sourceCustom = $event.detail.value)
  } : {}, {
    o: $data.selectedAccount
  }, $data.selectedAccount ? {
    p: common_vendor.t($data.selectedAccount.name),
    q: common_vendor.t(parseFloat($data.selectedAccount.balance).toFixed(2))
  } : {}, {
    r: $data.accountList,
    s: common_vendor.o((...args) => $options.onAccountChange && $options.onAccountChange(...args)),
    t: $data.form.amount,
    v: common_vendor.o(($event) => $data.form.amount = $event.detail.value),
    w: $data.form.remark,
    x: common_vendor.o(($event) => $data.form.remark = $event.detail.value),
    y: common_vendor.t($data.isEdit ? "保存修改" : "确认添加"),
    z: $data.loading,
    A: common_vendor.o((...args) => $options.handleSubmit && $options.handleSubmit(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-0271d48d"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/bill-form/bill-form.vue"]]);
wx.createPage(MiniProgramPage);
