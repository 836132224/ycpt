<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="存货主体" prop="inventorySubject">
        <el-input
            v-model="queryParams.inventorySubject"
            placeholder="请输入存货主体"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="存货编码" prop="inventoryCode">
        <el-input
            v-model="queryParams.inventoryCode"
            placeholder="请输入存货编码"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="存货名称" prop="inventoryName">
        <el-input
            v-model="queryParams.inventoryName"
            placeholder="请输入存货名称"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="存货简称" prop="inventoryShortName">
        <el-input
            v-model="queryParams.inventoryShortName"
            placeholder="请输入存货简称"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="存货规格" prop="inventorySpec">
        <el-input
            v-model="queryParams.inventorySpec"
            placeholder="请输入存货规格"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="品牌" prop="brand">
        <el-input
            v-model="queryParams.brand"
            placeholder="请输入品牌"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品" prop="product">
        <el-input
            v-model="queryParams.product"
            placeholder="请输入产品"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="单价" prop="unitPrice">
        <el-input
            v-model="queryParams.unitPrice"
            placeholder="请输入单价"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="存货成本" prop="inventoryCost">
        <el-input
            v-model="queryParams.inventoryCost"
            placeholder="请输入存货成本"
            clearable
            @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="税率(%)" prop="taxRate">
        <el-input
            v-model="queryParams.taxRate"
            placeholder="请输入税率(%)"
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
            v-hasPermi="['system:archive:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
            type="success"
            plain
            icon="Edit"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:archive:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:archive:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
            type="warning"
            plain
            icon="Download"
            @click="handleExport"
            v-hasPermi="['system:archive:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="archiveList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键ID" align="center" prop="id" />
      <el-table-column label="存货主体" align="center" prop="inventorySubject" />
      <el-table-column label="存货编码" align="center" prop="inventoryCode" />
      <el-table-column label="存货名称" align="center" prop="inventoryName" />
      <el-table-column label="存货简称" align="center" prop="inventoryShortName" />
      <el-table-column label="存货规格" align="center" prop="inventorySpec" />
      <el-table-column label="品牌" align="center" prop="brand" />
      <el-table-column label="产品" align="center" prop="product" />
      <el-table-column label="单价" align="center" prop="unitPrice" />
      <el-table-column label="存货成本" align="center" prop="inventoryCost" />
      <el-table-column label="税率(%)" align="center" prop="taxRate" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:archive:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:archive:remove']">删除</el-button>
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

    <!-- 添加或修改物料档案对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="archiveRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="存货主体" prop="inventorySubject">
          <el-input v-model="form.inventorySubject" placeholder="请输入存货主体" />
        </el-form-item>
        <el-form-item label="存货编码" prop="inventoryCode">
          <el-input v-model="form.inventoryCode" placeholder="请输入存货编码" />
        </el-form-item>
        <el-form-item label="存货名称" prop="inventoryName">
          <el-input v-model="form.inventoryName" placeholder="请输入存货名称" />
        </el-form-item>
        <el-form-item label="存货简称" prop="inventoryShortName">
          <el-input v-model="form.inventoryShortName" placeholder="请输入存货简称" />
        </el-form-item>
        <el-form-item label="存货规格" prop="inventorySpec">
          <el-input v-model="form.inventorySpec" placeholder="请输入存货规格" />
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="form.brand" placeholder="请输入品牌" />
        </el-form-item>
        <el-form-item label="产品" prop="product">
          <el-input v-model="form.product" placeholder="请输入产品" />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input v-model="form.unitPrice" placeholder="请输入单价" />
        </el-form-item>
        <el-form-item label="存货成本" prop="inventoryCost">
          <el-input v-model="form.inventoryCost" placeholder="请输入存货成本" />
        </el-form-item>
        <el-form-item label="税率(%)" prop="taxRate">
          <el-input v-model="form.taxRate" placeholder="请输入税率(%)" />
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

<script setup name="Archive">
import { listArchive, getArchive, delArchive, addArchive, updateArchive } from "@/api/calculation/materialarchive/materialarchive.js";

const { proxy } = getCurrentInstance();

const archiveList = ref([]);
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
    inventorySubject: null,
    inventoryCode: null,
    inventoryName: null,
    inventoryShortName: null,
    inventorySpec: null,
    brand: null,
    product: null,
    unitPrice: null,
    inventoryCost: null,
    taxRate: null,
  },
  rules: {
    inventoryCode: [
      { required: true, message: "存货编码不能为空", trigger: "blur" }
    ],
    inventoryName: [
      { required: true, message: "存货名称不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询物料档案列表 */
function getList() {
  loading.value = true;
  listArchive(queryParams.value).then(response => {
    archiveList.value = response.rows;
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
    inventorySubject: null,
    inventoryCode: null,
    inventoryName: null,
    inventoryShortName: null,
    inventorySpec: null,
    brand: null,
    product: null,
    unitPrice: null,
    inventoryCost: null,
    taxRate: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null
  };
  proxy.resetForm("archiveRef");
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
  title.value = "添加物料档案";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getArchive(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改物料档案";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["archiveRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateArchive(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addArchive(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除物料档案编号为"' + _ids + '"的数据项？').then(function() {
    return delArchive(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/archive/export', {
    ...queryParams.value
  }, `archive_${new Date().getTime()}.xlsx`)
}

getList();
</script>
