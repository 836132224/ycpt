<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker clearable
          v-model="queryParams.createTime"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择创建时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="审批明细表ID" prop="approvalDetailsId">
        <el-input
          v-model="queryParams.approvalDetailsId"
          placeholder="请输入审批明细表ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="零售价" prop="msrp">
        <el-input
          v-model="queryParams.msrp"
          placeholder="请输入零售价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="原料成本" prop="rawMaterialCost">
        <el-input
          v-model="queryParams.rawMaterialCost"
          placeholder="请输入原料成本"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="包材成本" prop="packMaterialCost">
        <el-input
          v-model="queryParams.packMaterialCost"
          placeholder="请输入包材成本"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="内包材成本" prop="inPackMaterialCost">
        <el-input
          v-model="queryParams.inPackMaterialCost"
          placeholder="请输入内包材成本"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="外包材成本" prop="outPackMaterialCost">
        <el-input
          v-model="queryParams.outPackMaterialCost"
          placeholder="请输入外包材成本"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="直接人工" prop="directLabor">
        <el-input
          v-model="queryParams.directLabor"
          placeholder="请输入直接人工"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="制造费用" prop="manufacturingCost">
        <el-input
          v-model="queryParams.manufacturingCost"
          placeholder="请输入制造费用"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="成本合计" prop="totalCost">
        <el-input
          v-model="queryParams.totalCost"
          placeholder="请输入成本合计"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="原料占比" prop="rawMaterialPer">
        <el-input
          v-model="queryParams.rawMaterialPer"
          placeholder="请输入原料占比"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="包材成本占比" prop="packMaterialPer">
        <el-input
          v-model="queryParams.packMaterialPer"
          placeholder="请输入包材成本占比"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="直接人工占比" prop="directLaborPer">
        <el-input
          v-model="queryParams.directLaborPer"
          placeholder="请输入直接人工占比"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="制造费用占比" prop="manufacturingPer">
        <el-input
          v-model="queryParams.manufacturingPer"
          placeholder="请输入制造费用占比"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="原料占零售价比例" prop="rawMaterialPricePer">
        <el-input
          v-model="queryParams.rawMaterialPricePer"
          placeholder="请输入原料占零售价比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="包材占零售价比例" prop="packMaterialPricePer">
        <el-input
          v-model="queryParams.packMaterialPricePer"
          placeholder="请输入包材占零售价比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="直接人工占零售价比例" prop="directLaborPricePer">
        <el-input
          v-model="queryParams.directLaborPricePer"
          placeholder="请输入直接人工占零售价比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段1" prop="def1">
        <el-input
          v-model="queryParams.def1"
          placeholder="请输入预留字段1"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段2" prop="def2">
        <el-input
          v-model="queryParams.def2"
          placeholder="请输入预留字段2"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段3" prop="def3">
        <el-input
          v-model="queryParams.def3"
          placeholder="请输入预留字段3"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段4" prop="def4">
        <el-input
          v-model="queryParams.def4"
          placeholder="请输入预留字段4"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段5" prop="def5">
        <el-input
          v-model="queryParams.def5"
          placeholder="请输入预留字段5"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['cost:resultprice:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['cost:resultprice:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['cost:resultprice:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['cost:resultprice:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="resultpriceList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审批明细表ID" align="center" prop="approvalDetailsId" />
      <el-table-column label="零售价" align="center" prop="msrp" />
      <el-table-column label="原料成本" align="center" prop="rawMaterialCost" />
      <el-table-column label="包材成本" align="center" prop="packMaterialCost" />
      <el-table-column label="内包材成本" align="center" prop="inPackMaterialCost" />
      <el-table-column label="外包材成本" align="center" prop="outPackMaterialCost" />
      <el-table-column label="直接人工" align="center" prop="directLabor" />
      <el-table-column label="制造费用" align="center" prop="manufacturingCost" />
      <el-table-column label="成本合计" align="center" prop="totalCost" />
      <el-table-column label="原料占比" align="center" prop="rawMaterialPer" />
      <el-table-column label="包材成本占比" align="center" prop="packMaterialPer" />
      <el-table-column label="直接人工占比" align="center" prop="directLaborPer" />
      <el-table-column label="制造费用占比" align="center" prop="manufacturingPer" />
      <el-table-column label="原料占零售价比例" align="center" prop="rawMaterialPricePer" />
      <el-table-column label="包材占零售价比例" align="center" prop="packMaterialPricePer" />
      <el-table-column label="直接人工占零售价比例" align="center" prop="directLaborPricePer" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['cost:resultprice:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['cost:resultprice:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改测算结果对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="resultpriceRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主键ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入主键ID" />
        </el-form-item>
        <el-form-item label="审批明细表ID" prop="approvalDetailsId">
          <el-input v-model="form.approvalDetailsId" placeholder="请输入审批明细表ID" />
        </el-form-item>
        <el-form-item label="零售价" prop="msrp">
          <el-input v-model="form.msrp" placeholder="请输入零售价" />
        </el-form-item>
        <el-form-item label="原料成本" prop="rawMaterialCost">
          <el-input v-model="form.rawMaterialCost" placeholder="请输入原料成本" />
        </el-form-item>
        <el-form-item label="包材成本" prop="packMaterialCost">
          <el-input v-model="form.packMaterialCost" placeholder="请输入包材成本" />
        </el-form-item>
        <el-form-item label="内包材成本" prop="inPackMaterialCost">
          <el-input v-model="form.inPackMaterialCost" placeholder="请输入内包材成本" />
        </el-form-item>
        <el-form-item label="外包材成本" prop="outPackMaterialCost">
          <el-input v-model="form.outPackMaterialCost" placeholder="请输入外包材成本" />
        </el-form-item>
        <el-form-item label="直接人工" prop="directLabor">
          <el-input v-model="form.directLabor" placeholder="请输入直接人工" />
        </el-form-item>
        <el-form-item label="制造费用" prop="manufacturingCost">
          <el-input v-model="form.manufacturingCost" placeholder="请输入制造费用" />
        </el-form-item>
        <el-form-item label="成本合计" prop="totalCost">
          <el-input v-model="form.totalCost" placeholder="请输入成本合计" />
        </el-form-item>
        <el-form-item label="原料占比" prop="rawMaterialPer">
          <el-input v-model="form.rawMaterialPer" placeholder="请输入原料占比" />
        </el-form-item>
        <el-form-item label="包材成本占比" prop="packMaterialPer">
          <el-input v-model="form.packMaterialPer" placeholder="请输入包材成本占比" />
        </el-form-item>
        <el-form-item label="直接人工占比" prop="directLaborPer">
          <el-input v-model="form.directLaborPer" placeholder="请输入直接人工占比" />
        </el-form-item>
        <el-form-item label="制造费用占比" prop="manufacturingPer">
          <el-input v-model="form.manufacturingPer" placeholder="请输入制造费用占比" />
        </el-form-item>
        <el-form-item label="原料占零售价比例" prop="rawMaterialPricePer">
          <el-input v-model="form.rawMaterialPricePer" placeholder="请输入原料占零售价比例" />
        </el-form-item>
        <el-form-item label="包材占零售价比例" prop="packMaterialPricePer">
          <el-input v-model="form.packMaterialPricePer" placeholder="请输入包材占零售价比例" />
        </el-form-item>
        <el-form-item label="直接人工占零售价比例" prop="directLaborPricePer">
          <el-input v-model="form.directLaborPricePer" placeholder="请输入直接人工占零售价比例" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="删除标识" prop="delFlag">
          <el-input v-model="form.delFlag" placeholder="请输入删除标识" />
        </el-form-item>
        <el-form-item label="预留字段1" prop="def1">
          <el-input v-model="form.def1" placeholder="请输入预留字段1" />
        </el-form-item>
        <el-form-item label="预留字段2" prop="def2">
          <el-input v-model="form.def2" placeholder="请输入预留字段2" />
        </el-form-item>
        <el-form-item label="预留字段3" prop="def3">
          <el-input v-model="form.def3" placeholder="请输入预留字段3" />
        </el-form-item>
        <el-form-item label="预留字段4" prop="def4">
          <el-input v-model="form.def4" placeholder="请输入预留字段4" />
        </el-form-item>
        <el-form-item label="预留字段5" prop="def5">
          <el-input v-model="form.def5" placeholder="请输入预留字段5" />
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

<script setup name="Resultprice">
import { listResultprice, getResultprice, delResultprice, addResultprice, updateResultprice } from "@/api/cost/resultprice";

const { proxy } = getCurrentInstance();

const resultpriceList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    createTime: null,
    approvalDetailsId: null,
    msrp: null,
    rawMaterialCost: null,
    packMaterialCost: null,
    inPackMaterialCost: null,
    outPackMaterialCost: null,
    directLabor: null,
    manufacturingCost: null,
    totalCost: null,
    rawMaterialPer: null,
    packMaterialPer: null,
    directLaborPer: null,
    manufacturingPer: null,
    rawMaterialPricePer: null,
    packMaterialPricePer: null,
    directLaborPricePer: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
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

/** 查询测算结果列表 */
function getList() {
  loading.value = true;
  listResultprice(queryParams.value).then(response => {
    resultpriceList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    createTime: null,
    approvalDetailsId: null,
    msrp: null,
    rawMaterialCost: null,
    packMaterialCost: null,
    inPackMaterialCost: null,
    outPackMaterialCost: null,
    directLabor: null,
    manufacturingCost: null,
    totalCost: null,
    rawMaterialPer: null,
    packMaterialPer: null,
    directLaborPer: null,
    manufacturingPer: null,
    rawMaterialPricePer: null,
    packMaterialPricePer: null,
    directLaborPricePer: null,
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
  proxy.resetForm("resultpriceRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加测算结果";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getResultprice(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改测算结果";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["resultpriceRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateResultprice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addResultprice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除测算结果编号为"' + _ids + '"的数据项？').then(function() {
    return delResultprice(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('cost/resultprice/export', {
    ...queryParams.value
  }, `resultprice_${new Date().getTime()}.xlsx`)
}

getList();
</script>
