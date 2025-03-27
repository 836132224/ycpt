<template>
  <div>

    <el-form :model="calculatedata" label-width="100" ref="form" :rules="rules">
      <el-form-item label="手机号">
        <el-input v-model="calculatedata.phone" disabled style="width: 200px;" />
      </el-form-item>
      <el-form-item label="填报人">
        <el-input v-model="calculatedata.name" disabled style="width: 200px;" />
      </el-form-item>

      <el-form-item label="平台" prop="Platform_id">
        <!-- <el-input v-model="calculatedata.platform"  clearable style="width: 200px;"/> -->

        <el-select v-model="calculatedata.Platform_id" style="width: 200px">
          <el-option v-for="item in platformlist" :key="item.platform" :label="item.platform" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="大促等级" prop="Promotion_Level_id">
        <!-- <el-input v-model="calculatedata.promotion_level"  clearable style="width: 200px;"/> -->
        <el-select v-model="calculatedata.Promotion_Level_id" style="width: 200px">
          <el-option v-for="item in promotion_levellist" :key="item.promotion_level" :label="item.promotion_level"
            :value="item.id" />
        </el-select>


      </el-form-item>
      <el-form-item label="达人名称" prop="influencer_name">
        <el-input v-model="calculatedata.influencer_name" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="达人等级" prop="Expert_Grade_id">

        <el-select v-model="calculatedata.Expert_Grade_id" style="width: 200px">
          <el-option v-for="item in expert_gradelisst" :key="item.expert_grade" :label="item.expert_grade"
            :value="item.id" />
        </el-select>


      </el-form-item>


      <el-form-item label="合作频次" prop="Cooperation_Frequency_id">


        <el-select v-model="calculatedata.Cooperation_Frequency_id" style="width: 200px">
          <el-option v-for="item in cooperation_frequencylist" :key="item.cooperation_frequency"
            :label="item.cooperation_frequency" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="优惠方式" prop="Discount_Methods_id">
        <el-select v-model="calculatedata.Discount_Methods_id" style="width: 200px">
          <el-option v-for="item in discount_methodslist" :key="item.discount_methods" :label="item.discount_methods"
            :value="item.id" />
        </el-select>


      </el-form-item>
      <el-form-item label="坑位费" prop="pit_cost">

        <el-input v-model.string="calculatedata.pit_cost" :formatter="(value) =>
          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
          " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="直播时间" prop="live_time">
        <el-config-provider :locale="zhCn">
          <el-date-picker v-model="calculatedata.live_time" type="date" value-format="YYYY-MM-DD"
            style="width: 200px;" />

        </el-config-provider>
      </el-form-item>


      <el-form-item label="佣金比例(%)" prop="commission_rate">
        <el-input v-model.number="calculatedata.commission_rate" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="直播间名称" prop="live_broadcast">
        <el-input v-model="calculatedata.live_broadcast" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="坑产预估" prop="pit_production_estimation">
        <el-input v-model.string="calculatedata.pit_production_estimation" :formatter="(value) =>
          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
          " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="Roi" prop="roi">
        <el-input v-model="calculatedata.roi" disabled clearable style="width: 200px;" />
      </el-form-item>

      <el-form-item label="品牌" prop="brand">
        <el-select v-model="calculatedata.brand" clearable style="width: 200px">
          <el-option v-for="item in brandlist" :key="item.brand" :label="item.brand" :value="item.brand" />
        </el-select>
      </el-form-item>



      <el-form-item label="备注">
        <el-input style="width: 200px;" v-model="calculatedata.remark" placeholder="备注" clearable show-word-limit
          :autosize="{ minRows: 2, maxRows: 4 }" type="textarea" maxlength="80" resize="none" />
      </el-form-item>
    </el-form>
    <div>
      <el-button type="" plain color="#4682B4" icon="Plus" @click="reprovisionfn">添加机制</el-button>
    </div>
    <div class="table">
      <el-table :data="calculatedata.dabo_mechanism_info" style="" class="table" max-height="460" :header-cell-style="{
        fontSize: '15px',
        color: '#4682B4',
      }" @row-click="handleSelectionChanges" :row-key="row => row.id" ref="table">
        <el-table-column type="expand">
          <template #default="scope">
            <div style="  background-color: #f7f6f6 !important;">
              <div class="tableexpand">
                <el-table :data="scope.row.ProductIn" style=" font-size: 12px; " class="expandtable"
                  :row-key="row => row.goods_no" :header-cell-style="{
                    fontSize: '13px',
                    color: 'rgba(9.9.9.9)',
                  }">
                  <el-table-column prop="" label="" width="50" show-overflow-tooltip />
                  <el-table-column property="goods_no" label="货品编号" width="120" show-overflow-tooltip />
                  <el-table-column property="goods_name" label="货品名称" show-overflow-tooltip />
                  <el-table-column property="brand" label="品牌" show-overflow-tooltip />
                  <el-table-column property="specs" label="规格" show-overflow-tooltip />
                  <el-table-column property="retail_price" width="100" label="价格" show-overflow-tooltip />

                  <el-table-column property="goods_qty" label="数量" align="center" width="180">
                    <template #default="{ row }">
                      <el-input-number v-model.number="row.goods_qty" :key="row.goods_no" :min="1" />
                    </template>

                  </el-table-column>
                  <el-table-column property="goods_grade" label="产品性质" width="130" show-overflow-tooltip>
                    <template #default="{ row }">
                      <el-select v-model="row.goods_grade" class="m-2" style="width: 100px;" placeholder="Select">
                        <el-option key="1" label="主品" value="主品" />
                        <el-option key="0" label="赠品" value="赠品" />
                        <el-option key="2" label="秒杀品" value="秒杀品" />
                      </el-select>
                    </template>

                  </el-table-column>

                  <el-table-column property="specs" label="零售总价" show-overflow-tooltip>
                    <template #default="{ row }">
                      <div> {{ (row.goods_qty * row.retail_price).toFixed(2) }}</div>
                    </template>

                  </el-table-column>

                  <el-table-column fixed="right" label="操作" width="110">
                    <template #default="scopes,">
                      <el-button size="small" @click="delshopcar(scopes, scope)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="mechanism_name" label="机制名称" show-overflow-tooltip />

        <el-table-column fixed="right" label="操作" width="110">
          <template #default="scope">
            <el-dropdown @click.stop>
              <el-button color="#4682B4" @click.stop>
                操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <el-button plain size="small" @click.stop="delfn(scope)"
                      icon="Delete">删除机制</el-button></el-dropdown-item>
                  <el-dropdown-item>
                    <el-button plain size="small" @click.stop="addfn(scope)"
                      icon="Sort">添加商品</el-button></el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class='calcbox'>
      <el-button type="" color="#637482" icon="Tickets" @click="calculatefn">测算</el-button>
    </div>

    <Addmodel ref="Addmodeldom" @addshopcars="addshopcars"></Addmodel>

    <Calcmodel ref="Calcmodeldom"> </Calcmodel>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, nextTick } from "vue"
