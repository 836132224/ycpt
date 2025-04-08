<template>
  <div>
    <el-dialog v-model="activteVisable" title="活动详情" width="80%" draggable destroy-on-close>
      <el-row :gutter="20" style="width: 100%;">
        <el-col :span="5">
          <div class="box">
            <div class="box-title"
              @click="handleAddItem(crossStoreFull, 'activityCrossStoreFull', 'activityCrossStoreReduction')">
              跨店满减
              <CirclePlus class="icon" />
            </div>
            <div v-for="item in crossStoreFull" class="box-item">
              <el-row :gutter="10">
                <el-col :span="12" style="display: flex;align-items: center;">满：
                  <el-input-number v-model="item.activityCrossStoreFull" :min="0" /></el-col>
                <el-col :span="12" style="display: flex;align-items: center;">减：
                  <el-input-number v-model="item.activityCrossStoreReduction" :min="0" /></el-col>
              </el-row>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="box">
            <div class="box-title" @click="handleAddItem(coupon, 'activityCoupon')">
              优惠券
              <CirclePlus class="icon" />
            </div>
            <div v-for="item in coupon" class="box-item">
              <span style="width: 65px;">优惠券：</span>
              <el-input-number v-model="item.activityCoupon" :min="0"></el-input-number>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="box">
            <div class="box-title" @click="handleAddItem(redEnvelope, 'activityRedEnvelope')">
              红包
              <CirclePlus class="icon" />
            </div>
            <div v-for="item in redEnvelope" class="box-item">
              <span style="width: 45px;"> 红包： </span>
              <el-input-number v-model="item.activityRedEnvelope" :min="0"></el-input-number>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="box">
            <div class="box-title">
              88vip
              <CirclePlus class="icon" />
            </div>
            <div>
              <el-radio-group v-model="has88vip" class="ml-4">
                <el-radio value="0">是</el-radio>
                <el-radio value="1">否</el-radio>
              </el-radio-group>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="box">
            <div class="box-title"
              @click="handleAddItem(shoppingGoldRecharge, 'activityShoppingGoldRecharge', 'activityShoppingGoldEarned')">
              购物金
              <CirclePlus class="icon" />
            </div>
            <div v-for="item in shoppingGoldRecharge" class="box-item">
              <el-row :gutter="10">
                <el-col :span="12" style="display: flex;align-items: center;"> 充：
                  <el-input-number v-model="item.activityShoppingGoldRecharge" maxlength="50" :min="0" />
                </el-col>
                <el-col :span="12" style="display: flex;align-items: center;">得：
                  <el-input-number v-model="item.activityShoppingGoldEarned" maxlength="50" :min="0" />
                </el-col>
              </el-row>
            </div>
          </div>
        </el-col>
      </el-row>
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
const crossStoreFull = ref([{
  activityCrossStoreFull: 0,
  activityCrossStoreReduction: 0
}]);
const coupon = ref([{
  activityCoupon: 0
}]);
const redEnvelope = ref([{
  activityRedEnvelope: 0
}]);
const has88vip = ref("1");
const shoppingGoldRecharge = ref([{
  activityShoppingGoldRecharge: 0,
  activityShoppingGoldEarned: 0
}]);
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
  }
})
const activityId = ref(null)
watch(() => props.activityId, (newVal, oldVal) => {
  activityId.value = newVal
}, { immediate: true })
function submitBtn () {
  const fullListres = crossStoreFull.value.map(res => {
    return {
      ...res,
      minPurchasePrice: (res.activityCrossStoreReduction / res.activityCrossStoreFull).toFixed(2),
    }
  })
  const shoppListres = shoppingGoldRecharge.value.map(res => {
    return {
      ...res,
      minPurchasePrice: (res.activityShoppingGoldEarned / res.activityShoppingGoldRecharge).toFixed(2),
    }
  })
  const maxfullListres = fullListres.reduce((max, current) =>
    (max === null || current.minPurchasePrice > max.minPurchasePrice) ? current : max,
    null);
  const maxshoppListres = shoppListres.reduce((max, current) =>
    (max === null || current.minPurchasePrice > max.minPurchasePrice) ? current : max,
    null);
  const maxcoupon = coupon.value.reduce((max, current) =>
    (max === null || current.activityCoupon > max.activityCoupon) ? current : max,
    null)
  const maxredEnvelope = redEnvelope.value.reduce((max, current) =>
    (max === null || current.activityRedEnvelope > max.activityRedEnvelope) ? current : max,
    null)
  const result = {
    activityCrossStoreFull: maxfullListres.activityCrossStoreFull,
    activityCrossStoreReduction: maxfullListres.activityCrossStoreReduction,
    activityShoppingGoldRecharge: maxshoppListres.activityShoppingGoldRecharge,
    activityShoppingGoldEarned: maxshoppListres.activityShoppingGoldEarned,
    activityCoupon: maxcoupon.activityCoupon,
    activityRedEnvelope: maxredEnvelope.activityRedEnvelope,
    has88vip: has88vip.value,
  }
  emits('changeData', result)
  // getDetails().then(res => {
  //   emits('changeData', result)
  // })
}
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.box {
  display: flex;
  width: 100%;
  margin-bottom: 10px;
  // justify-content: center;
  align-items: center;
  flex-direction: column;

  &-title {
    display: flex;
    align-items: center;
    cursor: pointer;
  }

  &-item {
    margin: 10px 0;
    display: flex;
    align-items: center;
  }


  .icon {
    width: 1em;
    height: 1em;
    margin-left: 10px
  }
}
</style>
