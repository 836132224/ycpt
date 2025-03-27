<template>
  <div>
    <el-form ref="ruleFormRef" :model="data" label-width="100px" class="demo-ruleForm" label-position="left"
      status-icon>

      <div class="formadd">

        <div class="tel">
          <el-form-item label="达人名称">
            <el-input v-model="params.influencer_name" @input="getlist" style="width: 180px" />
          </el-form-item>
        </div>

        <div class="user">
          <el-form-item label="审批创建日期">
            <el-config-provider :locale="zhCn">
              <el-date-picker @change="getlist" style="width: 180px" v-model="params.create_approval_time" type="date"
                placeholder="" size="Default" />
            </el-config-provider>
          </el-form-item>
        </div>



        <div class="btnbox">
          <el-button type="" plain color="#4682B4" icon="RefreshRight" @click="reprovisionfn">重置</el-button>
          <el-button type="" plain color="#4682B4" icon="Upload" @click="derivefn">导出</el-button>
        </div>
      </div>
    </el-form>


    <div>

      <div class="shopcartable">
        <el-table :data="data" stripe style="width: 100%; height: 50vh; backgroundcolor: #fff" v-loading="loading"
          row-key="id" border :header-cell-style="{
            fontSize: '15px',
            backgroundColor: '#eceef1',
            color: '#4682B4',
            borderRight: 'solid .5px #ccc',
          }" @row-click="handleSelectionChanges" ref="table">


          <el-table-column label="审批创建日期" show-overflow-tooltip min-width="140px">

            <template #default="scope">
              {{ moment(scope.row.create_approval_time).format(
                "YYYY-MM-DD HH:mm"
              ) }}
            </template>

          </el-table-column>

          <el-table-column prop="approval_status" label="审批状态" show-overflow-tooltip>
            <template #default="scope">
              <el-tag :type="scope.row.approval_status == '审批中'
                ? 'warning'
                : scope.row.approval_status == '已通过'
                  ? 'success'
                  : 'danger'
                " disable-transitions>
                {{ scope.row.approval_status }}
              </el-tag>
            </template>


          </el-table-column>


          <el-table-column prop="approval_result" label="审批结果" show-overflow-tooltip>
            <template #default="scope">

            </template>

          </el-table-column>


          <el-table-column prop="influencer_name" label="达人名称" show-overflow-tooltip />
          <el-table-column prop="platform" label="平台" show-overflow-tooltip />

          <el-table-column prop="promotion_level" label="大促等级" show-overflow-tooltip />
          <el-table-column prop="expert_grade" label="达人等级" show-overflow-tooltip />
          <el-table-column prop="cooperation_frequency" label="合作频次" show-overflow-tooltip />
          <el-table-column prop="discount_methods" label="优惠方式" show-overflow-tooltip />
          <el-table-column prop="pit_cost" label="坑位费" show-overflow-tooltip />
          <el-table-column prop="live_time" label="直播日期" show-overflow-tooltip min-width="100px" />

          <el-table-column prop="live_broadcast" label="直播间名称" show-overflow-tooltip />
          <el-table-column prop="commission_rate" label="佣金比例" show-overflow-tooltip />
          <el-table-column prop="pit_production_estimation" label="坑产预估" show-overflow-tooltip />
          <el-table-column prop="roi" label="Roi" show-overflow-tooltip />
          <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
          <el-table-column prop="name" label="填报人" show-overflow-tooltip />

          <el-table-column prop="remark" label="备注" show-overflow-tooltip />


          <el-table-column fixed="right" label="操作" width="70" align="center">

            <template #default="scope">
              <span style="color:#4682B4; cursor: pointer" @click="getDetails(scope.row)">
                查看

              </span>
            </template>
          </el-table-column>


        </el-table>
      </div>

      <div class="box-page">
        <el-pagination v-model:current-page="params.skip" v-model:page-size="params.limit"
          :page-sizes="[10, 15, 20, 30]" layout="sizes, prev, pager, next" :total="params.total"
          @size-change="getlist()" @current-change="getlist()" />
      </div>
    </div>
    <Machinemodel ref="Machinemodels"> </Machinemodel>
  </div>
