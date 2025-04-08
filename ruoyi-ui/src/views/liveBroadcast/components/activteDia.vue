<template>
  <div>
    <el-dialog v-model="activteVisable" title="活动详情" width="80%" draggable destroy-on-close>
      <el-form :model="formData" ref="formRef" :inline="true" label-width="68px">
        <el-row>
          <el-col :span="4">
            <el-form-item label="88vip" prop="has88vip" style="display: flex;flex-direction: row;">
              <el-radio-group v-model="formData.has88vip" class="ml-4">
                <el-radio value="0">是</el-radio>
                <el-radio value="1">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="width: 100%;">
          <el-col :span="6">
            <el-form-item label="跨店满减" prop="crossStoreList">
              <div>
                <el-button
                  @click.stop="handleAddItem(formData.crossStoreList, 'activityCrossStoreFull', 'activityCrossStoreReduction')">添加</el-button>
              </div>
              <div v-for="item in formData.crossStoreList" class="box-item">
                <el-row :gutter="10">
                  <el-col :span="10" style="display: flex;align-items: center;">满：
                    <el-input-number v-model="item.activityCrossStoreFull" :min="0" /></el-col>
                  <el-col :span="10" style="display: flex;align-items: center;">减：
                    <el-input-number v-model="item.activityCrossStoreReduction" :min="0" /></el-col>
                  <el-col :span="4" style="display: flex;align-items: center;">
                    <div class="icon" @click="formData.crossStoreList.splice(formData.crossStoreList.indexOf(item), 1)">
                      <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="优惠券" prop="couponList">
              <div>
                <el-button @click.stop="handleAddItem(formData.couponList, 'activityCoupon')">添加</el-button>
              </div>
              <div v-for="item in formData.couponList" class="box-item">
                <el-row :gutter="10" :align="'middle'" style="width: 100%;">
                  <el-col :span="5">
                    优惠券：
                  </el-col>
                  <el-col :span="15">
                    <el-input-number v-model="item.activityCoupon" :min="0" style="width: 100%;" />
                  </el-col>
                  <el-col :span="4" style="display: flex;align-items: center;">
                    <div class="icon" @click="formData.couponList.splice(formData.couponList.indexOf(item), 1)">
                      <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="红包" prop="redEnvelopeList">
              <div>
                <el-button @click.stop="handleAddItem(formData.redEnvelopeList, 'activityRedEnvelope')">添加</el-button>
              </div>
              <div v-for="item in formData.redEnvelopeList" class="box-item">
                <el-row :gutter="10" :align="'middle'">
                  <el-col :span="20" style="display: flex;align-items: center;">
                    <span style="width: 45px;"> 红包： </span>
                    <el-input-number v-model="item.activityRedEnvelope" :min="0" style="width: 90%;"></el-input-number>
                  </el-col>
                  <el-col :span="4" style="display: flex;align-items: center;">
                    <div class="icon"
                      @click="formData.redEnvelopeList.splice(formData.redEnvelopeList.indexOf(item), 1)">
                      <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="6">
            <el-form-item label="购物金" prop="shoppingGoldList">
              <div>
                <el-button
                  @click.stop="handleAddItem(formData.shoppingGoldList, 'activityShoppingGoldRecharge', 'activityShoppingGoldEarned')">
                  添加
                </el-button>
              </div>
              <div v-for="item in formData.shoppingGoldList" class="box-item">
                <el-row :gutter="10">
                  <el-col :span="10" style="display: flex;align-items: center;"> 充：
                    <el-input-number v-model="item.activityShoppingGoldRecharge" maxlength="50" :min="0" />
                  </el-col>
                  <el-col :span="10" style="display: flex;align-items: center;">得：
                    <el-input-number v-model="item.activityShoppingGoldEarned" maxlength="50" :min="0" />
                  </el-col>
                  <el-col :span="4" style="display: flex;align-items: center;">
                    <div class="icon"
                      @click="formData.shoppingGoldList.splice(formData.shoppingGoldList.indexOf(item), 1)">
                      <img src="@/assets/icons/minus.png" style="width: 100%;height: 100%;" />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button plain icon="Close" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" icon="Check" @click="submitBtn">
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
const activteVisable = defineModel('activteVisable', { default: false, type: Boolean })
const formData = ref({
  crossStoreList: [{ activityCrossStoreFull: 0, activityCrossStoreReduction: 0 }],
  couponList: [{ activityCoupon: 0 }],
  redEnvelopeList: [{ activityRedEnvelope: 0 }],
  has88vip: "1",
  shoppingGoldList: [{ activityShoppingGoldRecharge: 0, activityShoppingGoldEarned: 0 }]
});
// const crossStoreList = ref([{
//   activityCrossStoreFull: 0,
//   activityCrossStoreReduction: 0
// }]);
// const couponList = ref([{
//   activityCoupon: 0
// }]);
// const redEnvelopeList = ref([{
//   activityRedEnvelope: 0
// }]);
// const has88vip = ref("1");
// const shoppingGoldList = ref([{
//   activityShoppingGoldRecharge: 0,
//   activityShoppingGoldEarned: 0
// }]);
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
  if (newList.crossStoreList && newList.crossStoreList?.length > 0 && newList.couponList && newList.couponList?.length > 0 && newList.redEnvelopeList && newList.redEnvelopeList?.length > 0 && newList.shoppingGoldList?.length > 0 && newList.shoppingGoldList) {
    formData.value = { ...newList }
    formData.value.has88vip = newList.has88vip || "1"
    formData.value.activityId = activityId.value
  } else {
    formData.value = {
      activityId: activityId.value,
      crossStoreList: [{ activityCrossStoreFull: 0, activityCrossStoreReduction: 0 }],
      couponList: [{ activityCoupon: 0 }],
      redEnvelopeList: [{ activityRedEnvelope: 0 }],
      has88vip: "1",
      shoppingGoldList: [{ activityShoppingGoldRecharge: 0, activityShoppingGoldEarned: 0 }]
    }
  }
}, { immediate: true })
function submitBtn () {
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
    has88vip: formData.value.has88vip,
    activityId: activityId.value,
  }
  getDetails(formData.value).then(res => {
    emits('changeData', result)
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
</style>
