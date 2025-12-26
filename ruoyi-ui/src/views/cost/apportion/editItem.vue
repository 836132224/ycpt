<template>
  <!-- v-if="mainItemInfo?.costEstimationProductList?.[0].scene != 2" -->
  <!-- <div style="text-align: right; padding-right: 30px" v-if="mainItemInfo.flag == '0' && isClick">
      <el-button type="primary" @click="handleOpenSubmitDialog" v-hasPermi="['cost:yumi:mainItemInfo']"
     >提交</el-button>
      <el-button type="primary" @click="handleOpenDialogResolve" v-hasPermi="['cost:managerment:mainItemInfo']"
        v-if="mainItemInfo?.costEstimationProductList?.[0].scene == 2">提交</el-button>
      <el-button type="danger" @click="handleOpenDialogReject" v-hasPermi="['cost:managerment:mainItemInfo']"
        v-if="mainItemInfo?.costEstimationProductList?.[0].scene == 2">拒绝</el-button>
    </div> -->
  <div v-loading="loading" style="padding-bottom: 20px">
    <ApprovalDetails v-model:approvalInfo="mainItemInfo" v-model:pageType="route.query.pageType">
      <template #approvalDetails>
        <div style="max-height: 80vh;overflow-y: auto;overflow-x: hidden;">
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
            <div v-for="(item, index) in mainItemInfo.costEstimationProductList" :key="item.id" class="box">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="(col, index) in listColumns" :key="index">
                  <el-form-item :label="col.label" :prop="col.prop">
                    <div class="form-content" v-if="col.prop != 'costEstimationProductFileList'">
                      {{ col.formatter(item[col.prop]) }}
                    </div>
                    <div class="form-content" v-else>
                      <el-button link type="primary" @click="handleClick(item)"
                        v-if="item.costEstimationProductFileList?.length > 0">
                        查看
                      </el-button>
                      <span v-else>-</span>
                    </div>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="预估成本" prop="estimatedCost">
                    <div class="form-content">
                      <el-input type="number" v-model.trim="item.estimatedCost" style="width: 60%;">
                        <template #append>元</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="原材料成本占比" prop="expenseRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.expenseRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="原材料成本上限">
                    <div class="form-content">
                      {{ (item.estimatedCost * item.expenseRatio / 100).toFixed(2) }} 元
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="包材成本占比" prop="packagingRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.packagingRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="包材成本上限">
                    <div class="form-content">
                      {{ (item.estimatedCost * item.packagingRatio / 100).toFixed(2) }} 元
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="工费成本占比" prop="laborRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.laborRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="工费成本上限">
                    {{ (item.estimatedCost * item.laborRatio / 100).toFixed(2) }} 元
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:managerment:mainItemInfo']" v-if="item.scene == 2">
                  <el-form-item label="预估成本(开发阶段)">
                    <el-input v-model.trim="item.estimatedCostDev" style="width: 60%;" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:managerment:mainItemInfo']" v-if="item.scene == 2">
                  <el-form-item label="备注">
                    <el-input v-model.trim="item.estimatedCostDevRemark" style="width: 60%" type="textarea" />
                  </el-form-item>
                </el-col>
              </el-row>
              <div style="text-align: right" v-hasPermi="['cost:yumi:mainItemInfo']"
                v-if="mainItemInfo?.costEstimationProductList?.[0].scene != 2">
                <el-button type="primary" @click="handleTable(item, index)">历史成本参考</el-button>
              </div>
            </div>
            <div v-for="(item, index) in mainItemInfo.costEstimationProductList" :key="item.id" class="box">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="(col, index) in listColumns" :key="index">
                  <el-form-item :label="col.label" :prop="col.prop">
                    <div class="form-content" v-if="col.prop != 'costEstimationProductFileList'">
                      {{ col.formatter(item[col.prop]) }}
                    </div>
                    <div class="form-content" v-else>
                      <el-button link type="primary" @click="handleClick(item)"
                        v-if="item.costEstimationProductFileList?.length > 0">
                        查看
                      </el-button>
                      <span v-else>-</span>
                    </div>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="预估成本" prop="estimatedCost">
                    <div class="form-content">
                      <el-input type="number" v-model.trim="item.estimatedCost" style="width: 60%;">
                        <template #append>元</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="原材料成本占比" prop="expenseRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.expenseRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="原材料成本上限">
                    <div class="form-content">
                      {{ (item.estimatedCost * item.expenseRatio / 100).toFixed(2) }} 元
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="包材成本占比" prop="packagingRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.packagingRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="包材成本上限">
                    <div class="form-content">
                      {{ (item.estimatedCost * item.packagingRatio / 100).toFixed(2) }} 元
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="工费成本占比" prop="laborRatio">
                    <div class="form-content">
                      <el-input v-model.trim="item.laborRatio" style="width: 60%;">
                        <template #append>%</template>
                      </el-input>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:yumi:mainItemInfo']" v-if="item.scene != 2">
                  <el-form-item label="工费成本上限">
                    {{ (item.estimatedCost * item.laborRatio / 100).toFixed(2) }} 元
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:managerment:mainItemInfo']" v-if="item.scene == 2">
                  <el-form-item label="预估成本(开发阶段)">
                    <el-input v-model.trim="item.estimatedCostDev" style="width: 60%;" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;"
                  v-hasPermi="['cost:managerment:mainItemInfo']" v-if="item.scene == 2">
                  <el-form-item label="备注">
                    <el-input v-model.trim="item.estimatedCostDevRemark" style="width: 60%" type="textarea" />
                  </el-form-item>
                </el-col>
              </el-row>
              <div style="text-align: right" v-hasPermi="['cost:yumi:mainItemInfo']"
                v-if="mainItemInfo?.costEstimationProductList?.[0].scene != 2">
                <el-button type="primary" @click="handleTable(item, index)">历史成本参考</el-button>
              </div>
            </div>
          </div>

        </div>

      </template>
    </ApprovalDetails>

    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <el-dialog v-model="messageVisible" title="提交" :before-close="handleCloseS" append-to-body draggable
      destroy-on-close>
      <span>提交后无法修改，流程将进入下一环节，请确认是否提交？</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="messageVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="loadingSubmit"
            v-hasPermi="['cost:yumi:mainItemInfo']">
            确认
          </el-button>
          <el-button type="primary" @click="handleSubmitBtn" :loading="loadingSubmit"
            v-hasPermi="['cost:managerment:mainItemInfo']">确认</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog v-model="rejectVisible" title="拒绝" :before-close="handleCloseR" append-to-body draggable
      destroy-on-close>
      <span>提交后无法修改，流程将终止，请确认是否拒绝？</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRejectBtn" :loading="loadingSubmit"
            v-hasPermi="['cost:managerment:mainItemInfo']">确认</el-button>
        </div>
      </template>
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
  </div>
