<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="审批编号" prop="approveNo">
        <el-input
          v-model="queryParams.approveNo"
          placeholder="请输入审批编号"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请部门ID" prop="approveDeptId">
        <el-input
          v-model="queryParams.approveDeptId"
          placeholder="请输入申请部门ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请部门名称" prop="approveDeptName">
        <el-input
          v-model="queryParams.approveDeptName"
          placeholder="请输入申请部门名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="渠道" prop="channel">
        <el-select v-model="queryParams.channel" placeholder="请选择渠道" clearable>
          <el-option
            v-for="dict in price_contract_channel"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="终端销售区域" prop="terminalSalesArea">
        <el-select v-model="queryParams.terminalSalesArea" placeholder="请选择终端销售区域" clearable>
          <el-option
            v-for="dict in price_contract_terminal_sales_area"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="最终评判结果" prop="finalJudgmentResult">
        <el-input
          v-model="queryParams.finalJudgmentResult"
          placeholder="请输入最终评判结果"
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
      <el-form-item label="预留字段6" prop="def6">
        <el-input
          v-model="queryParams.def6"
          placeholder="请输入预留字段6"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段7" prop="def7">
        <el-input
          v-model="queryParams.def7"
          placeholder="请输入预留字段7"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段8" prop="def8">
        <el-input
          v-model="queryParams.def8"
          placeholder="请输入预留字段8"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段9" prop="def9">
        <el-input
          v-model="queryParams.def9"
          placeholder="请输入预留字段9"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段10" prop="def10">
        <el-input
          v-model="queryParams.def10"
          placeholder="请输入预留字段10"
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
          v-hasPermi="['pricecontract:main:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['pricecontract:main:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['pricecontract:main:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['pricecontract:main:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mainList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键ID" align="center" prop="id" />
      <el-table-column label="审批编号" align="center" prop="approveNo" />
      <el-table-column label="申请部门ID" align="center" prop="approveDeptId" />
      <el-table-column label="申请部门名称" align="center" prop="approveDeptName" />
      <el-table-column label="渠道" align="center" prop="channel">
        <template #default="scope">
          <dict-tag :options="price_contract_channel" :value="scope.row.channel"/>
        </template>
      </el-table-column>
      <el-table-column label="终端销售区域" align="center" prop="terminalSalesArea">
        <template #default="scope">
          <dict-tag :options="price_contract_terminal_sales_area" :value="scope.row.terminalSalesArea"/>
        </template>
      </el-table-column>
      <el-table-column label="业务背景" align="center" prop="businessBackground" />
      <el-table-column label="最终评判结果" align="center" prop="finalJudgmentResult" />
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="预留字段6" align="center" prop="def6" />
      <el-table-column label="预留字段7" align="center" prop="def7" />
      <el-table-column label="预留字段8" align="center" prop="def8" />
      <el-table-column label="预留字段9" align="center" prop="def9" />
      <el-table-column label="预留字段10" align="center" prop="def10" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['pricecontract:main:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['pricecontract:main:remove']">删除</el-button>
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

    <!-- 添加或修改合同价格申请主表对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="mainRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="审批编号" prop="approveNo">
          <el-input v-model="form.approveNo" placeholder="请输入审批编号" />
        </el-form-item>
        <el-form-item label="申请部门ID" prop="approveDeptId">
          <el-input v-model="form.approveDeptId" placeholder="请输入申请部门ID" />
        </el-form-item>
        <el-form-item label="申请部门名称" prop="approveDeptName">
          <el-input v-model="form.approveDeptName" placeholder="请输入申请部门名称" />
        </el-form-item>
        <el-form-item label="渠道" prop="channel">
          <el-select v-model="form.channel" placeholder="请选择渠道">
            <el-option
              v-for="dict in price_contract_channel"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="终端销售区域" prop="terminalSalesArea">
          <el-select v-model="form.terminalSalesArea" placeholder="请选择终端销售区域">
            <el-option
              v-for="dict in price_contract_terminal_sales_area"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="业务背景" prop="businessBackground">
          <el-input v-model="form.businessBackground" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="最终评判结果" prop="finalJudgmentResult">
          <el-input v-model="form.finalJudgmentResult" placeholder="请输入最终评判结果" />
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
        <el-form-item label="预留字段6" prop="def6">
          <el-input v-model="form.def6" placeholder="请输入预留字段6" />
        </el-form-item>
        <el-form-item label="预留字段7" prop="def7">
          <el-input v-model="form.def7" placeholder="请输入预留字段7" />
        </el-form-item>
        <el-form-item label="预留字段8" prop="def8">
          <el-input v-model="form.def8" placeholder="请输入预留字段8" />
        </el-form-item>
        <el-form-item label="预留字段9" prop="def9">
          <el-input v-model="form.def9" placeholder="请输入预留字段9" />
        </el-form-item>
        <el-form-item label="预留字段10" prop="def10">
          <el-input v-model="form.def10" placeholder="请输入预留字段10" />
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

<script setup name="Main">
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricecontract/main";

const { proxy } = getCurrentInstance();
const { price_contract_channel, price_contract_terminal_sales_area } = proxy.useDict('price_contract_channel', 'price_contract_terminal_sales_area');

const mainList = ref([]);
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
    approveNo: null,
    approveDeptId: null,
    approveDeptName: null,
    channel: null,
    terminalSalesArea: null,
    businessBackground: null,
    finalJudgmentResult: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null,
    def6: null,
    def7: null,
    def8: null,
    def9: null,
    def10: null
  },
  rules: {
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询合同价格申请主表列表 */
function getList() {
  loading.value = true;
  listMain(queryParams.value).then(response => {
    mainList.value = response.rows;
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
    approveNo: null,
    approveDeptId: null,
    approveDeptName: null,
    channel: null,
    terminalSalesArea: null,
    businessBackground: null,
    finalJudgmentResult: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null,
    def6: null,
    def7: null,
    def8: null,
    def9: null,
    def10: null
  };
  proxy.resetForm("mainRef");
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
  title.value = "添加合同价格申请主表";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getMain(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改合同价格申请主表";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["mainRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateMain(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addMain(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除合同价格申请主表编号为"' + _ids + '"的数据项？').then(function() {
    return delMain(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('pricecontract/main/export', {
    ...queryParams.value
  }, `main_${new Date().getTime()}.xlsx`)
}

getList();
</script>
