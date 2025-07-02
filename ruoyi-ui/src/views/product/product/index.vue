<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="产品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入产品编码"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品简称" prop="productShotName">
        <el-input
          v-model="queryParams.productShotName"
          placeholder="请输入产品简称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="规格" prop="specs">
        <el-input
          v-model="queryParams.specs"
          placeholder="请输入规格"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="建议零售价" prop="msrp">
        <el-input
          v-model="queryParams.msrp"
          placeholder="请输入建议零售价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品等级" prop="productGrade">
        <el-input
          v-model="queryParams.productGrade"
          placeholder="请输入产品等级"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="主控渠道" prop="mainControlChannel">
        <el-input
          v-model="queryParams.mainControlChannel"
          placeholder="请输入主控渠道"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预计上市时间" prop="expectedTime">
        <el-date-picker clearable
          v-model="queryParams.expectedTime"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择预计上市时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="预估成本" prop="estimatedCost">
        <el-input
          v-model="queryParams.estimatedCost"
          placeholder="请输入预估成本"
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
          v-hasPermi="['product:product:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['product:product:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['product:product:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['product:product:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="产品编码" align="center" prop="productCode" />
      <el-table-column label="产品简称" align="center" prop="productShotName" />
      <el-table-column label="产品名称" align="center" prop="productName" />
      <el-table-column label="规格" align="center" prop="specs" />
      <el-table-column label="建议零售价" align="center" prop="msrp" />
      <el-table-column label="产品等级" align="center" prop="productGrade" />
      <el-table-column label="主控渠道" align="center" prop="mainControlChannel" />
      <el-table-column label="预计上市时间" align="center" prop="expectedTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.expectedTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预估成本" align="center" prop="estimatedCost" />
      <el-table-column label="产品审批状态(0:审批结束或未发起，1:审批中)" align="center" prop="approveStatus" />
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['product:product:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['product:product:remove']">删除</el-button>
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

    <!-- 添加或修改产品基本信息对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="productRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主键ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入主键ID" />
        </el-form-item>
        <el-form-item label="产品编码" prop="productCode">
          <el-input v-model="form.productCode" placeholder="请输入产品编码" />
        </el-form-item>
        <el-form-item label="产品简称" prop="productShotName">
          <el-input v-model="form.productShotName" placeholder="请输入产品简称" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="规格" prop="specs">
          <el-input v-model="form.specs" placeholder="请输入规格" />
        </el-form-item>
        <el-form-item label="建议零售价" prop="msrp">
          <el-input v-model="form.msrp" placeholder="请输入建议零售价" />
        </el-form-item>
        <el-form-item label="产品等级" prop="productGrade">
          <el-input v-model="form.productGrade" placeholder="请输入产品等级" />
        </el-form-item>
        <el-form-item label="主控渠道" prop="mainControlChannel">
          <el-input v-model="form.mainControlChannel" placeholder="请输入主控渠道" />
        </el-form-item>
        <el-form-item label="预计上市时间" prop="expectedTime">
          <el-date-picker clearable
            v-model="form.expectedTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择预计上市时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="预估成本" prop="estimatedCost">
          <el-input v-model="form.estimatedCost" placeholder="请输入预估成本" />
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
        <el-divider content-position="center">产品基本信息附件信息</el-divider>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" icon="Plus" @click="handleAddCostEstimationProductFile">添加</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" icon="Delete" @click="handleDeleteCostEstimationProductFile">删除</el-button>
          </el-col>
        </el-row>
        <el-table :data="costEstimationProductFileList" :row-class-name="rowCostEstimationProductFileIndex" @selection-change="handleCostEstimationProductFileSelectionChange" ref="costEstimationProductFile">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="序号" align="center" prop="index" width="50"/>
          <el-table-column label="文件后缀" prop="fileSuffix" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.fileSuffix" placeholder="请输入文件后缀" />
            </template>
          </el-table-column>
          <el-table-column label="文件格式" prop="fileType" width="150">
            <template #default="scope">
              <el-select v-model="scope.row.fileType" placeholder="请选择文件格式">
                <el-option label="请选择字典生成" value="" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="预留字段1" prop="def1" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.def1" placeholder="请输入预留字段1" />
            </template>
          </el-table-column>
          <el-table-column label="预留字段2" prop="def2" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.def2" placeholder="请输入预留字段2" />
            </template>
          </el-table-column>
          <el-table-column label="预留字段3" prop="def3" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.def3" placeholder="请输入预留字段3" />
            </template>
          </el-table-column>
          <el-table-column label="预留字段4" prop="def4" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.def4" placeholder="请输入预留字段4" />
            </template>
          </el-table-column>
          <el-table-column label="预留字段5" prop="def5" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.def5" placeholder="请输入预留字段5" />
            </template>
          </el-table-column>
        </el-table>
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

<script setup name="Product">
import { listProduct, getProduct, delProduct, addProduct, updateProduct } from "@/api/product/product";

const { proxy } = getCurrentInstance();

const productList = ref([]);
const costEstimationProductFileList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedCostEstimationProductFile = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    productCode: null,
    productShotName: null,
    productName: null,
    specs: null,
    msrp: null,
    productGrade: null,
    mainControlChannel: null,
    expectedTime: null,
    estimatedCost: null,
    approveStatus: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
  rules: {
    id: [
      { required: true, message: "主键ID不能为空", trigger: "blur" }
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    approveStatus: [
      { required: true, message: "产品审批状态(0:审批结束或未发起，1:审批中)不能为空", trigger: "change" }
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

/** 查询产品基本信息列表 */
function getList() {
  loading.value = true;
  listProduct(queryParams.value).then(response => {
    productList.value = response.rows;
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
    productCode: null,
    productShotName: null,
    productName: null,
    specs: null,
    msrp: null,
    productGrade: null,
    mainControlChannel: null,
    expectedTime: null,
    estimatedCost: null,
    approveStatus: null,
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
  costEstimationProductFileList.value = [];
  proxy.resetForm("productRef");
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
  title.value = "添加产品基本信息";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getProduct(_id).then(response => {
    form.value = response.data;
    costEstimationProductFileList.value = response.data.costEstimationProductFileList;
    open.value = true;
    title.value = "修改产品基本信息";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      form.value.costEstimationProductFileList = costEstimationProductFileList.value;
      if (form.value.id != null) {
        updateProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addProduct(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除产品基本信息编号为"' + _ids + '"的数据项？').then(function() {
    return delProduct(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 产品基本信息附件序号 */
function rowCostEstimationProductFileIndex({ row, rowIndex }) {
  row.index = rowIndex + 1;
}

/** 产品基本信息附件添加按钮操作 */
function handleAddCostEstimationProductFile() {
  let obj = {};
  obj.fileSuffix = "";
  obj.fileType = "";
  obj.filePath = "";
  obj.def1 = "";
  obj.def2 = "";
  obj.def3 = "";
  obj.def4 = "";
  obj.def5 = "";
  costEstimationProductFileList.value.push(obj);
}

/** 产品基本信息附件删除按钮操作 */
function handleDeleteCostEstimationProductFile() {
  if (checkedCostEstimationProductFile.value.length == 0) {
    proxy.$modal.msgError("请先选择要删除的产品基本信息附件数据");
  } else {
    const costEstimationProductFiles = costEstimationProductFileList.value;
    const checkedCostEstimationProductFiles = checkedCostEstimationProductFile.value;
    costEstimationProductFileList.value = costEstimationProductFiles.filter(function(item) {
      return checkedCostEstimationProductFiles.indexOf(item.index) == -1
    });
  }
}

/** 复选框选中数据 */
function handleCostEstimationProductFileSelectionChange(selection) {
  checkedCostEstimationProductFile.value = selection.map(item => item.index)
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('product/product/export', {
    ...queryParams.value
  }, `product_${new Date().getTime()}.xlsx`)
}

getList();
</script>