import Addmodel from "@/components/Addmodel.vue"
import { getAcion } from "@/api/api"
import usemyuser from "@/hooks/usemyuser.js"
import calculatestore from '@/store/calculate'
import Calcmodel from './components/Calcmodel.vue'
import { getplatformfn, getpromotion_levefn, getcooperation_frequencyfn, getexpert_gradelisstfn, getdiscount_methodslistfn, getbrandlistfn } from "@/data"
import { useRoute } from "vue-router"
import zhCn from 'element-plus/es/locale/lang/zh-cn'
const Route = useRoute()
const form = ref(null)
const store = calculatestore()
const calculatedata = ref(JSON.parse(window.sessionStorage.getItem("calculatedata")) || {
  dabo_mechanism_info: [
  ]
})
const Calcmodeldom = ref(null)
const table = ref(null)
const Addmodeldom = ref(null)
const rules = ref({
  Platform_id: [{ required: true, message: "请选择平台", trigger: "change" }],
  Promotion_Level_id: [{ required: true, message: "请选择大促等级", trigger: "change" }],
  influencer_name: [
    { required: true, message: "请输入达人名称", trigger: "blur" },
  ],
  Expert_Grade_id: [
    { required: true, message: "请选择达人等级", trigger: "change" },
  ],
  Cooperation_Frequency_id: [
    { required: true, message: "请选择合作频次", trigger: "change" },
  ],
  brand: [
    { required: true, message: "请选择品牌", trigger: "change" },
  ],

  Discount_Methods_id: [
    { required: true, message: "请选择优惠方式", trigger: "change" },
  ],
  pit_cost: [{ required: true, message: "请输入坑位费", trigger: "blur" },
  { pattern: /^(\d+)(\.\d+)?$/, message: '只能输入数字格式', trigger: 'blur' }],
  live_time: [{ required: true, message: "请选择直播日期", trigger: "change" }],
  commission_rate: [
    { required: true, message: "请输入佣金比例", trigger: "blur" },
    { pattern: /^(\d+)(\.\d+)?$/, message: '只能输入数字格式', trigger: 'blur' }
  ],
  live_broadcast: [
    { required: true, message: "请输入活动名称", trigger: "blur" },
  ],
  pit_production_estimation: [
    { required: true, message: "请输入坑产预估", trigger: "blur" },
    { pattern: /^(\d+)(\.\d+)?$/, message: '只能输入数字格式', trigger: 'blur' }
  ],
  roi: [{ required: true, message: "roi计算错误", trigger: "blur" },
  { pattern: /^(\d+)(\.\d+)?$/, message: 'roi计算错误', trigger: 'blur' }
  ],
});

