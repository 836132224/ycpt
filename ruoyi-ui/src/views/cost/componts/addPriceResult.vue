<template>
  <div class="app-container">
    <!-- 添加或修改测算结果对话框 -->
    <el-dialog :title="resultpriceInfo.title" v-model="resultpriceInfo.open" width="60%" append-to-body draggable
      destroy-on-close>
      <el-form ref="resultpriceRef" :model="formModel" :rules="rules" label-width="156px">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="产品名称">
              {{ resultpriceInfo.productName }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品规格">
              {{ resultpriceInfo.specs }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="零售价" prop="msrp">
              <el-input v-model="formModel.msrp" placeholder="请输入零售价" :disabled="resultpriceInfo.disabled" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="建议零售价区间" prop="msrpRange">
              <el-input v-model="formModel.msrpRange" placeholder="请输入零售价区间" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原料实际成本" prop="rawMaterialCost">
              <el-input v-model="formModel.rawMaterialCost" placeholder="请输入原料实际成本" :disabled="resultpriceInfo.disabled"
                type="number" @input="handleInput('rawMaterialCost')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="包材实际成本" prop="packMaterialCost">
              <el-input v-model="formModel.packMaterialCost" placeholder="请输入包材实际成本" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="内包材实际成本" prop="inPackMaterialCost">
              <el-input v-model="formModel.inPackMaterialCost" placeholder="请输入内包材实际成本"
                :disabled="resultpriceInfo.disabled" type="number" @input="handleInput('inPackMaterialCost')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="外包材实际成本" prop="outPackMaterialCost">
              <el-input v-model="formModel.outPackMaterialCost" placeholder="请输入外包材实际成本"
                :disabled="resultpriceInfo.disabled" type="number" @input="handleInput('outPackMaterialCost')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工费实际成本" prop="directLabor">
              <el-input v-model="formModel.directLabor" placeholder="请输入工费实际成本" :disabled="resultpriceInfo.disabled"
                type="number" @input="handleInput('directLabor')" />
            </el-form-item>
          </el-col>
          <!-- <el-col :span="12" v-if="resultpriceInfo.subject != 2">
            <el-form-item label="制造费用" prop="manufacturingCost">
              <el-input v-model="formModel.manufacturingCost" placeholder="请输入制造费用" :disabled="resultpriceInfo.disabled"
                type="number" @input="handleInput('manufacturingCost')" />
            </el-form-item>
          </el-col> -->
          <el-col :span="12">
            <el-form-item label="实际成本合计" prop="totalCost">
              <el-input v-model="formModel.totalCost" placeholder="请输入成本合计" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际原料成本占比" prop="rawMaterialPer">
              <el-input v-model="formModel.rawMaterialPer" placeholder="请输入实际原料成本占比" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际包材成本占比" prop="packMaterialPer">
              <el-input v-model="formModel.packMaterialPer" placeholder="请输入实际包材成本占比" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际工费成本占比" prop="directLaborPer">
              <el-input v-model="formModel.directLaborPer" placeholder="请输入实际工费成本占比" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <!-- <el-col :span="12" v-if="resultpriceInfo.subject != 2">
            <el-form-item label="制造费用占比" prop="manufacturingPer">
              <el-input v-model="formModel.manufacturingPer" placeholder="请输入制造费用占比" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col> -->
          <el-col :span="12">
            <el-form-item label="原料成本占零售价比例" prop="rawMaterialPricePer">
              <el-input v-model="formModel.rawMaterialPricePer" placeholder="请输入原料成本占零售价比例" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="包材成本占零售价比例" prop="packMaterialPricePer">
              <el-input v-model="formModel.packMaterialPricePer" placeholder="请输入包材成本占零售价比例" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="直接材料占零售价比例" prop="directLaborPricePer">
              <el-input v-model="formModel.directLaborPricePer" placeholder="请输入直接材料占零售价比例" disabled>
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="formModel.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm" :disabled="resultpriceInfo.disabled">确 定</el-button>
          <el-button @click="cancel" :disabled="resultpriceInfo.disabled">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ResultpriceItem">
import { listResultprice, getResultprice, delResultprice, addResultprice, updateResultprice } from "@/api/cost/resultprice";
import { watch } from "vue";

const { proxy } = getCurrentInstance();
const resultpriceInfo = defineModel('resultpriceInfo', { type: Object, default: () => ({}) });
// const formModel = defineModel('form', { type: Object, default: () => ({}) });
const emit = defineEmits(['submit']);
const validateRoi = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,2})?)?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留2位'));
  } else {
    callback()
  }
}