</template>
<script setup>
import { useRouter, useRoute } from "vue-router";
import { ref, watch, onMounted, nextTick } from "vue";
import { getAcion, postAcion, uploadAcion } from "@/api/api";
import calculate from "@/store/calculate"
import usemyuser from "@/hooks/usemyuser.js"
import Machinemodel from "./Machinemodel.vue"
import moment from "moment"
import zhCn from 'element-plus/es/locale/lang/zh-cn'
const Machinemodels = ref(null)
const store = calculate()
const Router = useRouter();
const Route = useRoute();
const data = ref([]); //数据源
const shopcarmodels = ref(null);
const table = ref(null);
const loading = ref(false);
const params = ref({
  ...usemyuser(),
  skip: 1,
  limit: 10,
  total: 0,
})
onMounted(() => {
  getlist()
});
const getlist = async () => {
  loading.value = true
  try {
    await getAcion("/calculation/refresh_approval_status/")
    params.value.calculation_user_role = JSON.parse(window.sessionStorage.getItem("jurisdiction")).find((item) => item.calculation_type_name == '达播').calculation_user_role
    const res = await postAcion("/calculation/all_dabo_approval/", params.value)
    data.value = res.result
    params.value.skip = res.skip;
    params.value.limit = res.limit;
    params.value.total = res.total;

  } finally {
    loading.value = false
  }
}


const reprovisionfn = () => {
  params.value = {
    ...usemyuser(),
    skip: 1,
    limit: 10,
    total: 0,
  }
  getlist()
};



const handleSelectionChanges = async (value, column, event) => {
  nextTick(() => {
    table.value.toggleRowExpansion(value);
  });
};



const derivefn = async () => {
  loading.value = true
  let jurisdiction = JSON.parse(window.sessionStorage.getItem("jurisdiction")).find(item => item.calculation_type_name == '达播')
  let data = { ...usemyuser(), ...jurisdiction }
  try {
    let res = await postAcion("/calculation/download_dabo_data/", data);
    if (res.code == 200) {
      const downloadURL = import.meta.env.VITE_APP_API_URL + "/" + res.result;
      let num = setTimeout(() => {
        const a = document.createElement("a");
        a.href = downloadURL;
        a.click();
        a.setAttribute("download", "approval_document.xlsx");

        window.URL.revokeObjectURL(downloadURL);
        showSuccessToast(res.message);
        clearTimeout(num);
      }, 500);
    }
  } finally {
    loading.value = false
  }



}





//查看机制
const getDetails = async (row) => {
  Machinemodels.value.open(row.Approve_id)
};

</script>

<style lang="scss" scoped>
::v-deep .expandtable .el-table__cell {
  font-weight: normal;
  background-color: #f7f6f6 !important;
  border-bottom: 0px !important;
  overflow: hidden;
}

.expandtable {
  overflow: hidden;
  border-radius: 10px;
}

::v-deep .el-table__cell {
  border-bottom: 0px !important;
}

.el-icon:hover {
  color: #4682b4;
  cursor: pointer;
}

.btnbox {
  display: flex;
  flex-wrap: wrap;
}

/* 适配PC设备的媒体查询 */
@media (min-width: 600px) {
  .tableexpand {
    width: 83vw;
  }

  .formadd {
    display: flex;
    flex-wrap: wrap;

    div {
      margin-right: 10px;
    }
  }

  .inputitem {
    width: 140px;
  }
}

/* 适配移动设备的媒体查询 */
@media (max-width: 600px) {
  .btnbox {
    margin: 10px;
  }

  .inputitem {
    width: 4rem;
  }
}
</style>