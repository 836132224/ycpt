<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="分类名称" prop="categoryName">
        <el-input v-model="queryParams.categoryName" placeholder="请输入分类名称" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="分类编码" prop="code">
        <el-input v-model="queryParams.code" placeholder="请输入分类编码" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['workflow:category:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['workflow:category:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['workflow:category:export']">导出</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="categoryList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="分类编号" align="center" prop="categoryId" v-if="true" />
      <el-table-column label="分类名称" align="center" prop="categoryName" />
      <el-table-column label="分类编码" align="center" prop="code" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['workflow:category:edit']">修改</el-button>
          <el-button type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['workflow:category:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入分类编码" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup name="category">
import { listCategory, getCategory, delCategory, addCategory, updateCategory } from "@/api/workflow/category";
const { proxy } = getCurrentInstance();
const buttonLoading = ref(false)   // 按钮loading

// 遮罩层
const loading = ref(true)   // 遮罩层
// 选中数组
const ids = ref([])   // 选中数组
// 非单个禁用
const single = ref(true)   // 非单个禁用
// 非多个禁用
const multiple = ref(true)   // 非多个禁用
// 显示搜索条件
const showSearch = ref(true)   // 显示搜索条件
// 总条数
const total = ref(0)   // 总条数
// 【请填写功能名称】表格数据
const categoryList = ref([])   // 【请填写功能名称】表格数据
// 弹出层标题
const title = ref("")   // 弹出层标题
// 是否显示弹出层
const open = ref(false)   // 是否显示弹出层
// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  categoryName: undefined,
  code: undefined,
})
// 表单参数
const form = ref({})
// 表单校验
const rules = ref({
  categoryName: [
    { required: true, message: "分类名称不能为空", trigger: "blur" }
  ],
  code: [
    { required: true, message: "分类编码不能为空", trigger: "blur" }
  ]
})
getList();
function getList () {
  loading.value = true;
  listCategory(queryParams.value).then(response => {
    categoryList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}
// 取消按钮
function cancel () {
  open.value = false;
  reset();
}
function reset () {
  form.value = {
    categoryId: undefined,
    categoryName: undefined,
    code: undefined,
    createBy: undefined,
    createTime: undefined,
    updateBy: undefined,
    updateTime: undefined,
    remark: undefined,
    delFlag: undefined
  };
  proxy.$refs["form"].resetFields();
}
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList();
}
function resetQuery () {
  proxy.$refs["queryForm"].resetFields();
  handleQuery();
}
// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.categoryId)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}
function handleAdd () {
  reset();
  open.value = true;
  title.value = "添加流程分类";
}
/** 修改按钮操作 */
function handleUpdate (row) {
  loading.value = true;
  reset();
  const categoryId = row.categoryId || ids.value
  getCategory(categoryId).then(response => {
    loading.value = false;
    form.value = response.data;
    open.value = true;
    title.value = "修改流程分类";
  });
}
function submitForm () {
  proxy.$refs["form"].validate(valid => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.categoryId != null) {
        updateCategory(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        }).finally(() => {
          buttonLoading.value = false;
        });
      } else {
        addCategory(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        }).finally(() => {
          buttonLoading.value = false;
        });
      }
    }
  });
}
/** 删除按钮操作 */
function handleDelete (row) {
  const categoryIds = row.categoryId || ids.value;
  proxy.$modal.confirm('是否确认删除【请填写功能名称】编号为"' + categoryIds + '"的数据项？').then(() => {
    loading.value = true;
    return delCategory(categoryIds);
  }).then(() => {
    loading.value = false;
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).finally(() => {
    loading.value = false;
  });
}
/** 导出按钮操作 */
function handleExport () {
  proxy.download('workflow/category/export', {
    ...queryParams.value
  }, `category_${new Date().getTime()}.xlsx`)
}

</script>