const data = reactive({
  formModel: {},
  rules: {
    rawMaterialCost: [
      { required: true, message: "原料实际成本不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur' }
    ],
    inPackMaterialCost: [
      { required: true, message: "内包材实际成本不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur' }
    ],
    outPackMaterialCost: [
      { required: true, message: "外包材实际成本不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur' }
    ],
    directLabor: [
      { required: true, message: "工费实际成本不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur' }
    ],
    // manufacturingCost: [
    //   { required: true, message: "制造费用不能为空", trigger: "blur" },
    //   { validator: validateRoi, trigger: 'blur' }
    // ],
  }
});
const { formModel, rules } = toRefs(data);
watch(() => resultpriceInfo.value, async (newVal, oldVal) => {
  if (newVal.title === '新增测算结果') {
    reset();
    formModel.value.msrp = newVal.msrp
    formModel.value.msrpRange = newVal.msrpRange
  }
  if (newVal.title === '编辑测算结果' && newVal.open) {
    formModel.value.msrp = newVal.msrp
    formModel.value.msrpRange = newVal.msrpRange
    await handleUpdate(newVal.approvalDetailsId)
  }
}, { immediate: true, deep: true })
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
    // manufacturingCost: null,
    totalCost: null,
    rawMaterialPer: null,
    packMaterialPer: null,
    directLaborPer: null,
    // manufacturingPer: null,
    rawMaterialPricePer: null,
    packMaterialPricePer: null,
    directLaborPricePer: null,
    remark: null,
  };
  proxy.resetForm("resultpriceRef");
}
function handleInput (field) {
  if (formModel.value.msrp * 1 <= 0) {
    proxy.$modal.msgError("请先输入零售价");
    formModel.value[field] = null
    return
  }
  formModel.value.packMaterialCost = (Number(formModel.value.inPackMaterialCost || 0) + Number(formModel.value.outPackMaterialCost || 0)).toFixed(2)
  formModel.value.totalCost = (Number(formModel.value.rawMaterialCost || 0) + Number(formModel.value.directLabor || 0) + Number(formModel.value.packMaterialCost || 0)).toFixed(2)
  formModel.value.rawMaterialPer = (Number((formModel.value.rawMaterialCost / formModel.value.totalCost) || 0) * 100).toFixed(1)
  formModel.value.packMaterialPer = (Number((formModel.value.packMaterialCost / formModel.value.totalCost) || 0) * 100).toFixed(1)
  formModel.value.directLaborPer = (Number((formModel.value.directLabor / formModel.value.totalCost) || 0) * 100).toFixed(1)
  // formModel.value.manufacturingPer = (Number((formModel.value.manufacturingCost / formModel.value.totalCost) || 0) * 100).toFixed(1)
  formModel.value.rawMaterialPricePer = (Number((formModel.value.rawMaterialCost / formModel.value.msrp) || 0) * 100).toFixed(1)
  formModel.value.packMaterialPricePer = (Number((formModel.value.packMaterialCost / formModel.value.msrp) || 0) * 100).toFixed(1)
  // formModel.value.manufacturingPricePer = (Number((formModel.value.manufacturingCost / formModel.value.msrp) || 0) * 100).toFixed(1)
  formModel.value.directLaborPricePer = (Number(((Number(formModel.value.rawMaterialCost) + Number(formModel.value.packMaterialCost)) / formModel.value.msrp) || 0) * 100).toFixed(1)
}

/** 修改按钮操作 */
function handleUpdate (_id) {
  reset();
  getResultprice(_id).then(response => {
    console.log(response.data);
    formModel.value = response.data;
    formModel.value.def2 = (formModel.value.def2 * 100).toFixed(2)
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["resultpriceRef"].validate(valid => {
    if (valid) {
      // formModel.value.totalCost = totalCost.value
      // formModel.value.packMaterialCost = packMaterialCost.value
      // formModel.value.rawMaterialPer = rawMaterialPer.value
      // formModel.value.packMaterialPer = packMaterialPer.value
      // formModel.value.directLaborPer = directLaborPer.value
      // formModel.value.manufacturingPer = manufacturingPer.value
      // formModel.value.rawMaterialPricePer = rawMaterialPricePer.value
      // formModel.value.packMaterialPricePer = packMaterialPricePer.value
      // formModel.value.directLaborPricePer = directLaborPricePer.value
      emit('submit', formModel.value);
    }
  });
}

defineExpose({
  reset
})
</script>
