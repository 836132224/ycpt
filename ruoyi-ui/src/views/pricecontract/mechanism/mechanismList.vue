<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="100px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="渠道" prop="channel" style="width: 100%;">
            <el-select v-model="queryParams.channel" placeholder="请选择渠道" clearable>
              <el-option v-for="dict in price_contract_channel" :key="dict.value" :label="dict.label"
                :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="终端销售区域" prop="terminalSalesArea" style="width: 100%;">
            <el-select v-model="queryParams.terminalSalesArea" placeholder="请选择终端销售区域" clearable>
              <el-option v-for="dict in price_contract_terminal_sales_area" :key="dict.value" :label="dict.label"
                :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-row>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['pricecontract:main:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['pricecontract:main:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mainList" @selection-change="handleSelectionChange">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="审批编号" align="center" prop="approveNo">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)">
            {{ scope.row.approveNo }}
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="申请人" align="center" prop="nickName" />
      <el-table-column label="申请部门名称" align="center" prop="approveDeptName" />
      <el-table-column label="渠道" align="center" prop="channel">
        <template #default="scope">
          <dict-tag :options="price_contract_channel" :value="scope.row.channel" />
        </template>
      </el-table-column>
      <el-table-column label="终端销售区域" align="center" prop="terminalSalesArea">
        <template #default="scope">
          <dict-tag :options="price_contract_terminal_sales_area" :value="scope.row.terminalSalesArea" />
        </template>
      </el-table-column>
      <el-table-column label="业务背景" align="center" prop="businessBackground" />
      <!-- <el-table-column label="最终评判结果" align="center" prop="" /> -->
      <el-table-column label="审批状态" align="center" prop="finalJudgmentResult">
        <template #default="scope">
          <el-tag :type="finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult)?.color"
            v-if="finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult)?.label.length > 0">
            {{finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult).label}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="意见汇总" align="left" width="150" v-if="false">
        <template #default="scope">
          <div style="max-height: 10vh;overflow-y: auto;">
            <el-tooltip placement="top">
              <template #content>
                <p v-for="(item, index) in scope.row.commentList" :key="index">
                <div>{{ item.split(' ')[0] }}</div>
                <div>{{ item.split(' ')[1] }} {{ item.split(' ')[2] }} {{ item.split(' ')[3] }}</div>
                </p>
              </template>
              <div>
                <p v-for="(item, index) in scope.row.commentList" :key="index">
                <div>{{ item.split(' ')[0] }}</div>
                <div>{{ item.split(' ')[1] }} {{ item.split(' ')[2] }} {{ item.split(' ')[3] }}</div>
                </p>
              </div>
            </el-tooltip>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <!-- <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button> -->
          <el-button link type="primary" icon="View" @click="handleEdit(scope.row)"
            v-if="scope.row.def1 == ''">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup name="MechanismList">
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricecontract/main";
import { useRouter } from 'vue-router';
const { proxy } = getCurrentInstance();
const { price_contract_channel, price_contract_terminal_sales_area, offline_result } = proxy.useDict('price_contract_channel', 'price_contract_terminal_sales_area', 'offline_result');
const router = useRouter();
const mainList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const finalJudgmentResult = [
  { value: '0', label: '审批中', color: 'primary' },
  { value: '1', label: '已通过', color: 'success' },
  { value: '2', label: '已拒绝', color: 'danger' },
  { value: '3', label: '已取消', color: 'warning' },
  { value: '4', label: '已删除', color: 'danger' },
]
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
function getList () {
  loading.value = true;
  listMain(queryParams.value).then(response => {
    mainList.value = response.rows;
    // mainList.value = response.rows.flatMap(parent => {
    //   return parent.priceContractApplicationSons.map(grandson => {
    //     // 创建一个新对象，合并父子数据
    //     const merged = {};
    //     // 添加父级字段（可以添加前缀避免冲突）
    //     Object.keys(parent).forEach(key => {
    //       if (key !== 'priceContractApplicationSons') {
    //         merged[`parent_${key}`] = parent[key];
    //       }
    //     });
    //     // 添加子级字段
    //     Object.assign(merged, grandson);
    //     return merged;
    //   });
    // });
    console.log(mainList.value);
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
  router.push({
    path: '/priceOffline/mechanism',
  })
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getMain(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改合同价格申请主表";
  });
}

/** 提交按钮 */
function submitForm () {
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
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除合同价格申请主表编号为"' + _ids + '"的数据项？').then(function () {
    return delMain(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('pricecontract/main/export', {
    ...queryParams.value
  }, `合同价格测算表_${new Date().getTime()}.xlsx`)
}
function handleView (row) {
  console.log(row, 'to view');
  router.push({
    path: '/pricecontract/mechanism-item/mechanism/' + row.id,
  })
}
function handleEdit (row) {
  console.log(row);
  router.push({
    path: '/priceOffline/mechanism',
    query: {
      id: row.id
    }
  })
}
getList();
</script>