const platformlist = ref([])  //平台
const promotion_levellist = ref([]) //大促等级
const cooperation_frequencylist = ref([]) //合作频次
const expert_gradelisst = ref([])//达人等级
const discount_methodslist = ref([]) //优惠方式
const brandlist = ref([]) // 品牌
onMounted(() => {
  getoption()
  getmyuser()
  setex()

})

//获取当前用户信息
const getmyuser = () => {
  calculatedata.value.phone = usemyuser().phone
  calculatedata.value.name = usemyuser().name
  calculatedata.value.approval_mode = '达播'
}

const setex = () => {
  nextTick(() => {
    calculatedata.value.dabo_mechanism_info.forEach((value) => {
      table.value.toggleRowExpansion(value);
    })
  });
}

const getoption = async () => {

  store.loading = true
  Promise.all([getplatformfn(), getpromotion_levefn(), getcooperation_frequencyfn(), getexpert_gradelisstfn(), getdiscount_methodslistfn(), getbrandlistfn()]).then((res) => {
    platformlist.value = res[0]
    promotion_levellist.value = res[1]
    cooperation_frequencylist.value = res[2]
    expert_gradelisst.value = res[3]
    discount_methodslist.value = res[4]
    brandlist.value = res[5]
  }).catch(() => {
  }).finally(() => {
    store.loading = false
  })

}


//添加机制
const reprovisionfn = () => {
  if (calculatedata.value.dabo_mechanism_info.length < 10) {
    let obj = {
      id: new Date().getTime(),
      ProductIn: [],
    };

    calculatedata.value.dabo_mechanism_info.push(obj);
  } else {
    ElMessage({
      message: '机制数量不能大于10条',
      type: 'warning',
      offset: 200
    })
  }
}

