<template>
  <div>
    <el-switch v-model="isTrue" active-text="全部展开" inactive-text="全部收起" @change="changeExpandAll" />
    <el-table v-loading="loading" v-if="refreshTable" :data="mainList" @selection-change="handleSelectionChange"
      row-key="id" ref="tableRef" :expand-row-keys="isExpandAll">
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
      <el-table-column type="expand">
        <template #default="props">
          <el-table :data="props.row.costEstimationProductList" :border="true" :span-method="objectSpanMethod">
            <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed"
              show-overflow-tooltip v-for="item in columnList" :key="item.prop" :width="item.width">
              <template #default="scope">
                <span v-if="item.prop != 'costEstimationProductFileList'">
                  {{ item.formatter(scope.row[item.prop]) }}
                </span>
                <span v-else>
                  <el-button link type="primary" @click="handleClick(scope.row)"
                    v-if="scope.row.costEstimationProductFileList?.length > 0"> 查看 </el-button>
                  <span v-else>-</span>
                </span>
              </template>
            </el-table-column>
            <el-table-column v-if="!isEdit && props.row.approvalStatus == 0" label="提交状态" prop="def3" align="center"
              fixed="right" width="120">
              <template #default="innerScope">
                <el-button link type="primary" @click="handleSubmission(innerScope.row, props.row)"
                  v-if="innerScope.row.def3 ? JSON.parse(innerScope.row.def3)?.approvalStatus == 0 : false"
                  v-hasPermi="['approval:main:pass']">
                  {{ approvalStatusMap(innerScope.row.def3) }}
                </el-button>
                <span v-if="innerScope.row.def3 ? JSON.parse(innerScope.row.def3).approvalStatus == 1 : false">
                  {{ approvalStatusMap(innerScope.row.def3) }}
                </span>
              </template>
            </el-table-column>
            <slot name="productItem"></slot>
            <el-table-column v-if="$slots.productColumn" label="操作" align="center" fixed="right" width="120">
              <template #default="innerScope">
                <slot name="productColumn" :outerRow="props.row" :innerRow="innerScope.row"></slot>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column :label="item.label" :prop="item.prop" align="center" show-overflow-tooltip
        v-for="item in tableColumn" :key="item.prop">
        <template #default="scope">
          {{ item.formatter(scope.row[item.prop]) }}
        </template>
      </el-table-column>
      <el-table-column label="流程状态" align="center" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleReport(scope.row)">查看流程</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right">
        <template #default="scope">
          <div v-if="isEdit">
            <el-button link type="primary" @click="handleRevoke(scope.row)" v-hasPermi="['approval:main:edit']"
              v-if="scope.row.approvalStatus === '0'">撤销</el-button>
            <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['approval:main:edit']"
              v-if="scope.row.approvalStatus === '3'">复用</el-button>
            <el-button link type="primary" @click="handleDelete(scope.row)" v-hasPermi="['approval:main:remove']"
              v-if="scope.row.approvalStatus === '3'">删除</el-button>
          </div>
          <slot name="tableColumn" :scope="scope.row" v-if="$slots.tableColumn"></slot>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <el-dialog title="成本测算审批流程" v-model="stepListOpen" width="80%" append-to-body draggable destroy-on-close>
      <stepItem v-model:stepList="stepList"></stepItem>
    </el-dialog>
  </div>
</template>
<script setup>
import { watch } from "vue";
import imgLists from "../componts/imgLists.vue";
import stepItem from "../componts/stepItem.vue";
import { listMain, getMain, delMain, addMain, updateMain, updateMainBatch } from "@/api/cost/calculation/main.js";
import { getProcess } from "@/api/cost/index.js";

const queryParams = defineModel('queryParams', { type: Object, default: () => ({}) });
const isEdit = defineModel('isEdit', { type: Boolean, default: false });
const apiName = defineModel('apiName', { type: Function, default: () => { } });

