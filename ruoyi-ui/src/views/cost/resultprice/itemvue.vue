<template>
  <div class="app-container">
    <!-- 添加或修改测算结果对话框 -->
    <el-dialog :title="resultpriceInfo.title" v-model="resultpriceInfo.open" width="50%" append-to-body>
      <el-form ref="resultpriceRef" :model="formModel" :rules="rules" label-width="80px">
        <el-form-item label="零售价" prop="msrp">
          <el-input v-model="formModel.msrp" placeholder="请输入零售价" />
        </el-form-item>
        <el-form-item label="原料成本" prop="rawMaterialCost">
          <el-input v-model="formModel.rawMaterialCost" placeholder="请输入原料成本" />
        </el-form-item>
        <el-form-item label="包材成本" prop="packMaterialCost">
          <el-input v-model="formModel.packMaterialCost" placeholder="请输入包材成本" />
        </el-form-item>
        <el-form-item label="内包材成本" prop="inPackMaterialCost">
          <el-input v-model="formModel.inPackMaterialCost" placeholder="请输入内包材成本" />
        </el-form-item>
        <el-form-item label="外包材成本" prop="outPackMaterialCost">
          <el-input v-model="formModel.outPackMaterialCost" placeholder="请输入外包材成本" />
        </el-form-item>
        <el-form-item label="直接人工" prop="directLabor">
          <el-input v-model="formModel.directLabor" placeholder="请输入直接人工" />
        </el-form-item>
        <el-form-item label="制造费用" prop="manufacturingCost">
          <el-input v-model="formModel.manufacturingCost" placeholder="请输入制造费用" />
        </el-form-item>
        <el-form-item label="成本合计" prop="totalCost">
          <el-input v-model="formModel.totalCost" placeholder="请输入成本合计" />
        </el-form-item>
        <el-form-item label="原料占比" prop="rawMaterialPer">
          <el-input v-model="formModel.rawMaterialPer" placeholder="请输入原料占比" />
        </el-form-item>
        <el-form-item label="包材成本占比" prop="packMaterialPer">
          <el-input v-model="formModel.packMaterialPer" placeholder="请输入包材成本占比" />
        </el-form-item>
        <el-form-item label="直接人工占比" prop="directLaborPer">
          <el-input v-model="formModel.directLaborPer" placeholder="请输入直接人工占比" />
        </el-form-item>
        <el-form-item label="制造费用占比" prop="manufacturingPer">
          <el-input v-model="formModel.manufacturingPer" placeholder="请输入制造费用占比" />
        </el-form-item>
        <el-form-item label="原料占零售价比例" prop="rawMaterialPricePer">
          <el-input v-model="formModel.rawMaterialPricePer" placeholder="请输入原料占零售价比例" />
        </el-form-item>
        <el-form-item label="包材占零售价比例" prop="packMaterialPricePer">
          <el-input v-model="formModel.packMaterialPricePer" placeholder="请输入包材占零售价比例" />
        </el-form-item>
        <el-form-item label="直接人工占零售价比例" prop="directLaborPricePer">
          <el-input v-model="formModel.directLaborPricePer" placeholder="请输入直接人工占零售价比例" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formModel.remark" type="textarea" placeholder="请输入内容" />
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

<script setup name="ResultpriceItem">
import { listResultprice, getResultprice, delResultprice, addResultprice, updateResultprice } from "@/api/cost/resultprice";

const { proxy } = getCurrentInstance();
const resultpriceInfo = defineModel('resultpriceInfo', { type: Object, default: () => ({}) });
// const formModel = defineModel('form', { type: Object, default: () => ({}) });
const emit = defineEmits(['submit']);


const data = reactive({
  formModel: {},
  rules: {
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
  }
});
const { formModel, rules } = toRefs(data);

// 取消按钮
function cancel () {
  resultpriceInfo.value.open = false;
  reset();
}

// 表单重置
function reset () {
  formModel.value = {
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
  };
  proxy.resetForm("resultpriceRef");
}




/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getResultprice(_id).then(response => {
    formModel.value = response.data;
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["resultpriceRef"].validate(valid => {
    if (valid) {
      emit('submit', formModel.value);
    }
  });
}

defineExpose({
  reset
})
</script>
