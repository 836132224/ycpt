<template>
  <div>
    <el-dialog v-model="activteVisable" title="活动详情" width="80%" draggable destroy-on-close>
      <el-form :model="formData" ref="formRef" :rules="rules" :inline="true" label-width="68px">
        <!-- <el-row>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="88vip" prop="has88vip" style="display: flex;flex-direction: row;">
              <el-radio-group v-model="formData.has88vip" class="ml-4">
                <el-radio value="0">是</el-radio>
                <el-radio value="1">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row> -->
        <el-row :gutter="20" style="width: 100%;">
          <el-col :xs="24" :sm="12" :md="12" :lg="6" class="form-col">
            <el-form-item label="跨店满减" prop="crossStoreList">
              <div class="dynamic-list">
                <el-button
                  @click.stop="handleAddItem(formData.crossStoreList, 'activityCrossStoreFull', 'activityCrossStoreReduction')">添加</el-button>
                <div v-for="(item, index) in formData.crossStoreList" class="box-item">
                  <el-row :gutter="8" align="middle">
                    <el-col :span="10" style="display: flex;align-items: center;">
                      <span style="margin-right: 5px;">满</span>
                      <el-form-item :prop="`crossStoreList.${index}.activityCrossStoreFull`"
                        :rules="rules.activityCrossStoreFull">
                        <el-input-number v-model="item.activityCrossStoreFull" :min="0" :controls="false" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="10" style="display: flex;align-items: center;">
                      <span style="margin-right: 5px;">减</span>
                      <el-form-item :prop="`crossStoreList.${index}.activityCrossStoreReduction`"
                        :rules="rules.activityCrossStoreReduction">
                        <el-input-number v-model="item.activityCrossStoreReduction" :min="0" :controls="false" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="4" style="display: flex;align-items: center;">
                      <div class="icon"
                        @click="formData.crossStoreList.splice(formData.crossStoreList.indexOf(item), 1)">
                        <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                      </div>
                    </el-col>
                  </el-row>
                </div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="12" :lg="6" class="form-col">
            <el-form-item label="优惠券" prop="couponList">
              <div class="dynamic-list">
                <el-button @click.stop="handleAddItem(formData.couponList, 'activityCoupon')">添加</el-button>
                <div v-for="item in formData.couponList" class="box-item">
                  <el-row :gutter="8" align="middle" style="width: 100%;">
                    <el-col :span="5">
                      优惠券
                    </el-col>
                    <el-col :span="15">
                      <el-input-number v-model="item.activityCoupon" :min="0" style="width: 100%;" :controls="false" />
                    </el-col>
                    <el-col :span="4" style="display: flex;align-items: center;">
                      <div class="icon" @click="formData.couponList.splice(formData.couponList.indexOf(item), 1)">
                        <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                      </div>
                    </el-col>
                  </el-row>
                </div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="12" :lg="6" class="form-col">
            <el-form-item label="红包" prop="redEnvelopeList">
              <div class="dynamic-list">
                <el-button @click.stop="handleAddItem(formData.redEnvelopeList, 'activityRedEnvelope')">添加</el-button>
                <div v-for="item in formData.redEnvelopeList" class="box-item">
                  <el-row :gutter="8" align="middle" style="width: 100%;">
                    <el-col :span="5">
                      红包
                    </el-col>
                    <el-col :span="15">
                      <el-input-number v-model="item.activityRedEnvelope" :min="0" style="width: 90%;"
                        :controls="false"></el-input-number>
                    </el-col>
                    <el-col :span="4" style="display: flex;align-items: center;">
                      <div class="icon"
                        @click="formData.redEnvelopeList.splice(formData.redEnvelopeList.indexOf(item), 1)">
                        <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                      </div>
                    </el-col>
                  </el-row>
                </div>
              </div>
            </el-form-item>
          </el-col>

          <el-col :xs="24" :sm="12" :md="12" :lg="6" class="form-col">
            <el-form-item label="购物金" prop="shoppingGoldList">
              <div class="dynamic-list">
                <el-button
                  @click.stop="handleAddItem(formData.shoppingGoldList, 'activityShoppingGoldRecharge', 'activityShoppingGoldEarned')">
                  添加
                </el-button>
                <div v-for="(item, index) in formData.shoppingGoldList" class="box-item">
                  <el-row :gutter="8" align="middle">
                    <el-col :span="10" style="display: flex;align-items: center;">
                      <span style="margin-right: 5px;">充</span>
                      <el-form-item :prop="`shoppingGoldList.${index}.activityShoppingGoldRecharge`"
                        :rules="rules.activityShoppingGoldRecharge">
                        <el-input-number v-model="item.activityShoppingGoldRecharge" :min="0" :controls="false" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="10" style="display: flex;align-items: center;">
                      <span style="margin-right: 5px;">得</span>
                      <el-form-item :prop="`shoppingGoldList.${index}.activityShoppingGoldEarned`"
                        :rules="rules.activityShoppingGoldEarned">
                        <el-input-number v-model="item.activityShoppingGoldEarned" :min="0" :controls="false" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="4" style="display: flex;align-items: center;">
                      <div class="icon"
                        @click="formData.shoppingGoldList.splice(formData.shoppingGoldList.indexOf(item), 1)">
                        <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                      </div>
                    </el-col>
                  </el-row>
                </div>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button plain icon="Close" @click="activteVisable = false">取消</el-button>
          <el-button type="primary" icon="Check" @click="submitBtn" :loading="loading">
            提交
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { getDetails } from "@/api/calculation/materialarchive/materialarchive.js";
import { defineEmits } from 'vue';
const { proxy } = getCurrentInstance()
const activteVisable = defineModel('activteVisable', { default: false, type: Boolean })
const formData = ref({
  crossStoreList: [{ activityCrossStoreFull: 0, activityCrossStoreReduction: 0 }],
  couponList: [{ activityCoupon: 0 }],
  redEnvelopeList: [{ activityRedEnvelope: 0 }],
  shoppingGoldList: [{ activityShoppingGoldRecharge: 0, activityShoppingGoldEarned: 0 }],
  // has88vip: "0",
});
const loading = ref(false)
// 自定义校验规则
const validateCrossStore = (rule, value, callback) => {
  const str = rule.field.split('.')[1]
  const index = Number(str) // 获取数组索引
  const item = formData.value.crossStoreList[index];
  if (item.activityCrossStoreFull && item.activityCrossStoreReduction) {
    if (Number(item.activityCrossStoreReduction) >= Number(item.activityCrossStoreFull)) {
      return callback(new Error('减的金额必须小于满的金额'));
    }
  }
  callback();
};
const validateShoppingGold = (rule, value, callback) => {
  const str = rule.field.split('.')[1]
  const index = Number(str)
  const item = formData.value.shoppingGoldList[index];
  if (item.activityShoppingGoldRecharge && item.activityShoppingGoldEarned) {
    if (Number(item.activityShoppingGoldEarned) <= Number(item.activityShoppingGoldRecharge)) {
      return callback(new Error('得的金额必须大于充的金额'));
    }
  }
  callback();
};

