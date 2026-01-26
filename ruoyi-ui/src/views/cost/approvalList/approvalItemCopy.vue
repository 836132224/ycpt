<template>

  <div style="padding-bottom: 20px">
    <ApprovalDetails v-model:approvalInfo="mainItemInfo" v-model:pageType="route.query.pageType"
      ref="approvalDetailsRef" @transmit="handleTransmit">
      <template #approvalDetails>
        <div style="max-height: 80vh;overflow-y: auto;overflow-x: hidden;" v-if="!loading">
          <el-row :gutter="20">
            <template v-for="(col, index) in formColumns" :key="index">
              <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6">
                <el-form-item :label="col.label" :prop="col.prop" class="detail-form-item">
                  <div class="form-content">
                    {{ col.formatter(mainItemInfo[col.prop]) }}
                  </div>
                </el-form-item>
              </el-col>
            </template>
          </el-row>
          <div>
            <div v-for="(mainItem, index) in mainItemInfo.costEstimationApprovalDetailsList" :key="mainItem.id"
              class="box">
              <el-form :model="mainItem" ref="mainItemFormRef" label-width="110px">
                <el-row :gutter="20">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="(col, index) in listColumns" :key="index">
                    <el-form-item :label="col.label" :prop="col.prop">
                      <div class="form-content" v-if="col.prop != 'costEstimationProductFileList'">
                        {{ col.formatter(mainItem[col.prop]) }}
                      </div>
                      <div class="form-content" v-else>
                        <el-button link type="primary" @click="handleClick(mainItem)"
                          v-if="mainItem.costEstimationProductFileList?.length > 0">
                          查看
                        </el-button>
                        <span v-else>-</span>
                      </div>
                    </el-form-item>
                  </el-col>
                </el-row>
                <div v-if="mainItem.scene != 2" v-hasPermi="['cost:yumi:mainItemInfo']">
                  <el-row :gutter="20">
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="预估成本" prop="def5">
                        <div class="form-content">
                          <el-input type="number" v-model.trim="mainItem.def5" :min="1" style="width: 60%;"
                            :disabled="mainItemInfo.flag != 0">
                            <template #append>元</template>
                          </el-input>
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="原料成本占比" prop="def4">
                        <div class="form-content">
                          <el-input v-model.trim="mainItem.def4" style="width: 60%;" :disabled="mainItemInfo.flag != 0">
                            <template #append>%</template>
                          </el-input>
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="原料成本上限">
                        <div class="form-content">
                          {{ (mainItem.def5 * mainItem.def4 / 100).toFixed(2) }} 元
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="包材成本占比" prop="def2">
                        <div class="form-content">
                          <el-input v-model.trim="mainItem.def2" style="width: 60%;" :disabled="mainItemInfo.flag != 0">
                            <template #append>%</template>
                          </el-input>
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="包材成本上限">
                        <div class="form-content">
                          {{ (mainItem.def5 * mainItem.def2 / 100).toFixed(2) }} 元
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="工费成本占比" prop="def3">
                        <div class="form-content">
                          <el-input v-model.trim="mainItem.def3" style="width: 60%;" :disabled="mainItemInfo.flag != 0">
                            <template #append>%</template>
                          </el-input>
                        </div>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="工费成本上限">
                        {{ (mainItem.def5 * mainItem.def3 / 100).toFixed(2) }} 元
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                      <el-form-item label="历史成本参考">
                        <el-button type="primary" icon="Pointer" @click="handleTable(mainItem, index)"
                          :disabled="mainItemInfo.flag != 0">点击选择</el-button>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>
                <el-row :gutter="20" v-hasPermi="['cost:managerment:mainItemInfo']" v-if="mainItem.scene == 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="预估成本(开发阶段)" prop="estimatedCostDev">
                      <el-input v-model.trim="mainItem.estimatedCostDev" style="width: 60%;"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="备注" prop="estimatedCostDevRemark">
                      <el-input v-model.trim="mainItem.estimatedCostDevRemark" style="width: 60%" type="textarea"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-table :data="tableData" style="width: 100%;margin-top: 10px;" v-if="mainItem.scene != 2">
                  <el-table-column prop="date" label="节点名称" />
                  <el-table-column prop="name" label="审批人姓名" />
                  <el-table-column prop="address" label="操作">
                    <template #default="scope">
                      <div v-if="scope.row.date == '确认配方'">
                        是否确认：
                        <span v-if="scope.row.recipeStatus == 0">是</span>
                        <span v-else-if="scope.row.recipeStatus == 1">否</span>
                        <el-button type="primary" link @click="handleConfirmFormula(mainItem, index)"
                          v-else>未确认</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.date == '工时上报'">
                        是否上报：
                        <span v-if="scope.row.productionHoursStatus == 0">是</span>
                        <span v-else-if="scope.row.productionHoursStatus == 1">否</span>
                        <el-button type="primary" link v-else>未上报</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.date == '内包材报价'">
                        <el-button type="primary" link @click="handleAddInPackageQuote(mainItem, index)"
                          style="margin-top: 10px;">新增内包材报价</el-button>
                        <el-button type="primary" link @click="handleViewInPackageQuote(mainItem, index)"
                          style="margin-top: 10px;">查看内包材报价</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.date == '外包材报价'">
                        <el-button type="primary" link @click="handleAddOutPackageQuote(mainItem, index)"
                          style="margin-top: 10px;">新增外包材报价</el-button>
                        <el-button type="primary" link @click="handleViewOutPackageQuote(mainItem, index)"
                          style="margin-top: 10px;">查看外包材报价</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.date == '结果测算'">
                        <el-button type="primary" link @click="handleAddResultPrice(mainItem, index)">新增测算</el-button>
                        <el-button type="primary" link @click="handleEditResultPrice(mainItem, index)">修改测算</el-button>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                <!-- <el-row v-hasPermi="['cost:formula:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin: 10px 0;">
                    <el-form-item label="配方是否确认" prop="recipeStatus" label-width="135px">
                      <el-radio-group v-model="mainItem.recipeStatus" class="ml-4" :disabled="mainItemInfo.flag != 0">
                        <el-radio value="0" size="large">是</el-radio>
                        <el-radio value="1" size="large">否</el-radio>
                      </el-radio-group>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin: 10px 0;">
                    <el-form-item label="配方未确认原因" v-if="mainItem.recipeStatus == 1" prop="recipeResion"
                      label-width="135px">
                      <el-input v-model="mainItem.recipeResion" :rows="2" type="textarea" placeholder="请输入原因"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row v-hasPermi="['cost:productionhours:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin: 10px 0;">
                    <el-form-item label="生产工时是否上报" prop="productionHoursStatus" label-width="135px">
                      <el-radio-group v-model="mainItem.productionHoursStatus" class="ml-4"
                        :disabled="mainItemInfo.flag != 0">
                        <el-radio value="0" size="large">是</el-radio>
                        <el-radio value="1" size="large">否</el-radio>
                      </el-radio-group>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row v-hasPermi="['cost:inpackquotation:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-button type="primary" @click="handleAddInPackageQuote(mainItem)"
                    style="margin-top: 10px;">新增内包材报价</el-button>
                  <el-button type="primary" @click="handleViewInPackageQuote(mainItem)"
                    style="margin-top: 10px;">查看内包材报价</el-button>
                </el-row>
                <el-row v-hasPermi="['cost:outpackquotation:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-button type="primary" @click="handleAddOutPackageQuote(mainItem)"
                    style="margin-top: 10px;">新增外包材报价</el-button>
                  <el-button type="primary" @click="handleViewOutPackageQuote(mainItem)"
                    style="margin-top: 10px;">查看外包材报价</el-button>
                </el-row>
                <el-row :gutter="10" v-hasPermi="['cost:costresult:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="零售价" prop="msrp" label-width="155px">
                      <el-input v-model="mainItem.msrp" placeholder="请输入零售价" :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="建议零售价区间" prop="msrpRange" label-width="155px">
                      <el-input v-model="mainItem.msrpRange" placeholder="请输入零售价区间" disabled />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="原料成本" prop="rawMaterialCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.rawMaterialCost" placeholder="请输入原料成本"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="内包材成本" prop="inPackMaterialCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.inPackMaterialCost" placeholder="请输入内包材成本"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="外包材成本" prop="outPackMaterialCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.outPackMaterialCost" placeholder="请输入外包材成本"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="包材成本" prop="packMaterialCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.packMaterialCost" placeholder="请输入包材成本" disabled />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="直接人工" prop="directLabor" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.directLabor" placeholder="请输入直接人工"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="制造费用" prop="manufacturingCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.manufacturingCost" placeholder="请输入制造费用"
                        :disabled="mainItemInfo.flag != 0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="成本合计" prop="totalCost" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.totalCost" placeholder="请输入成本合计" disabled />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="原料占比" prop="rawMaterialPer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.rawMaterialPer" placeholder="请输入原料占比" disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="包材成本占比" prop="packMaterialPer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.packMaterialPer" placeholder="请输入包材成本占比" disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="直接人工占比" prop="directLaborPer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.directLaborPer" placeholder="请输入直接人工占比" disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="制造费用占比" prop="manufacturingPer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.manufacturingPer" placeholder="请输入制造费用占比" disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="原料占零售价比例" prop="rawMaterialPricePer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.rawMaterialPricePer" placeholder="请输入原料占零售价比例"
                        disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="包材占零售价比例" prop="packMaterialPricePer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.packMaterialPricePer" placeholder="请输入包材占零售价比例"
                        disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="直接材料占零售价比例" prop="directLaborPricePer" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.directLaborPricePer" placeholder="请输入直接材料占零售价比例"
                        disabled>
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12" style="margin-top: 10px;">
                    <el-form-item label="备注" prop="remark" label-width="155px">
                      <el-input v-model="mainItem.calculationResult.remark" type="textarea" placeholder="请输入内容" />
                    </el-form-item>
                  </el-col>
                </el-row> -->
              </el-form>
            </div>
          </div>
        </div>
      </template>
    </ApprovalDetails>
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <el-dialog v-model="tableVisible" title="历史成本参考" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="80%">
      <el-table v-loading="loading" :data="grossmarginruleList" max-height="60vh" highlight-current-row
        @current-change="handleCurrentChange">
        <el-table-column v-for="(item, index) in tableProps" :key="index" :prop="item.props" :label="item.label"
          :width="item.width || 'auto'" show-overflow-tooltip align="center">
          <template #default="scope">
            {{ item.formatter(scope.row[item.props]) }}
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: right">
        <el-button type="primary" @click="handleConfirm">确认</el-button>
      </div>
    </el-dialog>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="apiName" v-model:queryMaxApi="maxdef1"
      @addQuote="handleAddPackPrice" ref="packPriceListRef">
    </packPriceListVue>
    <addPrice v-model:resultpriceInfo="resultpriceInfo" @submit="submitForm" ref="addPriceListRef" />
  </div>
