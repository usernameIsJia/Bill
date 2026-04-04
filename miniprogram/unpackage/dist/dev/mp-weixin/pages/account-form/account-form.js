"use strict";
const common_vendor = require("../../common/vendor.js");
const api_account = require("../../api/account.js");
const _sfc_main = {
  data() {
    return {
      id: null,
      isEdit: false,
      loading: false,
      typeOptions: [
        { label: "微信", value: "wechat", icon: "💚" },
        { label: "支付宝", value: "alipay", icon: "💙" },
        { label: "股票", value: "stock", icon: "📈" },
        { label: "其他", value: "other", icon: "📦" }
      ],
      showCustomInput: false,
      customType: "",
      form: {
        type: "",
        balance: "",
        remark: ""
      }
    };
  },
  onLoad(options) {
    if (options.type === "create") {
      this.isEdit = false;
    } else if (options.id) {
      this.id = options.id;
      this.isEdit = true;
      this.loadAccountDetail();
    }
  },
  methods: {
    async loadAccountDetail() {
      try {
        const res = await api_account.getAccountDetail(this.id);
        if (res.code === 200 && res.data) {
          const account = res.data;
          this.form.type = account.type;
          this.form.balance = String(account.balance);
          this.form.remark = account.remark || "";
          const predefinedTypes = this.typeOptions.map((item) => item.value);
          if (!predefinedTypes.includes(account.type)) {
            this.showCustomInput = true;
            this.customType = account.type;
          }
        }
      } catch (e) {
        console.error("加载详情失败:", e);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      }
    },
    selectType(type) {
      this.form.type = type;
      if (type === "other") {
        this.showCustomInput = true;
        this.customType = "";
      } else {
        this.showCustomInput = false;
        this.customType = "";
      }
    },
    async handleSubmit() {
      if (!this.form.type) {
        common_vendor.index.showToast({ title: "请选择账户类型", icon: "none" });
        return;
      }
      if (this.form.type === "other" && !this.customType.trim()) {
        common_vendor.index.showToast({ title: "请输入账户类型", icon: "none" });
        return;
      }
      if (!this.form.balance || parseFloat(this.form.balance) < 0) {
        common_vendor.index.showToast({ title: "请输入有效的初始余额", icon: "none" });
        return;
      }
      this.loading = true;
      try {
        const submitData = {
          type: this.form.type === "other" ? this.customType.trim() : this.form.type,
          balance: parseFloat(this.form.balance),
          remark: this.form.remark
        };
        let result;
        if (this.isEdit) {
          result = await api_account.updateAccount(this.id, submitData);
        } else {
          result = await api_account.createAccount(submitData);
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
    a: common_vendor.f($data.typeOptions, (item, k0, i0) => {
      return {
        a: common_vendor.t(item.icon),
        b: common_vendor.t(item.label),
        c: common_vendor.n($data.form.type === item.value ? "text-white" : ""),
        d: item.value,
        e: common_vendor.n($data.form.type === item.value ? "type-item-active" : ""),
        f: common_vendor.o(($event) => $options.selectType(item.value), item.value)
      };
    }),
    b: $data.showCustomInput
  }, $data.showCustomInput ? {
    c: $data.customType,
    d: common_vendor.o(($event) => $data.customType = $event.detail.value)
  } : {}, {
    e: $data.form.balance,
    f: common_vendor.o(($event) => $data.form.balance = $event.detail.value),
    g: $data.form.remark,
    h: common_vendor.o(($event) => $data.form.remark = $event.detail.value),
    i: common_vendor.t($data.isEdit ? "保存修改" : "确认添加"),
    j: $data.loading,
    k: common_vendor.o((...args) => $options.handleSubmit && $options.handleSubmit(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-0c75e11a"], ["__file", "/Applications/wenjian/bolg/aiblog/miniprogram/pages/account-form/account-form.vue"]]);
wx.createPage(MiniProgramPage);