const emit = defineEmits(['selection-change', 'update', 'delete', 'revoke', 'submission']);
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const mainList = ref([]);
const loading = ref(true);
const isExpandAll = ref([])
const isTrue = ref(false)
const refreshTable = ref(true)
const total = ref(0)
const tableRef = ref(null)
const stepList = ref([])
const stepListOpen = ref(false)
const approvalStatusList = ref([
  { label: '审批中', value: '0' },
  { label: '已通过', value: '1' },
  { label: '已驳回', value: '2' },
  { label: '已撤销', value: '3' },
])
const approvalList = ref([
  { label: '待提交', value: '0' },
  { label: '已提交', value: '1' },
])
const columnList = ref([
  { label: '产品名称', prop: 'productName', fixed: 'left', formatter: (v) => v },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 180, formatter: (v) => v?.toFixed(3) },
  { label: '产品等级', prop: 'productGrade', formatter: (v) => v },
  { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
  { label: '预计上市时间', prop: 'expectedTime', width: 180, formatter: (v) => v },
  { label: '预估成本', prop: 'estimatedCost', formatter: (v) => v?.toFixed(3) },
  { label: '主体', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '测算场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 180, formatter: (v) => v.length > 0 ? '查看' : '-' },
  // {
  //   label: '提交状态', prop: 'def3', width: 180,
  //   formatter: (v) =>, fixed: 'right'
  // },
])
const tableColumn = ref([
  { label: '审批编号', prop: 'approvalNo', formatter: (v) => v },
  // { label: '主体', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  // { label: '测算场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label },
  { label: '是否二次测算', prop: 'hasSecond', formatter: (v) => v == 1 ? '是' : '否' },
  { label: '审批状态', prop: 'approvalStatus', formatter: (v) => approvalStatusList.value.find(item => item.value == v)?.label },
])
function approvalStatusMap (val) {
  return approvalList.value.find(item => item.value == JSON.parse(val).approvalStatus)?.label
}
function changeExpandAll () {
  refreshTable.value = false
  if (isTrue.value) isExpandAll.value = mainList.value.map(res => res.id)
  else isExpandAll.value = []
  nextTick(() => {
    refreshTable.value = true;
  });
}
const resultByIndex = ref([])
const spanArr = ref([])
async function getList () {
  loading.value = true;
  apiName.value(queryParams.value).then(response => {
    mainList.value = response.rows;
    if (!isEdit.value) calcSpans()
    isExpandAll.value[0] = mainList.value[0]?.id
    total.value = response.total;
    loading.value = false;
  }).catch(err => {
    console.log(err)
    loading.value = false;
  })
}
function handleSelectionChange (selection) {
  emit('selection-change', selection);
}
function handleUpdate (row) {
  emit('update', row);
}
function handleRevoke (row) {
  emit('revoke', row);
}
function handleDelete (row) {
  emit('delete', row);
}
function handleSubmission (row, outerRow) {
  emit('submission', row, outerRow)
}
function cleartable () {
  tableRef.value.clearSelection()
}
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () {
  prevListVisible.value = false
}
function handleReport (row) {
  stepListOpen.value = false
  getProcess({ instanceCode: row.approvalId }).then(res => {
    stepList.value = res.data
    stepListOpen.value = true
  })
}

const objectSpanMethod = ({ row, column, rowIndex, columnIndex }) => {
  if (column.property === 'def3') {
    const span = spanArr.value[rowIndex];
    if (span > 0) {
      return {
        rowspan: span,
        colspan: 1
      };
    } else {
      return {
        rowspan: 0,
        colspan: 0
      };
    }

  }
};
function remixDate () {
  mainList.value.forEach(row => {
    row.costEstimationProductList.forEach(product => {
      let def3Parsed = null;
      try {
        def3Parsed = product.def3 ? JSON.parse(product.def3) : null;
      } catch (e) {
        console.error('解析 def3 失败:', e);
      }
      resultByIndex.value.push({
        ...product,
        parentRowName: row.name,
        def3Parsed
      });
    });
  });
}
// 计算合并行数
const calcSpans = () => {
  remixDate()
  const arr = [];
  let currentDef2 = null;
  let count = 0;
  let startIndex = 0;

  resultByIndex.value.forEach((item, index) => {
    const def2Value = item.def3Parsed ? item.def3Parsed.loginName : null;

    if (index === 0) {
      // 第一行
      currentDef2 = def2Value;
      count = 1;
      arr.push(1);
      startIndex = 0;
    } else {
      if (def2Value === currentDef2) {
        // 相同值，继续合并
        count++;
        arr[startIndex] = count;
        arr.push(0);
      } else {
        // 新值，开始新的合并
        currentDef2 = def2Value;
        count = 1;
        arr.push(1);
        startIndex = index;
      }
    }
  });

  spanArr.value = arr;
};
getList()
defineExpose({
  getList,
  cleartable
})
</script>
