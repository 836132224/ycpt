<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="合同价格子表-主键ID(外键)" prop="sonId">
        <el-input
          v-model="queryParams.sonId"
          placeholder="请输入合同价格子表-主键ID(外键)"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同价格主表-主键ID(外键)" prop="mainId">
        <el-input
          v-model="queryParams.mainId"
          placeholder="请输入合同价格主表-主键ID(外键)"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同价格商品明细表父ID" prop="parentId">
        <el-input
          v-model="queryParams.parentId"
          placeholder="请输入合同价格商品明细表父ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入产品编码"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入产品名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品规格" prop="productSpec">
        <el-input
          v-model="queryParams.productSpec"
          placeholder="请输入产品规格"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品性质" prop="productNature">
        <el-input
          v-model="queryParams.productNature"
          placeholder="请输入产品性质"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="零售价" prop="retailPrice">
        <el-input
          v-model="queryParams.retailPrice"
          placeholder="请输入零售价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="数量" prop="quantity">
        <el-input
          v-model="queryParams.quantity"
          placeholder="请输入数量"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="库存总量" prop="totalInventory">
        <el-input
          v-model="queryParams.totalInventory"
          placeholder="请输入库存总量"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="目标销售量" prop="targetSalesVolume">
        <el-input
          v-model="queryParams.targetSalesVolume"
          placeholder="请输入目标销售量"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="A价" prop="priceA">
        <el-input
          v-model="queryParams.priceA"
          placeholder="请输入A价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="二手价" prop="secondHandPrice">
        <el-input
          v-model="queryParams.secondHandPrice"
          placeholder="请输入二手价"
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
          v-hasPermi="['pricecontractgrandson:grandson:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['pricecontractgrandson:grandson:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['pricecontractgrandson:grandson:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['pricecontractgrandson:grandson:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="grandsonList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="合同价格子表-主键ID(外键)" align="center" prop="sonId" />
      <el-table-column label="合同价格主表-主键ID(外键)" align="center" prop="mainId" />
      <el-table-column label="合同价格商品明细表父ID" align="center" prop="parentId" />
      <el-table-column label="产品编码" align="center" prop="productCode" />
      <el-table-column label="产品名称" align="center" prop="productName" />
      <el-table-column label="产品规格" align="center" prop="productSpec" />
      <el-table-column label="产品性质" align="center" prop="productNature">
        <template #default="scope">
          <dict-tag :options="price_contract_product_nature" :value="scope.row.productNature"/>
        </template>
      </el-table-column>
      <el-table-column label="零售价" align="center" prop="retailPrice" />
      <el-table-column label="数量" align="center" prop="quantity" />
      <el-table-column label="库存总量" align="center" prop="totalInventory" />
      <el-table-column label="目标销售量" align="center" prop="targetSalesVolume" />
      <el-table-column label="A价" align="center" prop="priceA" />
      <el-table-column label="二手价" align="center" prop="secondHandPrice" />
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
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['pricecontractgrandson:grandson:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['pricecontractgrandson:grandson:remove']">删除</el-button>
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

    <!-- 添加或修改合同价格申请商品明细对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="grandsonRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同价格商品明细表-主键ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入合同价格商品明细表-主键ID" />
        </el-form-item>
        <el-form-item label="合同价格子表-主键ID(外键)" prop="sonId">
          <el-input v-model="form.sonId" placeholder="请输入合同价格子表-主键ID(外键)" />
        </el-form-item>
        <el-form-item label="合同价格主表-主键ID(外键)" prop="mainId">
          <el-input v-model="form.mainId" placeholder="请输入合同价格主表-主键ID(外键)" />
        </el-form-item>
        <el-form-item label="合同价格商品明细表父ID" prop="parentId">
          <el-input v-model="form.parentId" placeholder="请输入合同价格商品明细表父ID" />
        </el-form-item>
        <el-form-item label="产品编码" prop="productCode">
          <el-input v-model="form.productCode" placeholder="请输入产品编码" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="产品规格" prop="productSpec">
          <el-input v-model="form.productSpec" placeholder="请输入产品规格" />
        </el-form-item>
        <el-form-item label="产品性质" prop="productNature">
          <el-input v-model="form.productNature" placeholder="请输入产品性质" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice">
          <el-input v-model="form.retailPrice" placeholder="请输入零售价" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="库存总量" prop="totalInventory">
          <el-input v-model="form.totalInventory" placeholder="请输入库存总量" />
        </el-form-item>
        <el-form-item label="目标销售量" prop="targetSalesVolume">
          <el-input v-model="form.targetSalesVolume" placeholder="请输入目标销售量" />
        </el-form-item>
        <el-form-item label="A价" prop="priceA">
          <el-input v-model="form.priceA" placeholder="请输入A价" />
        </el-form-item>
        <el-form-item label="二手价" prop="secondHandPrice">
          <el-input v-model="form.secondHandPrice" placeholder="请输入二手价" />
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

<script setup name="Grandson">
import { listGrandson, getGrandson, delGrandson, addGrandson, updateGrandson } from "@/api/pricecontractgrandson/grandson";

const { proxy } = getCurrentInstance();

const grandsonList = ref([]);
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
    sonId: null,
    mainId: null,
    parentId: null,
    productCode: null,
    productName: null,
    productSpec: null,
    productNature: null,
    retailPrice: null,
    quantity: null,
    totalInventory: null,
    targetSalesVolume: null,
    priceA: null,
    secondHandPrice: null,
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

    sonId: [
      { required: true, message: "合同价格子表-主键ID(外键)不能为空", trigger: "blur" }
    ],
    mainId: [
      { required: true, message: "合同价格主表-主键ID(外键)不能为空", trigger: "blur" }
    ],
    productCode: [
      { required: true, message: "产品编码不能为空", trigger: "blur" }
    ],
    productName: [
      { required: true, message: "产品名称不能为空", trigger: "blur" }
    ],
    productSpec: [
      { required: true, message: "产品规格不能为空", trigger: "blur" }
    ],
    productNature: [
      { required: true, message: "产品性质不能为空", trigger: "blur" }
    ],
    retailPrice: [
      { required: true, message: "零售价不能为空", trigger: "blur" }
    ],
    quantity: [
      { required: true, message: "数量不能为空", trigger: "blur" }
    ],
    totalInventory: [
      { required: true, message: "库存总量不能为空", trigger: "blur" }
    ],
    targetSalesVolume: [
      { required: true, message: "目标销售量不能为空", trigger: "blur" }
    ],
    priceA: [
      { required: true, message: "A价不能为空", trigger: "blur" }
    ],
    secondHandPrice: [
      { required: true, message: "二手价不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    updateBy: [
      { required: true, message: "更新人不能为空", trigger: "blur" }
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
    ],
    def6: [
      { required: true, message: "预留字段6不能为空", trigger: "blur" }
    ],
    def7: [
      { required: true, message: "预留字段7不能为空", trigger: "blur" }
    ],
    def8: [
      { required: true, message: "预留字段8不能为空", trigger: "blur" }
    ],
    def9: [
      { required: true, message: "预留字段9不能为空", trigger: "blur" }
    ],
    def10: [
      { required: true, message: "预留字段10不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询合同价格申请商品明细列表 */
function getList() {
  loading.value = true;
  listGrandson(queryParams.value).then(response => {
    grandsonList.value = response.rows;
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
    sonId: null,
    mainId: null,
    parentId: null,
    productCode: null,
    productName: null,
    productSpec: null,
    productNature: null,
    retailPrice: null,
    quantity: null,
    totalInventory: null,
    targetSalesVolume: null,
    priceA: null,
    secondHandPrice: null,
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
  proxy.resetForm("grandsonRef");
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
  title.value = "添加合同价格申请商品明细";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getGrandson(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改合同价格申请商品明细";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["grandsonRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateGrandson(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addGrandson(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除合同价格申请商品明细编号为"' + _ids + '"的数据项？').then(function() {
    return delGrandson(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('pricecontractgrandson/grandson/export', {
    ...queryParams.value
  }, `grandson_${new Date().getTime()}.xlsx`)
}

getList();
</script>