</template>
<script setup name="ApportionItem">
import { onUnmounted } from 'vue';
import useAppStore from '@/store/modules/app'
import useUserStore from '@/store/modules/user'
import ApprovalDetails from "@/components/ApprovalDetails/index.vue";
import packPriceListVue from "../componts/packPriceList.vue";
import { checkRole } from "@/utils/permission.js";
import { getApprovalDetail, getHistoricalCostNoPage, yumiApproval, zyxApproval, putApprovalDetails, getFlowableDetail, addBatchResultPrice, editBatchResultPrice } from "@/api/cost/historical.js";
import { getMaxdef1, POSTBatchInpackprice, listNoPageInpackprice } from "@/api/cost/inpackprice";
import { getOutMaxdef1, POSTBatchOutpackprice, listNoPageOutpackprice } from "@/api/cost/outpackprice";
import imgLists from "../componts/imgLists.vue";
import addPrice from "../componts/addPriceResult.vue";
import { parseTime } from "@/utils/ruoyi.js";
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict("scene", "subject");

const appStore = useAppStore()
const userStore = useUserStore();
const route = useRoute();
const approvalDetailsRef = ref(null);
const mainItemFormRef = ref(null)
const loading = ref(true);
const loadingTable = ref(true);
const loadingSubmit = ref(false);
const prevListVisible = ref(false);
const prevList = ref([]);
const maxdef1 = ref(null)
const apiName = ref(null)
const prevType = ref("view");
const tableVisible = ref(false);
const messageVisible = ref(false);
const rejectVisible = ref(false);
const isClick = ref(true);
const grossmarginruleList = ref([]);
const isTrue = ref(true);
const hasSure = ref(null)
const packPriceListRef = ref(null)
const mainItemInfo = ref({
  createTime: "",
  approvalNo: "",
  hasSecond: "",
  approvalStatus: "",
  costEstimationApprovalDetailsList: [],
});
const packPriceList = ref({
  open: false,
  id: null,
  title: null,
  info: {},
})
const approvalStatusList = ref([
  { label: "审批中", value: "0", color: "#409EFF" },
  { label: "已通过", value: "1", color: "#67c23a" },
  { label: "已驳回", value: "2", color: "#f56c6c" },
  { label: "已撤销", value: "3", color: "#909399" },
]);
const formColumns = ref([
  { label: "测算提交时间", prop: "createTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "审批编号", prop: "approvalNo", formatter: (v) => v },
  { label: "是否首次测算", prop: "hasSecond", formatter: (v) => (v == 1 ? "否" : "是"), },
  { label: "审批状态", prop: "approvalStatus", formatter: (v) => approvalStatusList.value.find((item) => item.value == v)?.label, fontCol: (v) => approvalStatusList.value.find((item) => item.value == v)?.color, },
]);
const formModel = ref({
  remark: "",
})
const tableData = [
  { date: '确认配方', name: '李伟萌', recipeStatus: null, recipeResion: null, },
  { date: '确认配方', name: '张静', recipeStatus: null, recipeResion: null, },
  { date: '工时上报', name: '何薇', productionHoursStatus: null, },
  { date: '内包材报价', name: '惠广义', },
  { date: '外包材报价', name: '曹林超', },
  { date: '结果测算', name: '刘欢', },
]
const resultpriceInfo = ref({
  open: false,
  id: null,
  title: null,
  msrp: null,
  msrpRange: null,
  approvalNo: null,
});
const rules = ref({
  recipeStatus: [{ required: true, message: "请选择是否确认配方", trigger: ["blur"] }],
  recipeResion: [{ required: true, message: "请输入配方未确认原因", trigger: ["blur"] }],
  productionHoursStatus: [{ required: true, message: "请选择是否上报生产工时", trigger: ["blur"] }],
  msrp: [{ required: true, message: "请输入建议零售价", trigger: ["blur"] }],
  rawMaterialCost: [{ required: true, message: "请输入原料成本", trigger: ["blur"] }],
  inPackMaterialCost: [{ required: true, message: "请输入内包材成本", trigger: ["blur"] }],
  outPackMaterialCost: [{ required: true, message: "请输入外包材成本", trigger: ["blur"] }],
  directLabor: [{ required: true, message: "请输入直接人工成本", trigger: ["blur"] }],
  manufacturingCost: [{ required: true, message: "请输入制造费用", trigger: ["blur"] }],
})
const priceRoles = ['pm', 'pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 零售价
const listColumns = ref([
  { label: "产品名称", prop: "productName", formatter: (v) => v, },
  { label: "产品编码", prop: "productCode", formatter: (v) => v },
  { label: "产品简称", prop: "productShotName", formatter: (v) => v },
  { label: "测算提交时间", prop: "createTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "生产企业", prop: "subject", formatter: (v) => subject.value.find((item) => item.value == v)?.label, },
  { label: "规格", prop: "specs", formatter: (v) => v },
  { label: "计量单位", prop: "baseUnit", formatter: (v) => v },
  { label: "建议零售价", prop: "msrp", formatter: (v) => proxy.$formatNumber(v), visible: priceRoles.some(role => userStore.roles.includes(role)) },
  { label: "建议零售价区间", prop: "msrpRange", formatter: (v) => v, visible: priceRoles.some(role => userStore.roles.includes(role)) },
  { label: "产品级别", prop: "productGrade", formatter: (v) => v },
  { label: "主控渠道", prop: "mainControlChannel", formatter: (v) => v },
  { label: "预计上市时间", prop: "expectedTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "包装结构图", prop: "costEstimationProductFileList", width: 100, formatter: (v) => (v.length > 0 ? "查看" : "-"), },
  { label: "测算场景", prop: "scene", formatter: (v) => scene.value.find((item) => item.value == v)?.label, },
]);
const tableProps = ref([
  { props: "productCategory", label: "产品品类", formatter: (v) => v },
  { props: "materialCostRatio", label: "原料成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "packagingCostRatio", label: "包材成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "laborCostRatio", label: "工费成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "totalRatio", label: "合计(%)", formatter: (v) => v * 100 || 0 },
]);
// 监听列表变化，初始化计算字段
watch(() => mainItemInfo.value.costEstimationApprovalDetailsList, (newList) => {
  if (newList && newList.length > 0) {
    console.log(newList, 'newList')
    try {
      newList?.forEach((item, index) => {
        const calculatedFields = [
          'packMaterialCost',
          'totalCost',
          'rawMaterialPer',
          'packMaterialPer',
          'directLaborPer',
          'manufacturingPer',
          'rawMaterialPricePer',
          'packMaterialPricePer',
          'directLaborPricePer',
        ]
        calculatedFields.forEach(field => {
          if (!item.calculationResult) {
            item.calculationResult = {}
          }
        })
        calculateItemCosts(index)
      })
    } catch (err) {
      console.log(err);
    }
  }
}, { deep: true, immediate: true })
async function getInfo () {
  if (!route.params.approvalNo) return;
  loading.value = true;
  getFlowableDetail({ approvalNo: route.params.approvalNo })
    .then((response) => {
      mainItemInfo.value = response.data;
      mainItemInfo.value.costEstimationApprovalDetailsList.forEach((item) => {

        item.def5 = Number(item.def5 || 0);
        item.def2 = Number((item.def2 * 100 || 0).toFixed(2));
        item.def3 = Number((item.def3 * 100 || 0).toFixed(2));
        item.def4 = Number((item.def4 * 100 || 0).toFixed(2));
      });
      isTrue.value = mainItemInfo.value.costEstimationApprovalDetailsList.every((item) => item.expenseRatio + item.packagingRatio + item.laborRatio == 100);
      approvalDetailsRef.value?.getApprovalList(mainItemInfo.value)
      loading.value = false;
    })
    .catch((err) => {
      console.log(err);
      loading.value = false;
    });
}
/** 查询历史成本维护列表 */
function getList () {
  loadingTable.value = true;
  getHistoricalCostNoPage().then((response) => {
    grossmarginruleList.value = response.data;
    loadingTable.value = false;
  });
}
function handleClick (row) {
  prevListVisible.value = true;
  prevList.value = row.costEstimationProductFileList;
}
function handleCloseT () {
  tableVisible.value = false;
}
function handleCloseS () {
  messageVisible.value = false;
}
function handleCloseR () {
  rejectVisible.value = false;
}
function handleClose () {
  prevListVisible.value = false;
}
function handleOpenSubmitDialog () {
  const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => (item.estimatedCost * 1) == 0);
  console.log(mainItemInfo.value?.costEstimationApprovalDetailsList?.[0].scene);

  if (mainItemInfo.value?.costEstimationApprovalDetailsList?.[0].scene != 2) {
    if (arrestimatedCost.length > 0) {
      const productNames = arrestimatedCost.map((item) => item.productName).join("、");
      proxy.$message.error(`请检查 【${productNames}】 预估成本,预估成本不为0`);
      return;
    }
    const arrexpenseRatio = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => item.expenseRatio + item.packagingRatio + item.laborRatio != 100);
    if (arrexpenseRatio.length > 0) {
      console.log(arrexpenseRatio);
      const productNames = arrexpenseRatio.map((item) => item.productName).join("、");
      proxy.$message.error(`请检查 【${productNames}】 成本占比,合计应为100%`);
      return;
    }
  }
  messageVisible.value = true;
}
function handleSubmit () {
  loadingSubmit.value = true;
  mainItemInfo.value.costEstimationApprovalDetailsList.forEach((item) => {
    item.estimatedCost = Number(item.estimatedCost);
    item.expenseRatio = Number(item.expenseRatio / 100);
    item.packagingRatio = Number(item.packagingRatio / 100);
    item.laborRatio = Number(item.laborRatio / 100);
  });
  const params = {
    approvalId: mainItemInfo.value.approvalId,
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationApprovalDetailsList.map((item, index) => ({
      id: mainItemInfo.value.costEstimationApprovalDetailsList[index].id,
      productId: item.id,
      def5: item.estimatedCost,  // 预估成本
      def4: item.expenseRatio, // 原料
      def3: item.laborRatio, // 工费
      def2: item.packagingRatio, // 包材
    }))
  }
  yumiApproval(params)
    .then((response) => {
      proxy.$message.success("提交成功");
      getInfo();
      loadingSubmit.value = false;
      messageVisible.value = false;
      isClick.value = false;
    })
    .catch((err) => {
      console.log(err);
      loadingSubmit.value = false;
    });
}
const selection = ref(null);
const currentIndex = ref(null);
function handleTable (item, index) {
  tableVisible.value = true;
  currentIndex.value = index;
  getList();
}
function handleCurrentChange (row) {
  console.log(row);
  selection.value = {
    ...row
  };
}
// 添加销毁钩子
onUnmounted(() => {
  // 清理可能的全局事件监听
  // window.removeEventListener?.('resize', handleResize);

  // 关闭所有打开的对话框
  prevListVisible.value = false;
  messageVisible.value = false;
  rejectVisible.value = false;
  tableVisible.value = false;
});
function handleConfirm () {
  if (!selection.value) {
    proxy.$message.error("请选择历史成本参考");
    return;
  }
  // 工费
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].def3 = Number((selection.value.laborCostRatio * 100).toFixed(2));
  // 原料
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].def4 = Number((selection.value.materialCostRatio * 100).toFixed(2));
  // 包材
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].def2 = Number((selection.value.packagingCostRatio * 100).toFixed(2));
  tableVisible.value = false;
}
function handleOpenDialogResolve () {
  const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => item.estimatedCostDev == null || item.estimatedCostDev === '');
  if (arrestimatedCost.length > 0) {
    const productNames = arrestimatedCost.map((item) => item.productName).join("、");
    proxy.$message.error(`请检查 【${productNames}】 预估成本(开发阶段),预估成本(开发阶段)不为空`);
    return;
  }
  messageVisible.value = true;
}
function handleOpenDialogReject () {
  const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => item.estimatedCostDev == null || item.estimatedCostDev === '');
  if (arrestimatedCost.length > 0) {
    const productNames = arrestimatedCost.map((item) => item.productName).join("、");
    proxy.$message.error(`请检查 【${productNames}】 预估成本(开发阶段),预估成本(开发阶段)不为空`);
    return;
  }
  rejectVisible.value = true;
}
function handleSubmitBtn () {
  const params = {
    approvalId: mainItemInfo.value.approvalId,
    type: '0',
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationApprovalDetailsList.map((item, index) => ({
      id: mainItemInfo.value.costEstimationApprovalDetailsList[index].id,
      estimatedCostDev: item.estimatedCostDev,  // 预估成本
      estimatedCostDevRemark: item.estimatedCostDevRemark,  // 预估成本备注
      productId: item.id,
    }))
  }
  loadingSubmit.value = true;
  zyxApproval(params)
    .then((response) => {
      proxy.$message.success("提交成功");
      getInfo();
      loadingSubmit.value = false;
      messageVisible.value = false;
      isClick.value = false;
    })
    .catch((err) => {
      console.log(err);
      loadingSubmit.value = false;
    });
}

