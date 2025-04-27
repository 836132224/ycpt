<template>
  <div style="margin: 15px 0;margin-bottom: 30px;">
    <el-table :data="activities.tableData" style="width: 100%" height="45vh" row-key="id"
      :expand-row-keys="expandedKeys" @row-click="handleRowClick" v-if="innerwidth > 992">
      <el-table-column type="expand">
        <template #default="props">
          <div @click.native.stop>
            <el-table :data="props.row.materials" border @click.stop @mousedown.stop @touchstart.stop>
              <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" :width="item.width"
                show-overflow-tooltip>
                <template #default="scope" v-if="item.props === item.slots">
                  <div @click.stop @mousedown.stop @touchstart.stop class="event-blocker">
                    <div v-if="item.slots === 'materialNum'">
                      <el-input-number v-model="scope.row.materialNum" @click.stop.native @mousedown.stop.native
                        :min="1" />
                    </div>
                    <el-select v-model="scope.row.materialPropertiesKey" class="m-2" placeholder="请选择产品性质"
                      v-if="item.slots == 'materialPropertiesKey'" @click.stop.native @mousedown.stop.native
                      @change="handleChange(material_properties, scope.row.materialPropertiesKey, scope.$index, props.$index)">
                      <el-option v-for="item in material_properties" :key="item.value" :label="item.label"
                        :value="item.value" />
                    </el-select>
                    <div v-if="item.slots == 'retailTotalPrice'">
                      {{ (scope.row.materialPrice * scope.row.materialNum).toFixed(2) }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" fixed="right">
                <template #default="scope">
                  <div @click.stop.native="handleDelS(props.$index, scope.$index)">
                    <el-link :underline="false" type="primary">删除</el-link>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="activityName" label="机制名称" show-overflow-tooltip />
      <el-table-column prop="def3" label="产品形态" show-overflow-tooltip>
        <template #default="scope">
          <el-select v-model="scope.row.def3" placeholder="请选择产品形态" clearable style="width: 230px;">
            <el-option v-for="item in sales_type" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="props">
          <el-link :underline="false" type="primary" @click="handleDelM(props.$index)">删除机制</el-link>
          <el-link :underline="false" type="primary" @click="handleAdd(props.$index)">添加商品</el-link>
        </template>
      </el-table-column>
    </el-table>
    <div class="activity-container" v-if="innerwidth <= 992">
      <div v-for="(item, index) in activities.tableData" class="activity-item">
        <div class="activity-title">机制名称：{{ item.activityName }}</div>
        <div class="activity-title" style="display:flex;align-items: center;">产品形态：
          <el-select v-model="item.def3" placeholder="请选择产品形态" clearable style="width: 230px;">
            <el-option v-for="item in sales_type" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </div>
        <div class="action-buttons">
          <div class="action-btn" @click="handleDelM(index)"> 删除</div>
          <div class="action-btn" @click="handleAdd(index)"> 添加商品 </div>
          <div class="action-btn" @click="item.isClick = !item.isClick"> {{ item.isClick ? '查看' : '收起' }} </div>
        </div>
        <div style="margin-top: 10px;">
          <el-table :data="item.materials" border @click.stop @mousedown.stop @touchstart.stop v-if="!item.isClick">
            <el-table-column :prop="items.props" :label="items.label" v-for="items in tableProps" :width="items.width"
              show-overflow-tooltip>
              <template #default="scope" v-if="items.props === items.slots">
                <div @click.stop @mousedown.stop @touchstart.stop class="event-blocker">
                  <div v-if="items.slots === 'materialNum'">
                    <el-input-number v-model="scope.row.materialNum" @click.stop.native @mousedown.stop.native
                      :min="1" />
                  </div>
                  <el-select v-model="scope.row.materialPropertiesKey" class="m-2" placeholder="请选择产品性质"
                    v-if="items.slots == 'materialPropertiesKey'" @click.stop.native @mousedown.stop.native
                    @change="handleChange(material_properties, scope.row.materialPropertiesKey, scope.$index, index)">
                    <el-option v-for="dict in material_properties" :key="dict.value" :label="dict.label"
                      :value="dict.value" />
                  </el-select>
                  <div v-if="items.slots == 'retailTotalPrice'">
                    {{ (scope.row.materialPrice * scope.row.materialNum).toFixed(2) }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right">
              <template #default="scope">
                <div @click.stop.native="handleDelS(index, scope.$index)">
                  <el-link :underline="false" type="primary">删除</el-link>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
    <!-- <div>
      <div v-for="item in activities.tableData">
        <div>机制名称：{{ item.activityName }}</div>
        <el-link :underline="false" type="primary" @click="handleDelM(props.$index)">删除机制</el-link>
        <el-link :underline="false" type="primary" @click="handleAdd(props.$index)">添加商品</el-link>
      </div>
    </div> -->
    <el-dialog v-model="dialogVisible" title="添加商品" width="80%" draggable destroy-on-close>
      <el-form :model="queryParams" ref="queryRef" label-width="96px">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="商品名称" style="width: 100%;">
              <el-input v-model="queryParams.inventoryName" placeholder="请输入商品名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="商品简称">
              <el-input v-model="queryParams.inventoryShortName" placeholder="请输入商品简称" clearable />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="商品编号">
              <el-select v-model="queryParams.inventoryCode" filterable remote reserve-keyword placeholder="请选择存货编码"
                :remote-method="getNameList" :loading="loading" clearable>
                <el-option v-for="item in fromWdtList" :key="item.inventoryCode" :label="item.inventoryCode"
                  :value="item.inventoryCode" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="品牌">
              <el-select v-model="queryParams.brandKey" placeholder="请选择品牌" clearable>
                <el-option v-for="item in brand_choice" :key="item.value" :label="item.label" :value="item.value"
                  @change="getList" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="商品分类">
              <el-select v-model="queryParams.product" placeholder="请选择商品分类" clearable>
                <el-option v-for="item in productList" :key="item.value" :label="item.label" :value="item.label" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
      <el-table :data="tableShop" ref="tableShopRef" style="width: 100%" @select="handleSelectionChange" row-key="id">
        <el-table-column type="selection" width="55" align="center" fixed="left" />
        <el-table-column :prop="item.props" :label="item.label" v-for="item in shopProps" show-overflow-tooltip>
          <template #default="scope" v-if="item.props == item.slots">{{ scope.row.name }} </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
      <template #footer>
        <div style="padding-right: 20px;">
          <el-badge :value="multipleSelection.length" class="item">
            <el-button type="primary" icon="Check" @click="handleSave">
              保存
            </el-button>
          </el-badge>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { listArchive, findTypeByBrand, getArchiveNameList, findGoodsByType } from "@/api/calculation/materialarchive/materialarchive.js";
import useUserStore from "@/store/modules/user";
const { userInfo } = useUserStore();
const route = useRoute();
const activities = defineModel('activities', { default: {}, type: Object })
const dialogVisible = ref(false)
const { proxy } = getCurrentInstance();
const { brand_choice, material_properties, sales_type } = proxy.useDict("brand_choice", "material_properties", "sales_type");
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  brandKey: activities.value.formData.brandDictionaryKey,
  inventorySubject: null,
  inventoryCode: null,
  inventoryName: null,
  inventoryShortName: null,
  inventorySpec: null,
  brand: null,
  product: null,
  unitPrice: null,
  inventoryCost: null,
  taxRate: null,
});
const productList = ref([])
const total = ref(0)
const queryRef = ref(null)
const tableProps = [
  { props: 'materialCode', label: '货品编号' },
  { props: 'materialName', label: '货品名称' },
  { props: 'materialBrand', label: '品牌', },
  { props: 'materialSpecification', label: '规格' },
  { props: 'materialPrice', label: '零售价' },
  { props: 'materialNum', label: '数量', slots: 'materialNum', width: '200' },
  { props: 'materialPropertiesKey', label: '产品性质', slots: 'materialPropertiesKey', width: '200' },
  { props: 'retailTotalPrice', label: '零售总价', slots: 'retailTotalPrice', },
]
const expandedKeys = ref([]);
const tableShop = ref([])
const tableShopRef = ref()
const loading = ref(false)
const num = ref(1)
const value = ref('')
const activeName = ref(null)
const multipleSelection = ref([])
const tableIndex = ref(null)
const fromWdtList = ref([])
const shopProps = [
  { props: 'inventoryName', label: '货品名称' },
  { props: 'inventoryShortName', label: '货品简称' },
  { props: 'inventoryCode', label: '货品编号' },
  { props: 'inventorySpec', label: '规格' },
  { props: 'brand', label: '品牌', },
  { props: 'product', label: '分类', },
  { props: 'unitPrice', label: '零售价', },
]
const innerwidth = ref(window.innerWidth)
watch(() => activities.value.formData, (newVal) => {
  queryParams.value.brandKey = newVal.brandDictionaryKey;
  activeName.value = route.meta.title === '达播' ? newVal?.expertName : userInfo.nickName
  if (newVal?.expertName) {
    activities.value.tableData.forEach(res => {
      if (res.activityName) {
        res.activityName = activeName.value + '-' + res.activityName.split('-').slice(1, res.activityName.split('-').length).join('-')
      }
      else {
        res.activityName = activeName.value + '-'
      }
    })
  }
}, { deep: true, immediate: true });
function resetQuery () {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    brandKey: activities.value.formData.brandDictionaryKey,
    inventoryName: null,
    inventoryShortName: null,
    inventoryCode: null,
    inventorySpec: null,
    product: null,
  }
  getList()
}
function getfindTypeByBrand () {
  findGoodsByType({ brandList: activities.value.formData.brandDictionaryName || undefined }).then(res => {
    const { data } = res;
    productList.value = data.map(item => {
      return { label: item.product, value: item.id }
    })
  })
}

