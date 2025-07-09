<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="创建时间" prop="createTime" style="width: 100%;">
            <el-date-picker clearable v-model="queryParams.createTime" type="date" value-format="YYYY-MM-DD"
              placeholder="请选择创建时间" style="width: 100%;">
            </el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="包材编码" prop="materialCode" style="width: 100%;">
            <el-input v-model="queryParams.materialCode" placeholder="请输入包材编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="规格" prop="specs" style="width: 100%;">
            <el-input v-model="queryParams.specs" placeholder="请输入规格" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="起订量" prop="minMum" style="width: 100%;">
            <el-input v-model="queryParams.minMum" placeholder="请输入起订量" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="采购报价" prop="purchasePrice" style="width: 100%;">
            <el-input v-model="queryParams.purchasePrice" placeholder="请输入采购报价" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="阶梯量" prop="stepQuantity" style="width: 100%;">
            <el-input v-model="queryParams.stepQuantity" placeholder="请输入阶梯量" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="报价" prop="quotePrice" style="width: 100%;">
            <el-input v-model="queryParams.quotePrice" placeholder="请输入报价" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <!--     <el-row :gutter="10" class="mb8">
  
           <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleReport">批量提交</el-button>
      </el-col> <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['cost:inpackprice:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['cost:inpackprice:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['cost:inpackprice:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['cost:inpackprice:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>-->
    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable"
      @selection-change="handleSelectionChange" ref="tableRef">
      <template #productColumn>
        <el-table-column label="操作" align="center" width="120" fixed="right">
          <template #default="scope">
            <!-- <el-button link type="primary" @click="handleAddQuote(scope.row)">新增报价</el-button> -->
            <el-button link type="primary" @click="handleViewQuote(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </calculationTable>

    <!-- 添加或修改外包材报价对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body draggable destroy-on-close>
      <el-form ref="outpackpriceRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="包材编码" prop="materialCode">
          <el-input v-model="form.materialCode" placeholder="请输入包材编码" />
        </el-form-item>
        <el-form-item label="包材名称" prop="materialName">
          <el-input v-model="form.materialName" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="规格" prop="specs">
          <el-input v-model="form.specs" placeholder="请输入规格" />
        </el-form-item>
        <el-form-item label="起订量" prop="minMum">
          <el-input v-model="form.minMum" placeholder="请输入起订量" />
        </el-form-item>
        <el-form-item label="采购报价" prop="purchasePrice">
          <el-input v-model="form.purchasePrice" placeholder="请输入采购报价" />
        </el-form-item>
        <el-form-item label="阶梯量" prop="stepQuantity">
          <el-input v-model="form.stepQuantity" placeholder="请输入阶梯量" />
        </el-form-item>
        <el-form-item label="报价" prop="quotePrice">
          <el-input v-model="form.quotePrice" placeholder="请输入报价" />
        </el-form-item>
        <el-form-item label="报价背景" prop="quotePriceBackground">
          <el-input v-model="form.quotePriceBackground" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="apiName" @update="handleUpdate"
      @delete="handleDelete" @addQuote="handleAddQuote" ref="packPriceListRef">
    </packPriceListVue>
  </div>
</template>

<script setup name="Outpackprice">

import { listMain, getMain, delMain, addMain, updateMain, updateMainBatch, listDetails } from "@/api/cost/calculation/main.js";
import { listOutpackprice, getOutpackprice, delOutpackprice, addOutpackprice, updateOutpackprice } from "@/api/cost/outpackprice";
import calculationTable from "../componts/calculationTable.vue";
import packPriceListVue from "../componts/packPriceList.vue";
const { proxy } = getCurrentInstance();

const outpackpriceList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const apiNameTable = ref(listMain)
const apiName = ref(listOutpackprice)
const packPriceListRef = ref(null)
const packPriceList = ref({
  open: false
})
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    createTime: null,
    approvalDetailsId: null,
    materialCode: null,
    materialName: null,
    specs: null,
    minMum: null,
    purchasePrice: null,
    stepQuantity: null,
    quotePrice: null,
    quotePriceBackground: null,
    remark: null,
  },
  rules: {
    materialName: [
      { required: true, message: "包材名称不能为空", trigger: "blur" }
    ],
    specs: [
      { required: true, message: "规格不能为空", trigger: "blur" }
    ],
    minMum: [
      { required: true, message: "起订量不能为空", trigger: "blur" },
      {
        validator: (rule, value, callback) => {
          const regex = /^(?:\d+(?:\.\d{1,3})?)?$/; // 正则表达式，匹配整数或两位小数
          if (!regex.test(value)) {
            callback(new Error('只能输入数字格式，小数保留三位'));
          } else {
            callback()
          }
        }
      }
    ],
    purchasePrice: [
      { required: true, message: "采购报价不能为空", trigger: "blur" },
      {
        validator: (rule, value, callback) => {
          const regex = /^(?:\d+(?:\.\d{1,3})?)?$/; // 正则表达式，匹配整数或两位小数
          if (!regex.test(value)) {
            callback(new Error('只能输入数字格式，小数保留三位'));
          } else {
            callback()
          }
        }
      }
    ],
    quotePriceBackground: [
      { required: true, message: "报价背景不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询外包材报价列表 */
function getList () {
  loading.value = true;
  listOutpackprice(queryParams.value).then(response => {
    outpackpriceList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel () {
  open.value = false;
  reset();
}

// 表单重置
function reset () {
  form.value = {
    id: null,
    createTime: null,
    approvalDetailsId: null,
    materialCode: null,
    materialName: null,
    specs: null,
    minMum: null,
    purchasePrice: null,
    stepQuantity: null,
    quotePrice: null,
    quotePriceBackground: null,
    remark: null,
    createBy: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  };
  proxy.resetForm("outpackpriceRef");
}

/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery () {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd () {
  reset();
  open.value = true;
  title.value = "添加外包材报价";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getOutpackprice(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改外包材报价";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["outpackpriceRef"].validate(valid => {
    if (valid) {
      console.log("提交表单数据：", form.value);
      if (form.value.id != null) {
        updateOutpackprice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          packPriceListRef.value.getList();
        });
      } else {
        console.log("进入数据添加方法", packPriceList.value.id);
        form.value.approvalDetailsId = packPriceList.value.id
        addOutpackprice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          packPriceListRef.value.getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除外包材报价编号为"' + _ids + '"的数据项？').then(function () {
    return delOutpackprice(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/outpackprice/export', {
    ...queryParams.value
  }, `outpackprice_${new Date().getTime()}.xlsx`)
}
function handleReport () {

}
function handleAddQuote () {
  reset();
  open.value = true;
  title.value = "添加外包材报价";
}
function handleViewQuote (row) {
  packPriceList.value.open = true;
  packPriceList.value.id = row.id;
}
getList();
</script>