</template>
<script setup name="ApportionItem">
import useAppStore from '@/store/modules/app'
import ApprovalDetails from "@/components/ApprovalDetails/index.vue";
import { Splitpanes, Pane } from "splitpanes"
import "splitpanes/dist/splitpanes.css"
import { getApprovalDetail, getHistoricalCostNoPage, yumiApproval, zyxApproval } from "@/api/cost/historical.js";
import imgLists from "../componts/imgLists.vue";
import { parseTime } from "@/utils/ruoyi.js";
import { ro } from 'element-plus/es/locales.mjs';
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict("scene", "subject");
const appStore = useAppStore()
const route = useRoute();
const loading = ref(true);
const loadingTable = ref(true);
const loadingSubmit = ref(false);
const prevListVisible = ref(false);
const prevList = ref([]);
const prevType = ref("view");
const tableVisible = ref(false);
const messageVisible = ref(false);
const rejectVisible = ref(false);
const isClick = ref(true);
const grossmarginruleList = ref([]);
const isTrue = ref(true);
const mainItemInfo = ref({
  createTime: "",
  approvalNo: "",
  hasSecond: "",
  approvalStatus: "",
  costEstimationApprovalDetailsList: [],
});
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
const listColumns = ref([
  { label: "产品名称", prop: "productName", formatter: (v) => v },
  { label: "产品编码", prop: "productCode", formatter: (v) => v },
  { label: "产品简称", prop: "productShotName", formatter: (v) => v },
  { label: "测算提交时间", prop: "createTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "生产企业", prop: "subject", formatter: (v) => subject.value.find((item) => item.value == v)?.label, },
  { label: "规格", prop: "specs", formatter: (v) => v },
  { label: "计量单位", prop: "baseUnit", formatter: (v) => v },
  { label: "建议零售价", prop: "msrp", formatter: (v) => proxy.$formatNumber(v), },
  { label: "建议零售价区间", prop: "msrpRange", formatter: (v) => v },
  { label: "产品级别", prop: "productGrade", formatter: (v) => v },
  { label: "主控渠道", prop: "mainControlChannel", formatter: (v) => v },
  { label: "预计上市时间", prop: "expectedTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "包装结构图", prop: "costEstimationProductFileList", width: 100, formatter: (v) => (v.length > 0 ? "查看" : "-"), },
  { label: "测算场景", prop: "scene", formatter: (v) => scene.value.find((item) => item.value == v)?.label, },
]);
const tableProps = ref([
  { props: "productCategory", label: "产品品类", formatter: (v) => v },
  { props: "materialCostRatio", label: "原材料成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "packagingCostRatio", label: "包材成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "laborCostRatio", label: "工费成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "totalRatio", label: "合计(%)", formatter: (v) => v * 100 || 0 },
]);
async function getInfo () {
  if (!route.params.approvalNo) return;
  loading.value = true;
  getApprovalDetail({ approvalId: route.params.approvalNo })
    .then((response) => {
      mainItemInfo.value = response.data;
      mainItemInfo.value.costEstimationProductList.forEach((item) => {
        item.estimatedCost = Number(item.estimatedCost || 0);
        item.expenseRatio = Number((item.expenseRatio * 100).toFixed(2) || 0);
        item.packagingRatio = Number((item.packagingRatio * 100).toFixed(2) || 0);
        item.laborRatio = Number((item.laborRatio * 100).toFixed(2) || 0);
        item.estimatedCostDev = mainItemInfo.value.costEstimationApprovalDetailsList.find((detail) => detail.productIds == item.id)?.estimatedCostDev || '';
        item.estimatedCostDevRemark = mainItemInfo.value.costEstimationApprovalDetailsList.find((detail) => detail.productIds == item.id)?.estimatedCostDevRemark || "";
      });
      isTrue.value = mainItemInfo.value.costEstimationProductList.every((item) => item.expenseRatio + item.packagingRatio + item.laborRatio == 100);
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
  const arrestimatedCost = mainItemInfo.value.costEstimationProductList.filter((item) => (item.estimatedCost * 1) == 0);
  console.log(mainItemInfo.value?.costEstimationProductList?.[0].scene);

  if (mainItemInfo.value?.costEstimationProductList?.[0].scene != 2) {
    if (arrestimatedCost.length > 0) {
      const productNames = arrestimatedCost.map((item) => item.productName).join("、");
      proxy.$message.error(`请检查 【${productNames}】 预估成本,预估成本不为0`);
      return;
    }
    const arrexpenseRatio = mainItemInfo.value.costEstimationProductList.filter((item) => item.expenseRatio + item.packagingRatio + item.laborRatio != 100);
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
  mainItemInfo.value.costEstimationProductList.forEach((item) => {
    item.estimatedCost = Number(item.estimatedCost);
    item.expenseRatio = Number(item.expenseRatio / 100);
    item.packagingRatio = Number(item.packagingRatio / 100);
    item.laborRatio = Number(item.laborRatio / 100);
  });
  const params = {
    approvalId: mainItemInfo.value.approvalId,
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationProductList.map((item, index) => ({
      id: mainItemInfo.value.costEstimationApprovalDetailsList[index].id,
      productId: item.id,
      def5: item.estimatedCost,  // 预估成本
      def4: item.expenseRatio, // 原材料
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
function handleConfirm () {
  if (!selection.value) {
    proxy.$message.error("请选择历史成本参考");
    return;
  }
  mainItemInfo.value.costEstimationProductList[currentIndex.value].laborRatio = Number((selection.value.laborCostRatio * 100).toFixed(2));
  mainItemInfo.value.costEstimationProductList[currentIndex.value].expenseRatio = Number((selection.value.materialCostRatio * 100).toFixed(2));
  mainItemInfo.value.costEstimationProductList[currentIndex.value].packagingRatio = Number((selection.value.packagingCostRatio * 100).toFixed(2));
  tableVisible.value = false;
}
function handleOpenDialogResolve () {
  const arrestimatedCost = mainItemInfo.value.costEstimationProductList.filter(item => item.estimatedCostDev == null || item.estimatedCostDev === '');
  if (arrestimatedCost.length > 0) {
    const productNames = arrestimatedCost.map((item) => item.productName).join("、");
    proxy.$message.error(`请检查 【${productNames}】 预估成本(开发阶段),预估成本(开发阶段)不为空`);
    return;
  }
  messageVisible.value = true;
}
function handleOpenDialogReject () {
  const arrestimatedCost = mainItemInfo.value.costEstimationProductList.filter(item => item.estimatedCostDev == null || item.estimatedCostDev === '');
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
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationProductList.map((item, index) => ({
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
    costEstimationApprovalDetailsList: mainItemInfo.value.costEstimationProductList.map((item, index) => ({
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