//删除机制
const delfn = ({ row }) => {
  let index = calculatedata.value.dabo_mechanism_info.findIndex((item) => {
    return item.id == row.id
  })
  calculatedata.value.dabo_mechanism_info.splice(index, 1)
}
//添加商品
const addfn = ({ row }) => {
  let { id } = JSON.parse(JSON.stringify(row))
  let brand = calculatedata.value.brand
  let obj = {
    brand
  }
  Addmodeldom.value.open(id, obj);
}
const addshopcars = (id, value) => {
  let values = JSON.parse(JSON.stringify(value))
  values.forEach((item) => {
    item.goods_qty = 1
    item.goods_grade = '主品'
  })
  let index = calculatedata.value.dabo_mechanism_info.findIndex((item) => item.id == id)
  if (index != -1) {

    calculatedata.value.dabo_mechanism_info[index].ProductIn = [...calculatedata.value.dabo_mechanism_info[index].ProductIn, ...values];

  }


};
//删除商品
const delshopcar = (scopes, scope) => {
  let index = calculatedata.value.dabo_mechanism_info.findIndex((item) => item.id == scope.row.id)
  if (index != -1) {
    let indexs = calculatedata.value.dabo_mechanism_info[index].ProductIn.findIndex((item) => item.goods_no == scopes.row.goods_no)
    calculatedata.value.dabo_mechanism_info[index].ProductIn.splice(indexs, 1)
  }

}
//roi计算
const getroifn = () => {

  if (
    calculatedata.value.pit_cost &&
    calculatedata.value.commission_rate &&
    calculatedata.value.pit_production_estimation
  ) {

    let pit_production_estimation = Number(calculatedata.value.pit_production_estimation)
    let pit_cost = Number(calculatedata.value.pit_cost)
    let commission_rate = Number(calculatedata.value.commission_rate)
    //               入坑产预估   /                       入坑产预估    -  佣金比例   +              佣金比例
    let num = pit_production_estimation / (pit_production_estimation * (commission_rate / 100) + Number(pit_cost));
    let jg = parseFloat(num.toFixed(2));
    calculatedata.value.roi = jg;
  } else {
    calculatedata.value.roi = "";

  }

}
//测算
const calculatefn = () => {

  form.value.validate((valid) => {
    if (valid) {
      if (calculatedata.value.dabo_mechanism_info.length <= 0) {
        ElMessage({
          message: '机制信息不可以为空',
          type: 'warning',
          offset: 200
        })
        return
      }
      let flg = calculatedata.value.dabo_mechanism_info.every((item) => item.mechanism_name.length > 1)
      if (!flg) {
        ElMessage({
          message: '未对机制中的产品做主赠品之分，请检查！',
          type: 'warning',
          offset: 200
        })
        return
      }


      let arr = calculatedata.value.dabo_mechanism_info.map((item) => item.ProductIn)
      let flattenedArr = [].concat(...arr).filter((item) => {
        return item.goods_grade == '主品' || item.goods_grade == '秒杀品'
      })

      let every = flattenedArr.every((item) => item.brand == calculatedata.value.brand)

      if (!every) {
        ElMessage({
          message: '主品和秒杀品必须的品牌必须和上面填写的品牌一致',
          type: 'warning',
          offset: 200
        })
        return
      }
      Calcmodeldom.value.open()
    } else {
    }
  })
}
const handleSelectionChanges = (value) => {
  nextTick(() => {
    table.value.toggleRowExpansion(value);
  });
}
const getmechanism_name = () => {
  if (calculatedata.value.dabo_mechanism_info) {
    for (let i = 0; i < calculatedata.value.dabo_mechanism_info.length; i++) {
      let res = calculatedata.value.dabo_mechanism_info[i].ProductIn.filter(
        (item) => item?.goods_grade == "主品" || item?.goods_grade == "秒杀品"
      );

      if (res.length != 0) {
        const maxItem = res.reduce(
          (max, item) => {
            const product = item.goods_qty * item.retail_price;
            return product > max.product ? { ...item, product } : max;
          },
          { product: 0 }
        );

        if (!maxItem.product == 0) {
          calculatedata.value.dabo_mechanism_info[i].mechanism_name =
            (calculatedata.value.approval_mode == "达播"
              ? calculatedata.value.influencer_name
                ? calculatedata.value.influencer_name
                : ""
              : calculatedata.value.name) +
            "-" +
            (maxItem.goods_name ? maxItem.goods_name : "") +
            "-" +
            (!maxItem.goods_qty ? "" : maxItem.goods_qty);
        } else {
          calculatedata.value.dabo_mechanism_info[i].mechanism_name = "";
        }
      } else {
        calculatedata.value.dabo_mechanism_info[i].mechanism_name = "";
      }
    }
  }



}
//监听数据源做缓存
watch(
  calculatedata,
  (newVal, oldVal) => {
    window.sessionStorage.setItem("calculatedata", JSON.stringify(newVal));
    getroifn()
    //计算机制名称
    getmechanism_name()
  },
  { deep: true }
);
</script>
<style lang="scss" scoped>
.el-form {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-evenly;

  .el-form-item {
    display: flex;
    align-items: center;
  }
}


.table {
  width: 100%;
}

.calcbox {
  text-align: right;
  padding: 30px;
}

/* 适配PC设备的媒体查询 */
@media (min-width: 600px) {
  .back {
    position: absolute;
    right: 50px;
    top: 17px;
  }

  .table {
    width: 100%;
    height: 25vw;
    min-height: 350px;
  }
}

/* 适配移动设备的媒体查询 */
@media (max-width: 600px) {
  .menu {
    padding-top: 1rem;
  }

  .back {
    display: none;
  }

  .table {
    width: 100%;
    height: 450px;
  }
}
</style>