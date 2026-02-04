<template>
  <div class="app-container" v-loading="loading">
    <el-form ref="mainRef" :model="mainForm" :rules="mainRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="6" :lg="6" :xl="6">
          <el-form-item label="申请人">
            <el-input v-model="userStore.userInfo.nickName" disabled />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="6" :lg="6" :xl="6">
          <el-form-item label="申请部门">
            <el-input v-model="userStore.userInfo.dept.deptName" disabled />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="6" :lg="6" :xl="6">
          <el-form-item label="渠道" prop="channel">
            <el-select v-model="mainForm.channel" placeholder="请选择渠道" clearable @change="handleChannelChange">
              <el-option v-for="dict in price_contract_channel" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="6" :lg="6" :xl="6">
          <el-form-item label="终端销售区域" prop="terminalSalesArea">
            <el-select v-model="mainForm.terminalSalesArea" placeholder="请选择终端销售区域" clearable>
              <el-option v-for="dict in price_contract_terminal_sales_area" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
          <el-form-item label="业务背景" prop="businessBackground">
            <el-input v-model="mainForm.businessBackground" type="textarea" placeholder="请输入内容" />
          </el-form-item>
        </el-col>

      </el-row>
      <div style="display: flex;align-items: center;">
        <div>
          <el-form-item label="上传附件" prop="priceContractApplicationMainFiles">
            <div style="display: flex;flex-direction: column;">
              <el-upload :action="upload.url" accept=".doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf" :auto-upload="true"
                :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" ref="uploadRef"
                :on-error="handleFileError" :headers="upload.headers" :show-file-list="false" multiple>
                <el-tooltip class="box-item" effect="customized"
                  content="仅支持上传文件后缀为.doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf的文件 " placement="top">
                  <el-button type="primary" icon="Upload" round :loading="uploadLoading"></el-button>
                </el-tooltip>
              </el-upload>
            </div>
          </el-form-item>
        </div>
        <div style="flex: 1;border: 1px solid #e4e7ed;margin-left: 10px;min-height: 5vh;margin-bottom: 18px;">
          <div style="display: flex;flex-wrap: wrap;max-height: 10vh;overflow-y: auto;">
            <div v-for="(value, index) in mainForm.priceContractApplicationMainFiles" style="margin:10px  10px;">
              <div class="preview">
                <div class="preview-file">
                  <img :src="FileIcon" alt="" style="width: 20px;height: 20px;">
                  <span>{{ value.def1 }}</span>
                </div>
                <div class="preview-button">
                  <el-icon @click="handlePreview(value)" class="preview-button-item">
                    <View />
                  </el-icon>
                  <el-icon @click="handleDownload(value)" class="preview-button-item">
                    <Download />
                  </el-icon>
                  <el-icon @click="handleImgDelete(index)" class="preview-button-item">
                    <Delete />
                  </el-icon>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </el-form>
    <!--  style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949" -->
    <div style="float: left;margin-bottom: 10px;">
      <el-switch v-model="isExpandedShowall" inline-prompt size="large" active-text="全部展开" inactive-text="全部收起"
        @change="handleExpandedShowall" />
    </div>
    <div style="float: right;margin-bottom: 10px;">
      <el-button type="primary" plain icon="Plus" @click="handleAddMain">新增</el-button>
      <el-button type="primary" plain icon="Plus" @click="handleImport">导入</el-button>
      <el-button type="danger" plain icon="Delete" @click="handleBatchDelete">删除</el-button>
      <el-button type="primary" plain icon="Cpu" @click="handleSubmitForm('calculate')"
        :loading="submitLoading">测算</el-button>
      <el-button type="primary" :plain="saveIsplain" icon="CircleCheck" :loading="submitLoading"
        @click="handleSubmitForm('save')">保存</el-button>
      <el-button type="primary" plain icon="CircleCheck" @click="handleSubmitForm('submit')" :loading="submitLoading"
        v-if="mainForm.def1 == ''">提交</el-button>
    </div>

    <el-table :data="mechanismList" @selection-change="handleSelectionChange" row-key="uniqueId" ref="tableRef"
      :expand-row-keys="expandedKeys" height="60vh" v-if="mainForm.channel">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" width="50px" type="index" />
      <el-table-column type="expand" fixed="left">
        <template #default="props">
          <el-table :data="props.row.priceContractApplicationGrandsons" :border="true" row-key="uniqueId"
            ref="tableProRef" style="width: 97vw;position: sticky;left: 10px;">
            <el-table-column label="序号" width="50px" type="index" />
            <el-table-column v-for="value in filterColumns" :label="value.label" :prop="value.prop" :width="value.width"
              :fixed="value.fixed" show-overflow-tooltip :align="value.align || 'center'">
              <template #default="scope">
                {{ value.formatter(scope.row[value.prop]) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="100" fixed="right">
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
        show-overflow-tooltip align="center" :fixed="value.fixed">
        <template #default="scope">
          <div v-if="value.prop == 'customerName'"
            :class="{ 'text-red': !(scope.row.customerCode != '' && scope.row.customerCode != null && scope.row.customerCode != undefined) }">
            {{ value.formatter(scope.row[value.prop]) }}
          </div>
          <span v-else> {{ value.formatter(scope.row[value.prop]) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="Plus" @click="handleAddProduct(scope.$index)">添加</el-button>
          <el-button link type="primary" icon="Plus" @click="handleCopyProduct(scope.$index)">复用</el-button>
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
    <priceContractProduct v-model:title="title" v-model:open="productopen" v-model:editForm="editproductForm"
      @submitForm="submitProForm" ref="productRef" />
    <vueOffice v-model:officePreview="officePreview"></vueOffice>

    <!-- 导入对话框 -->
    <el-dialog :title="fileForm.title" v-model="fileForm.open" width="400px" append-to-body draggable destroy-on-close
      :close-on-click-modal="false" :before-close="handleCloseT">
      <el-upload ref="uploadFileRef" :limit="1" accept=".xlsx, .xls" :headers="fileForm.headers"
        :action="fileForm.url + '?updateSupport=' + (fileForm.updateSupport ? 1 : 0) + '&channel=' + mainForm.channel"
        :disabled="fileForm.isUploading" :on-progress="handleProgress" :on-success="handleSuccess"
        :on-error="handleError" :auto-upload="true" :show-file-list="true" drag>
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
              @click="importTemp">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm" :loading="fileFormLoading">确 定</el-button>
          <el-button @click="cancelUpload">关 闭</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup name="Mechanism">
import { getDetail, calculate, updateDetail, getCustomerList } from '@/api/mechanism'
import { listRatioMap, getRatioMap, delRatioMap, addRatioMap, updateRatioMap } from "@/api/system/ratioMap";
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricecontract/main";
import { listMapping } from "@/api/pricegrossprotect/pricegrossprotect.js";
import mechanismCSKA from "@/views/pricecontract/compents/mechanismCSKA.vue";
import mechanismDistribu from "@/views/pricecontract/compents/mechanismDistribu.vue";
import mechanismJD from "@/views/pricecontract/compents/mechanismJD.vue";
import priceContractProduct from "@/views/pricecontract/compents/product.vue";
import FileIcon from '@/assets/icons/file.png';
import vueOffice from "../../cost/componts/vueOffice.vue";
import useUserStore from '@/store/modules/user'
import { ref, watch } from "vue";
import { getToken } from "@/utils/auth"
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { price_contract_product_nature, price_contract_business_scenario, offline_result, price_contract_channel, price_contract_terminal_sales_area, offline_gift_type, offline_rebate_method } = proxy.useDict('price_contract_product_nature', 'price_contract_business_scenario', 'offline_result', 'price_contract_channel', 'price_contract_terminal_sales_area', 'offline_gift_type', 'offline_rebate_method');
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
const uploadLoading = ref(false)
const saveIsplain = ref(true)
const submitLoading = ref(false)
const loading = ref(false)
const isExpandedShowall = ref(false)
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null,
  imageOpen: false,
  currprevImg: []
})
const product_category = ref([
  {
    label: '礼盒',
    value: '1'
  },
  {
    label: '单品',
    value: '2'
  }
])
// 导入相关变量
const uploadFileRef = ref(null);
const uploadRef = ref(null);
const fileForm = ref({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/pricecontract/son/importData"
})
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/common/upload"
});
const mainForm = ref({
  channel: '',
  terminalSalesArea: '1',
  businessBackground: '',
  def1: '',
  priceContractApplicationMainFiles: []
})
const currentMianForm = ref({});
const channelMap = {
  "1": "线上分销",
  "2": "京东",
  "3": "CS/KA",
}
const mainRules = ref({
  channel: [{ required: true, message: '请选择渠道', trigger: 'change' }],
  terminalSalesArea: [{ required: true, message: '请选择终端销售区域', trigger: 'change' }],
  businessBackground: [{ required: true, message: '请输入业务背景', trigger: 'blur' }],
});
const allColumns = [
  {
    label: '业务场景', width: '170px', prop: 'businessScenario', visible: { 2: true, 3: false, 1: false },
    formatter: (v) => price_contract_business_scenario.value.find(item => item.value == v)?.label
  },
  {
    label: '客户名称', width: '170px', prop: 'customerName', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '货品类别', width: '100px', prop: 'def3', visible: { 2: true, 3: false, 1: false },
    formatter: (v) => product_category.value.find(item => item.value == v)?.label
  },
  {
    label: '终端销售渠道', width: '100px', prop: 'terminalSalesChannel', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请供货价', width: '80px', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请供货折扣率', width: '80px', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '配赠类型', prop: 'incentiveType', width: '100px', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => offline_gift_type.value.find(item => item.value == v)?.label
  },
  {
    label: '配赠比例', prop: 'incentiveRatio', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '返利方式', prop: 'rebateMethod', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => offline_rebate_method.value.find(item => item.value == v)?.label
  },
  {
    label: '返货比例', prop: 'rebateGoodsRatio', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '年框货返比例', prop: 'annualRebateRate', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '返现金额', prop: 'rebateCashAmount', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售政策', width: '150px', prop: 'appliedTerminalPolicy', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v
  },
  {
    label: '供货底价', prop: 'supplyFloorPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '供货底价折扣率', width: '80px', prop: 'supplyFloorDiscountRate', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '经销商毛保比例', width: '80px', prop: 'distributorGrossMarginGuarantee', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '渠道商毛保比例', width: '80px', prop: 'channelPartnerGrossMarginGuarantee', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '满足毛保要求的最低价格', width: '80px', prop: 'minPriceForGmg', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售价-日常', width: '80px', prop: 'appliedDailyRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-日常', width: '170px', prop: 'appliedDailyMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请终端销售价-大促', width: '80px', prop: 'appliedPromoRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-大促', width: '170px', prop: 'appliedPromoMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行开始时间', width: '100px', prop: 'effectiveStartTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行结束时间', width: '100px', prop: 'effectiveEndTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '备注', prop: 'remarks', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: 'A价评估结果', width: '100px', prop: 'priceAEvaluation', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '二手价合计', width: '100px', prop: 'secondHandPriceSum', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '最低价与二手价差额', width: '100px', prop: 'def2', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v || 0)?.toFixed(2)
  },

  {
    label: '二手价评估结果', width: '100px', prop: 'secondHandPriceEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  // {
  //   label: '毛利率', prop: 'grossMargin', visible: { 2: true, 3: true, 1: true },
  //   formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  // },
  {
    label: '毛利率评估结果', width: '100px', prop: 'grossMarginEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
];
// 根据当前渠道筛选可见列
const filteredColumns = computed(() => {
  return allColumns.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:PriceContractApplicationSon:${col.prop}`)
    if (mainForm.value.terminalSalesArea == 2) return col.visible[mainForm.value.channel] && !hasPermission
    return col.visible[mainForm.value.channel] && !hasPermission
  })
});
const tableColumns = [
  { label: '产品编码', width: '130px', prop: 'productCode', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品名称', width: '300px', align: 'left', prop: 'productName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品规格', width: '110px', prop: 'productSpec', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  {
    label: '产品性质', prop: 'productNature', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_product_nature.value.find(item => item.value == v)?.label
  },
  { label: '零售价', prop: 'retailPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '数量', prop: 'quantity', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货价', prop: 'originalSupplyPrice', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货折扣', prop: 'originalSupplyDiscount', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '申请单位供货价', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '申请单位供货折扣率', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '库存总量', prop: 'totalInventory', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v },
  { label: '目标销售量', prop: 'targetSalesVolume', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v, },
  { label: 'A价', prop: 'priceA', visible: { 2: true, 3: false, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '二手价', prop: 'secondHandPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
]
const filterColumns = computed(() => {
  return tableColumns.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:PriceContractApplicationGrandson:${col.prop}`)
    if (mainForm.value.terminalSalesArea == 2) return col.visible[mainForm.value.channel] && !hasPermission
    return col.visible[mainForm.value.channel] && !hasPermission
  })
});
watch(() => route, (newRoute, oldRoute) => {
  if (newRoute?.query.id) {
    console.log(newRoute, 'watch');
    getInfo(route.query.id, newRoute?.query.handleType)
  }
}, { immediate: true, deep: true });
// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.uniqueId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}
function reset () {
  mainForm.value = {
    channel: '',
    terminalSalesArea: '1',
    businessBackground: '',
    def1: '',
    priceContractApplicationMainFiles: []
  }
  proxy.resetForm("mainRef");
  mechanismList.value = []
}
reset()
/** 新增按钮操作 */
function handleAddMain () {
  proxy.$refs.mainRef.validate(async (valid) => {
    if (valid) {
      title.value = "添加" + channelMap[mainForm.value.channel];
      if (mainForm.value.channel == '1') {
        if (mechanismList.value.length >= 1) {
          if (mechanismList.value[mechanismList.value.length - 1].rebateMethod == '1' || mechanismList.value[mechanismList.value.length - 1].rebateMethod == '4') {
            const productNatureList = mechanismList.value[mechanismList.value.length - 1].priceContractApplicationGrandsons.filter(item => item.productNature == '3')
            console.log(productNatureList);
            if (productNatureList.length == 0) {
              proxy.$modal.msgError('当返利方式选了“返货/返货返现”，产品详情表必须添加产品性质为“货返品”的产品！');
              return;
            }
          }
        }
        distribuopen.value = true;
        cskaopen.value = false;
        jdopen.value = false;
        mechanismDistribuRef.value?.resetForm();
        mechanismCSKARef.value?.emitMainDate(mainForm.value);
      } else if (mainForm.value.channel == '2') {
        jdopen.value = true;
        distribuopen.value = false;
        cskaopen.value = false;
        mechanismJDRef.value?.resetForm();
        mechanismCSKARef.value?.emitMainDate(mainForm.value);
      } else if (mainForm.value.channel == '3') {
        cskaopen.value = true;
        jdopen.value = false;
        distribuopen.value = false;
        mechanismCSKARef.value?.resetForm();
        mechanismCSKARef.value?.emitMainDate(mainForm.value);
      }
    }
  });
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
function handleChannelChange (val) {
  mechanismList.value = []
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
function handleDelete (index) {
  mechanismList.value.splice(index, 1);
}
function handleAddProduct (index) {
  currentIndex.value = index;
  currentItemIndex.value = null
  currentMianForm.value = mechanismList.value[index];
  expandedKeys.value = [mechanismList.value[index].uniqueId]
  title.value = "添加商品";
  editproductForm.value = {}
  productopen.value = true;
  productRef.value?.emitProDate(currentMianForm.value);
  productRef.value?.emitMainDate(mainForm.value);
  productRef.value?.reset();
}

function handleProUpdate (index, itemIndex) {
  currentIndex.value = index;
  currentItemIndex.value = itemIndex;
  title.value = "修改商品";
  productopen.value = true;
  editproductForm.value = mechanismList.value[index].priceContractApplicationGrandsons[itemIndex];
  productRef.value?.emitProDate(mechanismList.value[index]);
  productRef.value?.emitMainDate(mainForm.value);
  productRef.value?.emitEditItem(editproductForm.value);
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
function handleProDelete (index, itemIndex) {
  mechanismList.value[index].priceContractApplicationGrandsons.splice(itemIndex, 1);
}
function handleSubmitForm (type) {
  proxy.$refs.mainRef.validate(async (valid) => {
    if (valid) {
      if (mechanismList.value.length == 0) {
        proxy.$modal.msgError('请添加机制！');
        return;
      }
      const priceContractApplicationGrandsonsList = mechanismList.value.every(item => item.priceContractApplicationGrandsons.length == 0)
      if (priceContractApplicationGrandsonsList) {
        proxy.$modal.msgError('请添加产品！');
        return;
      }
      const isrebateMethod = mechanismList.value.every(item => item.priceContractApplicationGrandsons.filter(child => child.productNature == 1).length > 0)
      if (!isrebateMethod) {
        proxy.$modal.msgError('产品的产品性质为主品的数量不得为0！');
        return;
      }
      if (mainForm.value.channel == '1') {
        const rebateMethod = mechanismList.value.filter(item => item.rebateMethod == 1 || item.rebateMethod == 4)
        const isTrue = rebateMethod.every(item => item.priceContractApplicationGrandsons.filter(child => child.productNature == '3').length > 0)
        console.log(isTrue);
        if (!isTrue) {
          proxy.$modal.msgError('当返利方式选了“返货/返货返现”，必须添加产品性质为“货返品”的产品！');
          return;
        }
      }
      console.log(mainForm.value.channel == '1' || mainForm.value.channel == '3', 'sssssssssssssssssss');

      if (mainForm.value.channel == '1' || mainForm.value.channel == '3') {
        const rebateMethod = mechanismList.value.filter(item => item.incentiveType == '2')
        console.log(rebateMethod, '配赠类型');
        if (rebateMethod.length > 0) {
          const isTrue = rebateMethod.every(item => item.priceContractApplicationGrandsons.filter(child => child.productNature == '2').length == 0)
          console.log(isTrue, 'sssssssssssssssssss');
          if (isTrue) {
            proxy.$modal.msgError('当配赠类型选了“指定品配赠”，必须添加产品性质为“赠品”的产品！');
            return;
          }
        }
      }
      if (type == 'calculate') {
        const restSecondHandPrice = mechanismList.value.every(item => item.priceContractApplicationGrandsons.filter(child => child.secondHandPrice == 0).length > 0)
        if (restSecondHandPrice) {
          proxy.$modal.msgError('产品二手价必须大于0，请联系李姝璇配置！');
          return;
        }
        const obj = {
          ...mainForm.value,
          priceContractApplicationSons: mechanismList.value.map(item => ({
            ...item
          }))
        }
        submitLoading.value = true
        await calculate(obj).then(res => {
          mainForm.value = res;
          mechanismList.value = res.priceContractApplicationSons.map(item => ({
            ...item
          }))
          saveIsplain.value = false
          proxy.$modal.msgSuccess('测算成功');
        }).finally(() => {
          submitLoading.value = false
        })
      } else {
        console.log(type, 'submittype');
        await submitSuccess(type)
      }
    }
  })
}
function getInfo (id, handleType) {
  loading.value = true
  listMain({ id }).then(res => {
    console.log(res.rows[0]);
    mainForm.value = res.rows[0];
    if (handleType == 'copy') {
      mainForm.value.def1 = ''
      mainForm.value.def2 = null
      mainForm.value.finalJudgmentResult = null
      mainForm.value.approveNo = null
      mainForm.value.approveDeptId = null
      mainForm.value.id = null
      mainForm.value.def4 = null
      mechanismList.value = res.rows[0].priceContractApplicationSons.map(item => {
        return {
          ...item,
          // 添加 annualRebateRate 字段，如果不存在则给默认值 0
          annualRebateRate: item.annualRebateRate || 0,
          uniqueId: item.id,
          id: null,
          contractApplicationMainId: null,
          createTime: null,
          params: {
            appliedSupplyPrice: item.appliedSupplyPrice
          },
          // 清空毛利率评估结果字段
          grossMarginEvaluation: null,
          priceContractApplicationGrandsons: item.priceContractApplicationGrandsons.map(child => ({
            ...child,
            uniqueId: child.id,
            id: null,
            mainId: null,
            sonId: null,
            // 清空毛利率评估结果字段
            grossMarginEvaluation: null,
          }))
        }
      })
      mechanismList.value.forEach(async child => {
        if (res.rows[0].channel == '1') {


          const channelPartner = await listRatioMap({ pageNum: 1, pageSize: 10, customerName: child.customerName })
          console.log('kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk', child.customerName, channelPartner);
          if (channelPartner.rows.length > 0) {
            console.log(channelPartner.rows);
            child.distributorGrossMarginGuarantee = (channelPartner.rows[0].dealerGrossPercent).toFixed(1)
            child.channelPartnerGrossMarginGuarantee = 0
          } else {
            child.distributorGrossMarginGuarantee = null
            child.channelPartnerGrossMarginGuarantee = 0
          }
        } else if (res.rows[0].channel == '3') {
          const channelPartner = await listMapping({ pageNum: 1, pageSize: 10, customerName: child.customerName })
          if (channelPartner.rows.length > 0) {
            child.distributorGrossMarginGuarantee = channelPartner.rows[0].dealerGrossPercent
            child.channelPartnerGrossMarginGuarantee = channelPartner.rows[0].channelGrossPercent
          } else {
            child.channelPartnerGrossMarginGuarantee = 0
            child.distributorGrossMarginGuarantee = 0
          }
        }
      })
    } else {
      mechanismList.value = res.rows[0].priceContractApplicationSons.map(item => {
        return {
          ...item,
          params: {
            appliedSupplyPrice: item.appliedSupplyPrice,
          },
          uniqueId: item.id
        }
      })
    }
    console.log(mechanismList.value, 'getInfo');
  }).finally(() => {
    loading.value = false
  })
}
function submitSuccess (type) {
  if (type == 'submit') {
    const restSecondHandPrice = mechanismList.value.every(item => item.priceContractApplicationGrandsons.filter(child => child.secondHandPrice == 0).length > 0)
    if (restSecondHandPrice) {
      proxy.$modal.msgError('产品二手价必须大于0，请联系李姝璇配置！');
      return;
    }
  }
  const obj = {
    ...mainForm.value,
    type: type == 'submit' ? '1' : '0',
    priceContractApplicationSons: mechanismList.value.map(item => ({
      ...item
    }))
  }
  submitLoading.value = true
  if (mainForm.value.id) {
    updateDetail(obj).then(async (res) => {
      console.log(res);
      if (type == 'submit') {
        const obj = { path: "/priceOffline/mechanismList" };
        proxy.$tab.closeOpenPage(obj);
      }
      await getInfo(res.msg)
      proxy.$modal.msgSuccess(type == 'submit' ? '提交成功' : '保存成功');
    }).finally(() => {
      submitLoading.value = false
    })
  } else {
    getDetail(obj).then(async (res) => {
      console.log(res);
      if (type == 'submit') {
        const obj = { path: "/priceOffline/mechanismList" };
        proxy.$tab.closeOpenPage(obj);
      }
      await getInfo(res.msg)
      proxy.$modal.msgSuccess(type == 'submit' ? '提交成功' : '保存成功');
    }).finally(() => {
      submitLoading.value = false
    })
  }
}
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  uploadLoading.value = true
  if (response.code == 200) {
    console.log(response);
    let obj = {}
    obj.fileSuffix = response.fileSuffix;
    obj.fileType = response.fileType;
    obj.filePath = response.url;
    obj.def1 = response.originalFilename;
    mainForm.value.priceContractApplicationMainFiles.push(obj);
    upload.isUploading = false;
    uploadLoading.value = false;
  } else {
    proxy.$modal.msgError('暂不支持此文件格式');
  }
};

function handleFileError (error, uploadFile, uploadFiles) {
  proxy.$modal.msgError(error.msg);
  upload.isUploading = false;
  uploadLoading.value = false;
}
async function handlePreview (row) {
  if (row.fileType.includes('sheet')) {
    officePreview.value.fileType = 'excel';
  } else if (row.fileType.includes('document')) {
    officePreview.value.fileType = 'word';
  } else if (row.fileType.includes('pdf')) {
    officePreview.value.fileType = 'pdf';
  } else if (row.fileType.includes('image')) {
    officePreview.value.imageOpen = true
    officePreview.value.currprevImg = [await proxy.createBlobUrl(row.filePath)]
    return
  } else {
    proxy.$modal.msgError('暂不支持此文件格式预览');
    return
  }
  officePreview.value.open = true;
  officePreview.value.docxFile = await proxy.createBlobUrl(row.filePath)
}
async function handleDownload (row) {
  downloadTemp(row.def1, row.filePath)
}
function handleImgDelete (index) {
  mainForm.value.priceContractApplicationMainFiles.splice(index, 1);
}
function handleCopyProduct (index) {
  const newItem = {
    ...mechanismList.value[index],
    uniqueId: Date.now() + Math.random().toString(36).substr(2, 9),
    // 清空毛利率评估结果字段
    grossMarginEvaluation: null,
    priceContractApplicationGrandsons: mechanismList.value[index].priceContractApplicationGrandsons.map(item => ({
      ...item,
      uniqueId: Date.now() + Math.random().toString(36).substr(2, 9),
      // 清空毛利率评估结果字段
      grossMarginEvaluation: null,
    }))
  }
  console.log(newItem);
  mechanismList.value.push(newItem);
}
function handleExpandedShowall () {
  if (isExpandedShowall.value) {
    expandedKeys.value = mechanismList.value.map(item => item.uniqueId)
  } else {
    expandedKeys.value = []
  }
}
function handleImport () {
  proxy.$refs.mainRef.validate((valid) => {
    if (valid) {
      fileForm.value.open = true
      console.log();

    }
  })
}
const fileFormLoading = ref(false)
function handleProgress (event, file, fileList) {
  fileForm.value.isUploading = true;
  fileFormLoading.value = true;
};
function handleSuccess (response, file, fileList) {
  fileFormLoading.value = false
  if (response.code == 200) {
    console.log(response.code, 'success', response);
    response.data.forEach(item => {
      const newItem = {
        ...item,
        uniqueId: Date.now() + Math.random().toString(36).substr(2, 9),
        // 清空毛利率评估结果字段
        grossMarginEvaluation: null,
        priceContractApplicationGrandsons: item.priceContractApplicationGrandsons.map(item => ({
          ...item,
          uniqueId: Date.now() + Math.random().toString(36).substr(2, 9),
          // 清空毛利率评估结果字段
          grossMarginEvaluation: null,
        }))
      }
      mechanismList.value.push(newItem);
    })
    mechanismList.value.forEach(async child => {
      if (mainForm.value.channel == '1') {
        child.channelPartnerGrossMarginGuarantee = 0
      } else if (mainForm.value.channel == '3') {
        const channelPartner = await listMapping({ pageNum: 1, pageSize: 10, customerName: child.customerName })
        if (channelPartner.rows.length > 0) {
          child.distributorGrossMarginGuarantee = channelPartner.rows[0].dealerGrossPercent
          child.channelPartnerGrossMarginGuarantee = channelPartner.rows[0].channelGrossPercent
        } else {
          child.channelPartnerGrossMarginGuarantee = 0
          child.distributorGrossMarginGuarantee = 0
        }
      }
    })
    console.log(mechanismList.value, 'importTemp');
  } else {
    proxy.$modal.msgError(response.msg);
  }

}
function handleError (error, uploadFile, uploadFiles) {
  proxy.$modal.msgError(error.msg);
  fileForm.value.isUploading = false;
  fileFormLoading.value = false;
}
function handleCloseT () {
  fileForm.value.open = false
  fileForm.value.isUploading = false;
  fileFormLoading.value = false;
  proxy.$refs["uploadFileRef"].clearFiles();
}
async function importTemp () {
  if (mainForm.value.channel == '1') {
    await downloadTemp('线上分销导入模版.xlsx', `/importFile/FENXIAO.xlsx`)
  } else if (mainForm.value.channel == '2') {
    await downloadTemp('京东导入模版.xlsx', `/importFile/JINGDONG.xlsx`)
  } else if (mainForm.value.channel == '3') {
    await downloadTemp('CSKA导入模版.xlsx', `/importFile/CSKA.xlsx`)
  }
}
async function downloadTemp (fileName, filePath) {
  let eleLink = document.createElement('a')
  eleLink.download = fileName
  eleLink.style.display = 'none'
  eleLink.href = await proxy.createBlobUrl(filePath)
  document.body.appendChild(eleLink)
  eleLink.click()
  document.body.removeChild(eleLink)
}
function submitFileForm () {
  fileForm.value.open = false
  fileForm.value.isUploading = false;
  fileFormLoading.value = false;
  proxy.$refs["uploadFileRef"].clearFiles();
}
function cancelUpload () {
  fileForm.value.open = false
  fileForm.value.isUploading = false;
  fileFormLoading.value = false;
  proxy.$refs["uploadFileRef"].clearFiles();
}
function handleBatchDelete () {
  proxy.$modal.confirm('确认删除选中项吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    console.log(ids.value, '删除选中项');
    try {
      ids.value.forEach(id => {
        console.log('开始执行 forEach 循环');
        console.log('mechanismList.value:', mechanismList.value, 'id:', id);

        // 检查 mechanismList 是否存在且是数组
        if (!mechanismList.value || !Array.isArray(mechanismList.value)) {
          console.error('mechanismList.value 不是数组或未定义');
          return;
        }

        console.log('准备执行 findIndex...');

        let findIndex = mechanismList.value.findIndex(item => {
          console.log('比较中:', item?.uniqueId, '==', id);
          return item?.uniqueId == id;
        });
        if (findIndex !== -1) {
          mechanismList.value.splice(findIndex, 1);
        }
        console.log('findIndex 结果:', findIndex, '删除项索引');
      });
    } catch (error) {
      console.error('执行出错:', error);
      console.error('错误堆栈:', error.stack);
    }
  }).catch(() => {
    // 取消删除
  });
}
</script>
<style scoped lang="scss">
.preview {
  position: relative;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: var(--el-color-primary-light-9);
  border-radius: 5px;
  cursor: pointer;

  &:hover {
    .preview-button {
      opacity: 1;
    }
  }
}

.preview-file {
  padding: 5px 10px;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: var(--el-color-primary);
}

.text-red {
  position: relative;
  display: block;
  width: 100%;
  line-height: 45px;

  &::after {
    content: "新";
    position: absolute;
    top: 0;
    right: -12px;
    width: 20px;
    height: 15px;
    border-radius: 10px;
    color: #fff;
    background: var(--el-color-danger);
    font-size: 10px;
    line-height: 15px;
    text-align: center;
  }
}

.preview-button {
  opacity: 0;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;

  &-item {
    height: 100%;
    flex: 1;
    text-align: center;
    color: #fff;
    background: #64646494;

    &:hover {
      background: #00000094;
    }
  }
}
</style>