// 表单校验规则
const rules = reactive({
  // crossStoreList: {
  //   type: 'array',
  //   required: false,
  //   defaultField: {

  //   }
  // },
  // shoppingGoldList: {
  //   type: 'array',
  //   required: false,
  //   defaultField: {
  //     activityShoppingGoldRecharge: { validator: validateShoppingGold },
  //     activityShoppingGoldEarned: { validator: validateShoppingGold }
  //   }
  // }
  activityCrossStoreFull: { validator: validateCrossStore, },
  activityCrossStoreReduction: { validator: validateCrossStore, },
  activityShoppingGoldRecharge: { validator: validateShoppingGold },
  activityShoppingGoldEarned: { validator: validateShoppingGold }
});
const emits = defineEmits(['changeData']);
function handleAddItem (list, key1, key2) {
  const newItem = {
    [key1]: 0
  };
  if (key2) {
    newItem[key2] = 0;
  }
  list.push(newItem);
}
const props = defineProps({
  activityId: {
    type: String,
    default: null
  },
  listInfo: {
    type: Object,
    default: () => ({})
  }
})
const activityId = ref(null)
watch(() => [props.activityId, props.listInfo], ([newVal, newList]) => {
  activityId.value = newVal
  if (newList && newList.activityId) {
    formData.value = { ...newList }
    // formData.value.has88vip = newList.has88vip ? newList.has88vip + '' : "0"
  }
  if (newList.crossStoreList && newList.crossStoreList?.length == 0) {
    formData.value.crossStoreList = [{ activityCrossStoreFull: 0, activityCrossStoreReduction: 0 }]
  }
  if (newList.couponList && newList.couponList?.length == 0) {
    formData.value.couponList = [{ activityCoupon: 0 }]
  }
  if (newList.redEnvelopeList && newList.redEnvelopeList?.length == 0) {
    formData.value.redEnvelopeList = [{ activityRedEnvelope: 0 }]
  }
  if (newList.shoppingGoldList && newList.shoppingGoldList?.length == 0) {
    formData.value.shoppingGoldList = [{ activityShoppingGoldRecharge: 0, activityShoppingGoldEarned: 0 }]
  }
}, { immediate: true })
function submitBtn () {
  loading.value = true
  proxy.$refs.formRef.validate(async valid => {
    if (valid) {
      const fullListres = formData.value.crossStoreList.map(res => {
        if (res.activityCrossStoreFull > 0 && res.activityCrossStoreReduction > 0) {
          return {
            ...res,
            minPurchasePrice: (res.activityCrossStoreReduction / res.activityCrossStoreFull).toFixed(6),
          }
        } else {
          return {
            ...res,
            minPurchasePrice: 0,
          }
        }
      })
      const shoppListres = formData.value.shoppingGoldList.map(res => {
        if (res.activityShoppingGoldEarned > 0 && res.activityShoppingGoldRecharge > 0) {
          return {
            ...res,
            minPurchasePrice: (res.activityShoppingGoldEarned / res.activityShoppingGoldRecharge).toFixed(6),
          }
        } else {
          return {
            ...res,
            minPurchasePrice: 0,
          }
        }
      })
      const maxfullListres = fullListres.reduce((max, current) =>
        (max === null || current.minPurchasePrice > max.minPurchasePrice) ? current : max,
        null);
      const maxshoppListres = shoppListres.reduce((max, current) =>
        (max === null || current.minPurchasePrice > max.minPurchasePrice) ? current : max,
        null);
      const maxcoupon = formData.value.couponList.reduce((max, current) =>
        (max === null || current.activityCoupon > max.activityCoupon) ? current : max,
        null)
      const maxredEnvelope = formData.value.redEnvelopeList.reduce((max, current) =>
        (max === null || current.activityRedEnvelope > max.activityRedEnvelope) ? current : max,
        null)
      const result = {
        activityCrossStoreFull: maxfullListres.activityCrossStoreFull,
        activityCrossStoreReduction: maxfullListres.activityCrossStoreReduction,
        activityShoppingGoldRecharge: maxshoppListres.activityShoppingGoldRecharge,
        activityShoppingGoldEarned: maxshoppListres.activityShoppingGoldEarned,
        activityCoupon: maxcoupon.activityCoupon,
        activityRedEnvelope: maxredEnvelope.activityRedEnvelope,
        // has88vip: formData.value.has88vip,
        activityId: activityId.value,
      }
      getDetails(formData.value).then(res => {
        emits('changeData', result)
        loading.value = false
      })
    }
  })

}
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.icon {
  width: 23px;
  height: 23px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.box-item {
  width: 100%;
  margin: 10px 0;
  display: flex;
  align-items: center;
}

::v-deep .el-form-item {
  display: flex;
  flex-direction: column;
  margin-right: 0;
}

::v-deep .el-form-item__content {
  display: flex;
  flex-direction: column;
}

/* 响应式样式 */
.responsive-form {
  padding: 10px;
}

.form-col {
  margin-bottom: 12px;
}

.dynamic-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.box-item {
  padding: 8px;
  border-radius: 4px;
}

/* 小屏幕适配 */
@media (max-width: 768px) {
  .responsive-form {
    label.el-form-item__label {
      width: auto !important;
      margin-right: 8px;
    }

    .el-form-item__content {
      flex: 1;
    }

    .el-input-number {
      width: 100% !important;
    }

    .el-col {
      padding-right: 0 !important;
    }
  }
}

/* 超小屏幕适配 */
@media (max-width: 480px) {
  .box-item .el-col {
    width: 100% !important;
    margin-bottom: 8px;

    &:last-child {
      margin-bottom: 0;
    }
  }
}
</style>
