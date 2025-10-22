<template>
  <div class="app-container">
    <mechanismItem @addMain="handleAddMain" @submitForm="handleSubmitForm"></mechanismItem>

    <el-table :data="mechanismList" @selection-change="handleSelectionChange" row-key="uniqueId" ref="tableRef"
      :expand-row-keys="expandedKeys" height="60vh">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="expand">
        <template #default="props">
          <el-table :data="props.row.priceContractApplicationGrandsons" :border="true" row-key="uniqueId"
            ref="tableProRef">
            <el-table-column v-for="value in filterColumns" :label="value.label" :prop="value.prop" :width="value.width"
              :fixed="value.fixed" show-overflow-tooltip align="center">
              <template #default="scope">
                {{ value.formatter(scope.row[value.prop]) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="200" fixed="right">
              <template #default="scope">
                <el-button link type="primary" icon="Edit"
                  @click="handleProUpdate(props.$index, scope.$index)">修改</el-button>
                <el-button link type="primary" icon="Delete"
                  @click="handleProDelete(props.$index, scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column v-for="value in filteredColumns" :label="value.label" :prop="value.prop" :width="value.width"
        show-overflow-tooltip align="center" />
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="Plus" @click="handleAddProduct(scope.$index)">添加商品</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.$index)">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.$index)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <mechanismCSKA v-model:title="title" v-model:open="cskaopen" v-model:editForm="editcskaForm"
      @submitForm="submitForm" ref="mechanismCSKARef" />
    <mechanismDistribu v-model:title="title" v-model:open="distribuopen" v-model:editForm="editmechanismForm"
      @submitForm="submitForm" ref="mechanismDistribuRef" />
    <mechanismJD v-model:title="title" v-model:open="jdopen" v-model:editForm="editjdForm" @submitForm="submitForm"
      ref="mechanismJDRef" />
    <priceContractProduct v-model:title="title" v-model:open="productopen" v-model:mainForm="currentMianForm"
      v-model:channelType="mainForm.channel" v-model:terminalSalesArea="mainForm.terminalSalesArea"
      v-model:editForm="editproductForm" @submitForm="submitProForm" ref="productRef" />
  </div>
</template>

<script setup name="Mechanism">
import { getDetail } from '@/api/mechanism'
import mechanismCSKA from "@/views/pricecontract/compents/mechanismCSKA.vue";
import mechanismDistribu from "@/views/pricecontract/compents/mechanismDistribu.vue";
import mechanismJD from "@/views/pricecontract/compents/mechanismJD.vue";
import mechanismItem from "@/views/pricecontract/compents/mechanismItem.vue";
import priceContractProduct from "@/views/pricecontract/compents/product.vue";
import { ref, watch } from "vue";
const { proxy } = getCurrentInstance();
const { price_contract_product_nature, price_contract_business_scenario, offline_result } = proxy.useDict('price_contract_product_nature', 'price_contract_business_scenario', 'offline_result');
const mechanismList = ref([]);
const cskaopen = ref(false);
const distribuopen = ref(false);
const jdopen = ref(false);
const productopen = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const mechanismCSKARef = ref(null);
const mechanismDistribuRef = ref(null);
const mechanismJDRef = ref(null);
const productRef = ref(null);
const editmechanismForm = ref({});
const editcskaForm = ref({});
const editjdForm = ref({});
const currentIndex = ref(null);
const currentItemIndex = ref(null);
const editproductForm = ref({});
const expandedKeys = ref([]);
const mainForm = ref({
  businessBackground: "0",
  channel: "1",
  terminalSalesArea: "0"
})
const currentMianForm = ref({});
const channelMap = {
  "1": "线上分销",
  "2": "京东",
  "3": "CS/KA",
}
const allColumns = [
  {
    label: '业务场景', width: '170px', fixed: 'left',
    prop: 'businessScenario',
    visible: { 2: true, 3: false, 1: false },
    formatter: (v) => price_contract_business_scenario.value.find(item => item.value == v)?.label
  },
  {
    label: '客户名称', width: '170px', fixed: 'left',
    prop: 'customerName',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '终端销售渠道', width: '170px',
    prop: 'terminalSalesChannel',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '原供货价',
    prop: 'originalSupplyPrice',
    visible: { 2: true, 3: false, 1: false },
    formatter: (v) => v || '-'
  },
  {
    label: '原供货折扣', width: '170px',
    prop: 'originalSupplyDiscount',
    visible: { 2: true, 3: false, 1: false },
    formatter: (v) => v || '-'
  },
  {
    label: '申请单位供货价', width: '170px',
    prop: 'appliedSupplyPrice',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请供货折扣', width: '170px',
    prop: 'appliedSupplyDiscount',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '配赠类型',
    prop: 'incentiveType',
    visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v || '-'
  },
  {
    label: '配赠比例',
    prop: 'incentiveRatio',
    visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v || '-'
  },
  {
    label: '返利方式',
    prop: 'rebateMethod',
    visible: { 2: false, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '返货比例',
    prop: 'rebateGoodsRatio',
    visible: { 2: false, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '返现金额',
    prop: 'rebateCashAmount',
    visible: { 2: false, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请终端销售政策', width: '170px',
    prop: 'appliedTerminalPolicy',
    visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v || '-'
  },
  {
    label: '供货底价',
    prop: 'supplyFloorPrice',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '供货底价折扣率', width: '170px',
    prop: 'supplyFloorDiscountRate',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '经销商毛保比例', width: '170px',
    prop: 'distributorGrossMarginGuarantee',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '渠道商毛保比例', width: '170px',
    prop: 'channelPartnerGrossMarginGuarantee',
    visible: { 2: false, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '满足毛保要求的最低价格', width: '170px',
    prop: 'minPriceForGmg',
    visible: { 2: false, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请终端销售价-日常', width: '170px',
    prop: 'appliedDailyRetailPrice',
    visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请终端销售机制-日常', width: '170px',
    prop: 'appliedDailyMechanism',
    visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请终端销售价-大促', width: '170px',
    prop: 'appliedPromoRetailPrice',
    visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '申请终端销售机制-大促', width: '170px',
    prop: 'appliedPromoMechanism',
    visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '执行开始时间', width: '170px',
    prop: 'effectiveStartTime',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '执行结束时间', width: '170px',
    prop: 'effectiveEndTime',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '备注',
    prop: 'remarks',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: 'A价评估结果', width: '170px',
    prop: 'priceAEvaluation',
    visible: { 2: true, 3: false, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label || '-'
  },
  {
    label: '二手价评估结果', width: '170px',
    prop: 'secondHandPriceEvaluation',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label || '-'
  },
  {
    label: '毛利率',
    prop: 'grossMargin',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v || '-'
  },
  {
    label: '毛利率评估结果', width: '170px',
    prop: 'grossMarginEvaluation',
    visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label || '-'
  }
];
// 根据当前渠道筛选可见列
const filteredColumns = computed(() => {
  return allColumns.filter(col => col.visible[mainForm.value.channel]);
});
const tableColumns = [
  { label: '产品编码', fixed: 'left', prop: 'productCode', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
  { label: '产品名称', width: '170px', fixed: 'left', prop: 'productName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
  { label: '产品规格', prop: 'productSpec', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
  {
    label: '产品性质', prop: 'productNature', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_product_nature.value.find(item => item.value == v)?.label
  },
  { label: '零售价', prop: 'retailPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
  { label: '数量', prop: 'quantity', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
  { label: '库存总量', prop: 'totalInventory', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v || '' },
  { label: '目标销售量', prop: 'targetSalesVolume', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v || '', formatter: (v) => v || '' },
  { label: 'A价', prop: 'priceA', visible: { 2: true, 3: false, 1: true }, formatter: (v) => v || '' },
  { label: '二手价', prop: 'secondHandPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v || '' },
]
const filterColumns = computed(() => {
  return tableColumns.filter(col => col.visible[mainForm.value.channel]);
});
watch(() => mainForm.value.channel, (newVal, oldVal) => {
  if (newVal != oldVal) {
    mechanismList.value = []
  }
});
// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAddMain (form) {
  mainForm.value = { ...form }

  title.value = "添加" + channelMap[mainForm.value.channel];
  if (mainForm.value.channel == '1') {
    distribuopen.value = true;
    cskaopen.value = false;
    jdopen.value = false;
    mechanismDistribuRef.value?.resetForm();
  } else if (mainForm.value.channel == '2') {
    jdopen.value = true;
    distribuopen.value = false;
    cskaopen.value = false;
    mechanismJDRef.value?.resetForm();
  } else if (mainForm.value.channel == '3') {
    cskaopen.value = true;
    jdopen.value = false;
    distribuopen.value = false;
    mechanismCSKARef.value?.resetForm();
  }
}

function submitForm (form) {
  distribuopen.value = false;
  cskaopen.value = false;
  jdopen.value = false;
  console.log(form);
  if (title.value == "添加" + channelMap[mainForm.value.channel]) {
    mechanismList.value.push(form);
    console.log(mechanismList.value);
  } else {
    mechanismList.value[currentIndex.value] = form;
  }
}
function submitProForm (form) {
  productopen.value = false;
  if (title.value.includes("添加")) {
    console.log('添加', currentItemIndex.value);
    mechanismList.value[currentIndex.value].priceContractApplicationGrandsons.push(form);
  } else {
    console.log('修改', currentItemIndex.value);
    mechanismList.value[currentIndex.value].priceContractApplicationGrandsons[currentItemIndex.value] = form;
  }
}
function handleUpdate (index) {
  currentIndex.value = index;
  currentItemIndex.value = null
  title.value = "修改" + channelMap[mainForm.value.channel];
  if (mainForm.value.channel == '1') {
    distribuopen.value = true;
    cskaopen.value = false;
    jdopen.value = false;
    mechanismDistribuRef.value?.resetForm();
    mechanismDistribuRef.value?.emiteditDate(mechanismList.value[index]);
  } else if (mainForm.value.channel == '2') {
    jdopen.value = true;
    distribuopen.value = false;
    cskaopen.value = false;
    mechanismJDRef.value?.resetForm();
    mechanismJDRef.value?.emiteditDate(mechanismList.value[index]);
  } else if (mainForm.value.channel == '3') {
    cskaopen.value = true;
    jdopen.value = false;
    distribuopen.value = false;
    mechanismCSKARef.value?.resetForm();
    mechanismCSKARef.value?.emiteditDate(mechanismList.value[index]);
    mechanismCSKARef.value?.emitMainDate(mainForm.value);
  }

}
function handleProUpdate (index, itemIndex) {
  currentIndex.value = index;
  currentItemIndex.value = itemIndex;
  title.value = "修改商品";
  productopen.value = true;
  editproductForm.value = mechanismList.value[index].priceContractApplicationGrandsons[itemIndex];
  console.log(mechanismList.value[index].priceContractApplicationGrandsons[itemIndex]);

}
function handleDelete (index) {
  mechanismList.value.splice(index, 1);
}
function handleProDelete (index, itemIndex) {
  mechanismList.value[index].priceContractApplicationGrandsons.splice(itemIndex, 1);
}

function handleAddProduct (index) {
  currentIndex.value = index;
  currentItemIndex.value = null
  currentMianForm.value = mechanismList.value[index];
  expandedKeys.value = [mechanismList.value[index].uniqueId]
  title.value = "添加商品";
  productopen.value = true;
  productRef.value?.emitDate(currentMianForm.value);
  productRef.value?.resetForm();
}
function handleSubmitForm (type) {
  if (mechanismList.value.length == 0) {
    proxy.$modal.msgError('请添加机制');
    return;
  }
  if (type == 'submit') {
    console.log('提交成功');
    const obj = {
      ...mainForm.value,
      priceContractApplicationSons: mechanismList.value.map(item => ({
        ...item
      }))
    }
    getDetail(obj).then(res => {
      console.log(res);
      proxy.$modal.msgSuccess('提交成功');
    })
  } else if (type == 'calculate') {
    console.log('测算成功');

    proxy.$modal.msgSuccess('测算成功');
  }
}
</script>
