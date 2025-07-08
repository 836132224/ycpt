<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker clearable v-model="queryParams.createTime" type="date" value-format="YYYY-MM-DD"
          placeholder="请选择创建时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="审批明细表ID" prop="approvalDetailsId">
        <el-input v-model="queryParams.approvalDetailsId" placeholder="请输入审批明细表ID" clearable
          @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="包材编码" prop="materialCode">
        <el-input v-model="queryParams.materialCode" placeholder="请输入包材编码" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="规格" prop="specs">
        <el-input v-model="queryParams.specs" placeholder="请输入规格" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="起订量" prop="minMum">
        <el-input v-model="queryParams.minMum" placeholder="请输入起订量" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="采购报价" prop="purchasePrice">
        <el-input v-model="queryParams.purchasePrice" placeholder="请输入采购报价" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="阶梯量" prop="stepQuantity">
        <el-input v-model="queryParams.stepQuantity" placeholder="请输入阶梯量" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="报价" prop="quotePrice">
        <el-input v-model="queryParams.quotePrice" placeholder="请输入报价" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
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
    </el-row>
    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable"
      @selection-change="handleSelectionChange" ref="tableRef">
      <template #tableColumn>
        <el-table-column label="自定义操作" align="center" width="150">
          <template #default="scope">
            测试
          </template>
        </el-table-column>
      </template>
      <template #productColumn>
        <el-table-column label="操作" align="center" width="120">
          <template #default="scope">
            操作
          </template>
        </el-table-column>
      </template>
    </calculationTable>

    <!-- 添加或修改内包材报价对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="inpackpriceRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="审批明细表ID" prop="approvalDetailsId">
          <el-input v-model="form.approvalDetailsId" placeholder="请输入审批明细表ID" />
        </el-form-item>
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
  </div>
</template>

<script setup name="Inpackprice">
import { listMain, getMain, delMain, addMain, updateMain, updateMainBatch, listDetails } from "@/api/cost/calculation/main.js";
import { listInpackprice, getInpackprice, delInpackprice, addInpackprice, updateInpackprice } from "@/api/cost/inpackprice";
import calculationTable from "../componts/calculationTable.vue";
const { proxy } = getCurrentInstance();

const inpackpriceList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const apiNameTable = ref(listMain)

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

    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    updateBy: [
      { required: true, message: "更新人不能为空", trigger: "blur" }
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" }
    ],
    delFlag: [
      { required: true, message: "删除标识不能为空", trigger: "blur" }
    ],
    def1: [
      { required: true, message: "预留字段1不能为空", trigger: "blur" }
    ],
    def2: [
      { required: true, message: "预留字段2不能为空", trigger: "blur" }
    ],
    def3: [
      { required: true, message: "预留字段3不能为空", trigger: "blur" }
    ],
    def4: [
      { required: true, message: "预留字段4不能为空", trigger: "blur" }
    ],
    def5: [
      { required: true, message: "预留字段5不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询内包材报价列表 */
function getList () {
  loading.value = true;
  listInpackprice(queryParams.value).then(response => {
    inpackpriceList.value = response.rows;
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
  proxy.resetForm("inpackpriceRef");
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
  title.value = "添加内包材报价";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getInpackprice(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改内包材报价";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["inpackpriceRef"].validate(valid => {
    if (valid) {
      console.log("提交表单数据：", form.value);
      if (form.value.id != null) {
        updateInpackprice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        console.log("进入数据添加方法");
        addInpackprice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除内包材报价编号为"' + _ids + '"的数据项？').then(function () {
    return delInpackprice(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/inpackprice/export', {
    ...queryParams.value
  }, `inpackprice_${new Date().getTime()}.xlsx`)
}

getList();
</script>
