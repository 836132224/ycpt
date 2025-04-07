<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品编码" prop="materialCode">
        <el-input
          v-model="queryParams.materialCode"
          placeholder="请输入商品编码"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级key" prop="promotionLevelKey">
        <el-select v-model="queryParams.promotionLevelKey" placeholder="请选择大促等级key" clearable>
          <el-option
            v-for="dict in promotion_level"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="A价控价" prop="aPriceControl">
        <el-input
          v-model="queryParams.aPriceControl"
          placeholder="请输入A价控价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级字典type" prop="promotionLevelValue">
        <el-input
          v-model="queryParams.promotionLevelValue"
          placeholder="请输入大促等级字典type"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级name" prop="promotionLevelName">
        <el-input
          v-model="queryParams.promotionLevelName"
          placeholder="请输入大促等级name"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级控价" prop="promotionPriceControl">
        <el-input
          v-model="queryParams.promotionPriceControl"
          placeholder="请输入大促等级控价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="超头单支控价" prop="supeHeadPriceControl">
        <el-input
          v-model="queryParams.supeHeadPriceControl"
          placeholder="请输入超头单支控价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="非超头单支控价" prop="notSupeHeadPriceControl">
        <el-input
          v-model="queryParams.notSupeHeadPriceControl"
          placeholder="请输入非超头单支控价"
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
          v-hasPermi="['system:pricecontrolrule:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:pricecontrolrule:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:pricecontrolrule:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['system:pricecontrolrule:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="pricecontrolruleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="商品编码" align="center" prop="materialCode" />
      <el-table-column label="大促等级key" align="center" prop="promotionLevelKey">
        <template #default="scope">
          <dict-tag :options="promotion_level" :value="scope.row.promotionLevelKey"/>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" prop="materialName" />
      <el-table-column label="包装规格" align="center" prop="materialInventorySpec" />
      <el-table-column label="A价控价" align="center" prop="aPriceControl" />
      <el-table-column label="大促等级字典type" align="center" prop="promotionLevelValue" />
      <el-table-column label="大促等级name" align="center" prop="promotionLevelName" />
      <el-table-column label="大促等级控价" align="center" prop="promotionPriceControl" />
      <el-table-column label="超头单支控价" align="center" prop="supeHeadPriceControl" />
      <el-table-column label="非超头单支控价" align="center" prop="notSupeHeadPriceControl" />
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:pricecontrolrule:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:pricecontrolrule:remove']">删除</el-button>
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

    <!-- 添加或修改二手价规格维护对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="pricecontrolruleRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="唯一ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入唯一ID" />
        </el-form-item>
        <el-form-item label="商品编码" prop="materialCode">
          <el-input v-model="form.materialCode" placeholder="请输入商品编码" />
        </el-form-item>
        <el-form-item label="大促等级key" prop="promotionLevelKey">
          <el-select v-model="form.promotionLevelKey" placeholder="请选择大促等级key">
            <el-option
              v-for="dict in promotion_level"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="materialName">
          <el-input v-model="form.materialName" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="包装规格" prop="materialInventorySpec">
          <el-input v-model="form.materialInventorySpec" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="A价控价" prop="aPriceControl">
          <el-input v-model="form.aPriceControl" placeholder="请输入A价控价" />
        </el-form-item>
        <el-form-item label="大促等级字典type" prop="promotionLevelValue">
          <el-input v-model="form.promotionLevelValue" placeholder="请输入大促等级字典type" />
        </el-form-item>
        <el-form-item label="大促等级name" prop="promotionLevelName">
          <el-input v-model="form.promotionLevelName" placeholder="请输入大促等级name" />
        </el-form-item>
        <el-form-item label="大促等级控价" prop="promotionPriceControl">
          <el-input v-model="form.promotionPriceControl" placeholder="请输入大促等级控价" />
        </el-form-item>
        <el-form-item label="超头单支控价" prop="supeHeadPriceControl">
          <el-input v-model="form.supeHeadPriceControl" placeholder="请输入超头单支控价" />
        </el-form-item>
        <el-form-item label="非超头单支控价" prop="notSupeHeadPriceControl">
          <el-input v-model="form.notSupeHeadPriceControl" placeholder="请输入非超头单支控价" />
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

<script setup name="Pricecontrolrule">
import { listPricecontrolrule, getPricecontrolrule, delPricecontrolrule, addPricecontrolrule, updatePricecontrolrule } from "@/api/calculation/pricecontrolrule/pricecontrolrule.js";

const { proxy } = getCurrentInstance();
const { promotion_level } = proxy.useDict('promotion_level');

const pricecontrolruleList = ref([]);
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
    materialCode: null,
    promotionLevelKey: null,
    materialName: null,
    materialInventorySpec: null,
    aPriceControl: null,
    promotionLevelValue: null,
    promotionLevelName: null,
    promotionPriceControl: null,
    supeHeadPriceControl: null,
    notSupeHeadPriceControl: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
  rules: {
    id: [
      { required: true, message: "唯一ID不能为空", trigger: "blur" }
    ],
    materialCode: [
      { required: true, message: "商品编码不能为空", trigger: "blur" }
    ],
    promotionLevelKey: [
      { required: true, message: "大促等级key不能为空", trigger: "change" }
    ],
    materialName: [
      { required: true, message: "商品名称不能为空", trigger: "blur" }
    ],
    materialInventorySpec: [
      { required: true, message: "包装规格不能为空", trigger: "blur" }
    ],
    aPriceControl: [
      { required: true, message: "A价控价不能为空", trigger: "blur" }
    ],
    promotionLevelValue: [
      { required: true, message: "大促等级字典type不能为空", trigger: "blur" }
    ],
    promotionLevelName: [
      { required: true, message: "大促等级name不能为空", trigger: "blur" }
    ],
    promotionPriceControl: [
      { required: true, message: "大促等级控价不能为空", trigger: "blur" }
    ],
    supeHeadPriceControl: [
      { required: true, message: "超头单支控价不能为空", trigger: "blur" }
    ],
    notSupeHeadPriceControl: [
      { required: true, message: "非超头单支控价不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    updateBy: [
      { required: true, message: "更新人不能为空", trigger: "blur" }
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询二手价规格维护列表 */
function getList() {
  loading.value = true;
  listPricecontrolrule(queryParams.value).then(response => {
    pricecontrolruleList.value = response.rows;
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
    materialCode: null,
    promotionLevelKey: null,
    materialName: null,
    materialInventorySpec: null,
    aPriceControl: null,
    promotionLevelValue: null,
    promotionLevelName: null,
    promotionPriceControl: null,
    supeHeadPriceControl: null,
    notSupeHeadPriceControl: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  };
  proxy.resetForm("pricecontrolruleRef");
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
  title.value = "添加二手价规格维护";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getPricecontrolrule(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改二手价规格维护";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["pricecontrolruleRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updatePricecontrolrule(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addPricecontrolrule(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除二手价规格维护编号为"' + _ids + '"的数据项？').then(function() {
    return delPricecontrolrule(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/pricecontrolrule/export', {
    ...queryParams.value
  }, `pricecontrolrule_${new Date().getTime()}.xlsx`)
}

getList();
</script>