function handleAdd (index) {
  multipleSelection.value = []
  dialogVisible.value = true
  tableIndex.value = index
}
watchEffect(async () => {
  getList()
  getfindTypeByBrand()
});

function getList () {
  loading.value = true;
  listArchive(queryParams.value).then(response => {
    tableShop.value = response.rows;
    total.value = response.total;
    selectList()
    loading.value = false;
  });
}

function handleSelectionChange (selection, row) {
  const isSelected = multipleSelection.value.findIndex(res => res.id === row.id)
  if (isSelected !== -1) {
    multipleSelection.value.splice(isSelected, 1)
  } else {
    multipleSelection.value.push(row)
  }
  const newData = Array.from(new Set(multipleSelection.value))
  multipleSelection.value = newData
}

function selectList () {
  tableShopRef.value?.clearSelection()
  const selectedIds = new Set(multipleSelection.value.map(item => item.id));
  const filterList = tableShop.value.filter(item => selectedIds.has(item.id));
  nextTick(() => {
    filterList.forEach(item => {
      tableShopRef.value?.toggleRowSelection(item, true)
    })
  })
}

function handleSave () {
  if (activities.value.tableData[tableIndex.value].materials.length == 0) {
    const multipleItem = multipleSelection.value.reduce((max, current) =>
      (max === null || current.unitPrice > max.unitPrice) ? current : max,
      null);
    activities.value.tableData[tableIndex.value].activityName = activeName.value + '-' + multipleItem.inventoryName + '-' + Number(tableIndex.value + 1)
  }
  const materials = multipleSelection.value.map(item => {
    return {
      materialCode: item.inventoryCode,
      materialName: item.inventoryName,
      materialBrand: item.brand,
      materialSpecification: item.inventorySpec,
      materialPrice: item.unitPrice || 0,
      materialNum: 1,
      materialPropertiesKey: undefined,
      materialPropertiesName: undefined,
      retailTotalPrice: 0,
    }
  })
  activities.value.tableData[tableIndex.value].materials = activities.value.tableData[tableIndex.value].materials.concat(materials)
  dialogVisible.value = false
  resetQuery()
}
function handleDelS (index, ind) {
  activities.value.tableData[index].materials.splice(ind, 1)
  if (activities.value.tableData[index].materials.length === 0) {
    activities.value.tableData[index].activityName = undefined
  } else {
    const arr = activities.value.tableData[index].materials.filter(res => res.materialPropertiesName == '主品')
    console.log(arr);
    let multipleItem = null
    if (arr.length > 0) {
      multipleItem = arr.reduce((max, current) =>
        (max === null || current.materialPrice > max.materialPrice) ? current : max,
        null);
    } else {
      multipleItem = activities.value.tableData[index].materials[0]
    }
    activities.value.tableData[index].activityName = activeName.value + '-' + multipleItem.materialName + '-' + Number(index + 1)
  }
}
function handleDelM (index) {
  activities.value.tableData.splice(index, 1)
  expandedKeys.value = expandedKeys.value
    .filter(key => key !== index)
    .map(key => key > index ? key - 1 : key) // 调整后续行的索引
  activities.value.tableData.forEach((res, ind) => {
    if (res.activityName) {
      res.activityName = activeName.value + '-' + res.activityName.split('-').slice(1, -1) + '-' + Number(ind + 1)
    }
  })
}
function handleTableClick (e) {
  e.stopPropagation()
}
function handleChange (list, val, index, ind) {
  const def3 = activities.value.tableData[ind].def3
  if (def3 == 1) {
    const count = activities.value.tableData[ind].materials.reduce((acc, material) => {
      return material.materialPropertiesKey == '0' ? acc += 1 : acc;
    }, 0);
    if (count > 1) {
      activities.value.tableData[ind].materials[index].materialPropertiesKey = null
      activities.value.tableData[ind].materials[index].materialPropertiesName = null
      return proxy.$modal.msgError('主品只能选择一个');
    }
  } else if (def3 == 3) {
    const count = activities.value.tableData[ind].materials.some(material => material.materialPropertiesKey == '1');
    if (count) {
      activities.value.tableData[ind].materials[index].materialPropertiesKey = '0'
      activities.value.tableData[ind].materials[index].materialPropertiesName = '主品'
      return proxy.$modal.msgError('秒杀品只能选择主品');
    }
  }
  activities.value.tableData[ind].materials[index].materialPropertiesName = list.find(item => item.value == val).label;
  const arr = activities.value.tableData[ind].materials.filter(res => res.materialPropertiesName == '主品')
  console.log(arr);
  let multipleItem = null
  if (arr.length > 0) {
    multipleItem = arr.reduce((max, current) =>
      (max === null || current.materialPrice > max.materialPrice) ? current : max,
      null);
  } else {
    multipleItem = activities.value.tableData[ind].materials[0]
  }
  activities.value.tableData[ind].activityName = activeName.value + '-' + multipleItem.materialName + '-' + Number(ind + 1)
}

