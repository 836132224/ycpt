<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="客户名称" prop="customerName" style="width: 100%;">
            <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="终端渠道" prop="channel" style="width: 100%;">
            <el-input v-model="queryParams.channel" placeholder="请输入终端渠道" clearable @keyup.enter="handleQuery" />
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

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['system:ratioMap:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['system:ratioMap:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:ratioMap:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:ratioMap:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="ratioMapList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="客户名称" align="center" prop="customerName" />
      <el-table-column label="终端渠道" align="center" prop="channel" />
      <el-table-column label="一级分销商毛保比例" align="center" prop="dealerGrossPercent">
        <template #default="scope">
          {{ (scope.row.dealerGrossPercent * 100).toFixed(0) }}%
        </template>
      </el-table-column>
      <el-table-column label="是否有二级渠道" align="center" prop="def1">
        <template #default="scope">
          {{ scope.row.def1 == '0' ? '是' : scope.row.def1 == '1' ? '否' : '' }}
        </template>
      </el-table-column>
      <el-table-column label="分销综合毛保比例" align="center" prop="def2">
        <template #default="scope">
          {{ (scope.row.def2 * 100).toFixed(0) }}%
        </template>
      </el-table-column>
      <el-table-column label="二级渠道商毛保比例" align="center" prop="def3">
        <template #default="scope">
          {{ (scope.row.def3 * 100).toFixed(0) }}%
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:ratioMap:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:ratioMap:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改分销毛保比例映射对话框 -->
    <el-dialog :title="title" v-model="open" width="50%" append-to-body draggable destroy-on-close>
      <el-form ref="ratioMapRef" :model="form" :rules="rules" label-width="150px">
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="终端渠道" prop="channel">
          <el-input v-model="form.channel" placeholder="请输入终端渠道" />
        </el-form-item>
        <el-form-item label="一级分销商毛保比例" prop="dealerGrossPercent">
          <el-input v-model="form.dealerGrossPercent" placeholder="请输入一级分销商毛保比例" type="number">
            <template #append>%</template>
          </el-input>
        </el-form-item>
        <el-form-item label="是否有二级渠道" prop="def1">
          <el-select v-model="form.def1" placeholder="请选择是否有二级渠道">
            <el-option label="是" value="0" />
            <el-option label="否" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="分销综合毛保比例" prop="def2">
          <el-input v-model="form.def2" placeholder="请输入分销综合毛保比例" type="number">
            <template #append>%</template>
          </el-input>
        </el-form-item>
        <el-form-item label="二级渠道商毛保比例" prop="def3">
          <el-input v-model="form.def3" placeholder="请输入二级渠道商毛保比例" type="number">
            <template #append>%</template>
          </el-input>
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

<script setup name="RatioMap">
import { listRatioMap, getRatioMap, delRatioMap, addRatioMap, updateRatioMap } from "@/api/system/ratioMap";

const { proxy } = getCurrentInstance();

const ratioMapList = ref([]);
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
    customerName: null,
    channel: null,
    dealerGrossPercent: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
  rules: {
    customerName: [
      { required: true, message: "客户名称不能为空", trigger: "blur" }
    ],
    channel: [
      { required: true, message: "终端渠道不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询分销毛保比例映射列表 */
function getList () {
  loading.value = true;
  listRatioMap(queryParams.value).then(response => {
    ratioMapList.value = response.rows;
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
    customerName: null,
    channel: null,
    dealerGrossPercent: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    remark: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  };
  proxy.resetForm("ratioMapRef");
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
  title.value = "添加分销毛保比例映射";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getRatioMap(_id).then(response => {
    form.value = response.data;
    form.value.dealerGrossPercent = Number(form.value.dealerGrossPercent * 100).toFixed(0)
    form.value.def2 = Number(form.value.def2 * 100).toFixed(0);
    form.value.def3 = Number(form.value.def3 * 100).toFixed(0);
    open.value = true;
    title.value = "修改分销毛保比例映射";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["ratioMapRef"].validate(valid => {
    if (valid) {
      form.value.dealerGrossPercent = Number(form.value.dealerGrossPercent / 100).toFixed(2)
      form.value.def2 = Number(form.value.def2 / 100).toFixed(2)
      form.value.def3 = Number(form.value.def3 / 100).toFixed(2)
      if (form.value.id != null) {
        updateRatioMap(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addRatioMap(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除此数据项？').then(function () {
    return delRatioMap(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('system/ratioMap/export', {
    ...queryParams.value
  }, `ratioMap_${new Date().getTime()}.xlsx`)
}

getList();
</script>