function handleRejectBtn () {
  const params = {
    approvalId: mainItemInfo.value.approvalId,
    type: '1',
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationApprovalDetailsList.map((item, index) => ({
      id: mainItemInfo.value.costEstimationApprovalDetailsList[index].id,
      estimatedCostDev: item.estimatedCostDev,  // 预估成本
      estimatedCostDevRemark: item.estimatedCostDevRemark,  // 预估成本备注
      productId: item.id,
    }))
  }
  loadingSubmit.value = true;
  zyxApproval(params)
    .then((response) => {
      proxy.$message.success("拒绝成功");
      getInfo();
      loadingSubmit.value = false;
      rejectVisible.value = false;
      isClick.value = false;
    })
    .catch((err) => {
      console.log(err);
      loadingSubmit.value = false;
    });
}
function handleConfirmRecipe () {

}
function handleReport () {

}
function handleAddInPackageQuote (row) {
  console.log(row);
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getMaxdef1
  apiName.value = listNoPageInpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.title = '新增内包材报价'
  packPriceList.value.info = row
}
function handleViewInPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getMaxdef1
  apiName.value = listNoPageInpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.info = row
  packPriceList.value.title = '查看内包材报价'
}
function handleAddOutPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getOutMaxdef1
  apiName.value = listNoPageOutpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.title = '新增外包材报价'
  packPriceList.value.info = row
}
function handleViewOutPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getOutMaxdef1
  apiName.value = listNoPageOutpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.info = row
  packPriceList.value.title = '查看外包材报价'
}
function handleAddPackPrice (list) {
  // packPriceList.value.open = true;
  // packPriceList.value.id = null
  // packPriceList.value.title = '新增内包材报价'
  // packPriceList.value.info = row
  console.log(list);
  if (packPriceList.value.title === '新增内包材报价') {
    POSTBatchInpackprice(list).then(res => {
      proxy.$modal.msgSuccess("新增成功");
      packPriceList.value.title = '查看内包材报价'
      packPriceListRef.value.getList();
      packPriceList.value.open = true;
      getInfo()
    })
  } else if (packPriceList.value.title === '新增外包材报价') {
    POSTBatchOutpackprice(list).then(res => {
      proxy.$modal.msgSuccess("新增成功");
      packPriceList.value.title = '查看外包材报价'
      packPriceListRef.value.getList();
      packPriceList.value.open = true;
      getInfo()
    })
  }

}
const computedCosts = computed(() => {
  return mainItemInfo.value.costEstimationApprovalDetailsList.map(item => {
    const packMaterialCost = (Number(item.inPackMaterialCost) + Number(item.outPackMaterialCost) || 0).toFixed(2)
    const totalCost = (Number(item.rawMaterialCost) +
      Number(item.manufacturingCost) +
      Number(item.directLabor) +
      Number(packMaterialCost) || 0).toFixed(2)
    const rawMaterialPer = totalCost > 0 ?
      ((Number(item.rawMaterialCost) / Number(totalCost)) * 100 || 0).toFixed(1) : '0.0'

    const packMaterialPer = totalCost > 0 ?
      ((Number(packMaterialCost) / Number(totalCost)) * 100 || 0).toFixed(1) : '0.0'

    const directLaborPer = totalCost > 0 ?
      ((Number(item.directLabor) / Number(totalCost)) * 100 || 0).toFixed(1) : '0.0'

    const manufacturingPer = totalCost > 0 ?
      ((Number(item.manufacturingCost) / Number(totalCost)) * 100 || 0).toFixed(1) : '0.0'

    const rawMaterialPricePer = item.msrp > 0 ?
      ((Number(item.rawMaterialCost) / Number(item.msrp)) * 100 || 0).toFixed(1) : '0.0'

    const packMaterialPricePer = item.msrp > 0 ?
      ((Number(packMaterialCost) / Number(item.msrp)) * 100 || 0).toFixed(1) : '0.0'

    const directLaborPricePer = item.msrp > 0 ?
      (((Number(packMaterialCost) + Number(item.rawMaterialCost)) / Number(item.msrp)) * 100 || 0).toFixed(1) : '0.0'

    return {
      packMaterialCost,
      totalCost,
      rawMaterialPer,
      packMaterialPer,
      directLaborPer,
      manufacturingPer,
      rawMaterialPricePer,
      packMaterialPricePer,
      directLaborPricePer
    }
  })
})
function calculateItemCosts (index) {


  try {
    const item = mainItemInfo.value.costEstimationApprovalDetailsList[index]
    if (!item) return
    // 确保数值类型
    const inPack = Number(item.calculationResult?.inPackMaterialCost) || 0
    const outPack = Number(item.calculationResult?.outPackMaterialCost) || 0
    const rawMaterial = Number(item.calculationResult?.rawMaterialCost) || 0
    const directLabor = Number(item.calculationResult?.directLabor) || 0
    const manufacturing = Number(item.calculationResult?.manufacturingCost) || 0
    const msrp = Number(item.msrp) || 0
    console.log(item.calculationResult, 'litem.calculationResult');

    // 包材成本
    item.calculationResult && (item.calculationResult.packMaterialCost = (inPack + outPack).toFixed(2))
    console.log(item.calculationResult.packMaterialCost, '包材成本');

    // 成本合计
    item.calculationResult && (item.calculationResult.totalCost = (rawMaterial + manufacturing + directLabor + Number(item.calculationResult.packMaterialCost)).toFixed(2))

    // 各种占比计算
    const totalCostNum = Number(item.calculationResult?.totalCost) || 0
    const msrpNum = Number(msrp)

    item.calculationResult && (item.calculationResult.rawMaterialPer = totalCostNum > 0 ?
      ((rawMaterial / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.packMaterialPer = totalCostNum > 0 ?
      ((Number(item.calculationResult.packMaterialCost) / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.directLaborPer = totalCostNum > 0 ?
      ((directLabor / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.manufacturingPer = totalCostNum > 0 ?
      ((manufacturing / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult.rawMaterialPricePer = msrpNum > 0 ?
      ((rawMaterial / msrpNum) * 100).toFixed(1) : '0.0'

    item.calculationResult && (item.calculationResult.packMaterialPricePer = msrpNum > 0 ?
      ((Number(item.calculationResult.packMaterialCost) / msrpNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.directLaborPricePer = msrpNum > 0 ?
      (((Number(item.calculationResult.packMaterialCost) + rawMaterial) / msrpNum) * 100).toFixed(1) : '0.0')
  } catch (err) {
    console.log(err);

  }
}

// 初始化计算字段
function initCalculatedFields (item) {
  const calculatedFields = [
    'packMaterialCost',
    'totalCost',
    'rawMaterialPer',
    'packMaterialPer',
    'directLaborPer',
    'manufacturingPer',
    'rawMaterialPricePer',
    'packMaterialPricePer',
    'directLaborPricePer'
  ]

  calculatedFields.forEach(field => {
    if (item[field] === undefined) {
      item[field] = '0.0'
    }
  })

  item.hasCalculated = true
}
function handleAddResultPrice (item, index) {
  console.log(item);
  resultpriceInfo.value = {
    open: true,
    approvalDetailsId: item.id,
    title: '新增测算',
    msrp: item.msrp,
    msrpRange: item.msrpRange,
    subject: item.subject,
  }
}
function handleEditResultPrice (item, index) {
  resultpriceInfo.value = {
    open: true,
    approvalDetailsId: item.id,
    title: '编辑测算',
    msrp: item.msrp,
    msrpRange: item.msrpRange,
    subject: item.subject,
  }
}
// function toadd () { }
async function handleTransmit (type) {
  console.log('测试场景：：：', mainItemInfo.value.costEstimationApprovalDetailsList[0].scene);
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2) {
    // yumi 
    if (userStore.permissions.includes('cost:yumi:mainItemInfo')) {
      const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => (item.def5 * 1) == 0);
      console.log(mainItemInfo.value?.costEstimationApprovalDetailsList?.[0].scene);
      if (arrestimatedCost.length > 0) {
        const productNames = arrestimatedCost.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 预估成本,预估成本不为0`);
        return;
      }
      const arrexpenseRatio = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => item.def2 + item.def3 + item.def4 != 100);
      if (arrexpenseRatio.length > 0) {
        console.log(arrexpenseRatio);
        const productNames = arrexpenseRatio.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 成本占比,合计应为100%`);
        return;
      }
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          def5: mainItem.def5,
          def2: (mainItem.def2 / 100).toFixed(2),
          def3: (mainItem.def3 / 100).toFixed(2),
          def4: (mainItem.def4 / 100).toFixed(2),
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
          setTimeout(() => {
            getInfo();
          }, 500);
        })
      }
    }
    // 配方确认
    if (userStore.permissions.includes('cost:formula:mainItemInfo')) {
      const allProductChecked = mainItemInfo.value.costEstimationApprovalDetailsList.every(item =>
        (item.recipeStatus == 0 || item.recipeStatus == 1) &&
        (item.recipeStatus != 1 || (item.recipeResion != null && item.recipeResion !== ''))
      );
      if (!allProductChecked) {
        const productNames = allProductChecked.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 配方是否确认`);
        return;
      }
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          recipeStatus: mainItem.recipeStatus,
          recipeResion: mainItem.recipeResion,
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
          setTimeout(() => {
            getInfo();
          }, 500);
        })
      }
    }
    // 生产工时是否上报
    if (userStore.permissions.includes('cost:productionhours:mainItemInfo')) {
      const allManhourChecked = mainItemInfo.value.costEstimationApprovalDetailsList.every(item => item.productionHoursStatus == 0 || item.productionHoursStatus == 1);
      if (!allManhourChecked) {
        const productNames = allManhourChecked.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 生产工时是否确认`);
        return;
      }
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          productionHoursStatus: mainItem.productionHoursStatus,
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
          setTimeout(() => {
            getInfo();
          }, 500);
        })
      }
    }
    // 内包材
    if (userStore.permissions.includes('cost:inpackquotation:mainItemInfo')) {
      console.log("内包材：", userStore.permissions.includes('cost:inpackquotation:mainItemInfo'));
      const allInpackPriceEmpty = mainItemInfo.value.costEstimationApprovalDetailsList.filter(async item => {
        const response = await listNoPageOutpackprice({ approvalDetailsId: item.id });
        console.log(response.data, '内包材');
        const isEmpty = Object.keys(response.data).length > 0;
        if (isEmpty) {
          return item
        }
      })

      if (allInpackPriceEmpty && allInpackPriceEmpty.length > 0) {
        const productNames = allInpackPriceEmpty.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】内包材报价是否提交`);
        return;
      } else {
        approvalDetailsRef.value?.handleSubmit(type)
        setTimeout(() => {
          getInfo();
        }, 500);
      }
    }
    // 外包材
    if (userStore.permissions.includes('cost:outpackquotation:mainItemInfo')) {
      console.log("外包材：" + userStore.permissions.includes('cost:outpackquotation:mainItemInfo'));
      const checks = mainItemInfo.value.costEstimationApprovalDetailsList.filter(async item => {
        const response = await listNoPageOutpackprice({ approvalDetailsId: item.id });
        console.log(response.data, '外包材');
        const isEmpty = Object.keys(response.data).length > 0;
        if (isEmpty) {
          return item
        }
      })
      console.log(checks, allInpackPriceEmpty);

      const allInpackPriceEmpty = checks.every(result => result.isEmpty);
      if (!allInpackPriceEmpty) {
        const productNames = checks.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】外包材报价是否提交`);
        return;
      } else {
        approvalDetailsRef.value?.handleSubmit(type)
        setTimeout(() => {
          getInfo();
        }, 500);
      }
    }
  }
  // 赵永霞
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene == 2) {
    if (userStore.permissions.includes('cost:managerment:mainItemInfo')) {
      const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => item.estimatedCostDev == null || item.estimatedCostDev === '');
      if (arrestimatedCost.length > 0) {
        const productNames = arrestimatedCost.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 预估成本(开发阶段),预估成本(开发阶段)不为空`);
        return;
      }
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          estimatedCostDev: mainItem.estimatedCostDev,
          estimatedCostDevRemark: mainItem.estimatedCostDevRemark,
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
          setTimeout(() => {
            getInfo();
          }, 500);
        })
      }
    }
  }
  // 测算结果
  if (userStore.permissions.includes('cost:costresult:mainItemInfo')) {
    const incompleteCostData = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item =>
      item.calculationResult && (item.calculationResult?.rawMaterialCost == null || item.calculationResult?.rawMaterialCost == "" || item.calculationResult?.rawMaterialCost == 0 || item.calculationResult?.inPackMaterialCost == null || item.calculationResult?.inPackMaterialCost == "" || item.calculationResult?.inPackMaterialCost == 0 || item.calculationResult?.directLabor == null || item.calculationResult?.directLabor == "" || item.calculationResult?.directLabor == 0 || item.calculationResult?.manufacturingCost == null || item.calculationResult?.manufacturingCost == "" || item.calculationResult?.manufacturingCost == 0)
    );
    console.log(incompleteCostData, '测算结果');
    if (incompleteCostData.length > 0) {
      const productNames = incompleteCostData.map((item) => item.productName).join("、");
      proxy.$message.error(`请检查 【${productNames}】 测算结果,请填写完整`);
      return;
    }
    let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
      return {
        approvalDetailsId: mainItem.id,
        msrp: mainItem.msrp,
        rawMaterialCost: mainItem.calculationResult?.rawMaterialCost,
        inPackMaterialCost: mainItem.calculationResult?.inPackMaterialCost,
        outPackMaterialCost: mainItem.calculationResult?.outPackMaterialCost,
        packMaterialCost: mainItem.calculationResult?.packMaterialCost,
        directLabor: mainItem.calculationResult?.directLabor,
        manufacturingCost: mainItem.calculationResult?.manufacturingCost,
        totalCost: mainItem.calculationResult?.totalCost,
        rawMaterialPer: (mainItem.calculationResult?.rawMaterialPer / 100).toFixed(2),
        packMaterialPer: (mainItem.calculationResult?.packMaterialPer / 100).toFixed(2),
        directLaborPer: (mainItem.calculationResult?.directLaborPer / 100).toFixed(2),
        manufacturingPer: (mainItem.calculationResult?.manufacturingPer / 100).toFixed(2),
        rawMaterialPricePer: (mainItem.calculationResult?.rawMaterialPricePer / 100).toFixed(2),
        packMaterialPricePer: (mainItem.calculationResult?.packMaterialPricePer / 100).toFixed(2),
        directLaborPricePer: (mainItem.calculationResult?.directLaborPricePer / 100).toFixed(2),
        remark: mainItem.calculationResult?.remark,
      }
    })
    if (queryParams && queryParams.length > 0) {
      console.log(queryParams, 'rrrrrrrrrrrrrrrrr');

    }
  }

}
function submitForm (item) {
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].calculationResult && mainItemInfo.value.costEstimationApprovalDetailsList[0].calculationResult.id) {
    editBatchResultPrice(queryParams).then(res => {
      proxy.$modal.msgSuccess("操作成功");
      console.log(mainItemInfo.value);
      approvalDetailsRef.value?.handleSubmit(type)
      setTimeout(() => {
        getInfo();
      }, 500);
    })
  } else {
    addBatchResultPrice(queryParams).then(res => {
      proxy.$modal.msgSuccess("操作成功");
      console.log(mainItemInfo.value);
      approvalDetailsRef.value?.handleSubmit(type)
      setTimeout(() => {
        getInfo();
      }, 500);
    })
  }
}
getInfo();
</script>
<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.responsive-detail-form {
  padding: 20px;
  background: #ffffff;
  border-radius: 4px;
}

.form-content {
  word-break: break-word;
  min-height: 24px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .responsive-detail-form {
    padding: 12px;
  }

  .detail-form-item :deep(.el-form-item__label) {
    padding-bottom: 4px;
    line-height: 1.4;
  }

  .form-content {
    font-size: 14px;
  }
}

/* 超小屏幕优化 */
@media (max-width: 480px) {
  .detail-form-item {
    margin-bottom: 8px;
  }

  .form-content {
    white-space: pre-wrap;
    line-height: 1.5;
  }
}

.box {
  padding: 10px 20px;
  padding-top: 15px;
  border-radius: 10px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
  margin-top: 20px;
}

::v-deep .el-form-item {
  margin-bottom: 0px;
}

.red {
  color: #ce1414;
}
</style>