function handleRowClick (row, column, event) {

  const index = expandedKeys.value.indexOf(row.id)
  if (index === -1) {
    // 展开行
    expandedKeys.value = [row.id]
  } else {
    // 折叠行
    expandedKeys.value = []
  }
}
async function getNameList (query) {
  if (query) {
    setTimeout(async () => {
      const { data } = await getArchiveNameList({ inventoryCode: query })
      fromWdtList.value = data
    }, 200)
  } else {
    fromWdtList.value = []
  }
}
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.el-link {
  margin-right: 8px;
}

/* 增强事件阻断 */
.event-blocker {
  pointer-events: none;
  /* 禁用容器内所有鼠标事件 */
}

.event-blocker>* {
  pointer-events: auto;
  /* 恢复子组件事件 */
}

::v-deep tr .el-table-column--selection.is-leaf.el-table__cell>.cell .el-checkbox {
  display: none;
}

/* 基础移动端优化 */
.activity-container {
  padding: 12px;
}

.activity-item {
  padding: 16px;
  margin-bottom: 12px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.activity-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.activity-title {
  flex: 1;
  min-width: 60%;
  font-size: 15px;
  color: #333;
  line-height: 1.4;
  margin-bottom: 10px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

/* 移动端优化按钮样式 */
.action-btn {
  padding: 8px 15px;
  line-height: 1;
  font-size: 14px !important;
  border-radius: 6px !important;
  background: var(--el-color-primary-light-9);
  border: 1px solid var(--el-color-primary-light-5);
  color: var(--el-color-primary);
  cursor: pointer;

  &:nth-child(1) {
    background: var(--el-color-danger-light-9);
    border: 1px solid var(--el-color-danger-light-5);
    color: var(--el-color-danger);
  }
}

/* 移动端小屏幕适配 */
@media (max-width: 375px) {
  .activity-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .action-buttons {
    width: 100%;
    justify-content: space-between;
  }

  .action-btn {
    flex: 1;
    text-align: center;
  }
}
</style>
