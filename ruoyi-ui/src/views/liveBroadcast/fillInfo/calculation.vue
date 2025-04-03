<template>
  <div>
    <el-drawer v-model="calculation.dialogVisible" :title="title" direction="rtl" size="60%" destroy-on-close>
      <div class="drawerBox">
        <div style="min-height: 60vh;margin-bottom: 20px;width: 100%;">
          <el-form :model="formData" :rules="rules" ref="userRef" label-width="96px">
            <div class="shopbox" v-for="(item, index) in formData.list">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-form-item label="机制名称" prop="nickName" style="width: 100%;">
                    急急急斤斤计较
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="页面标价" prop="deptId">
                    <el-input v-model="item.deptId" maxlength="30" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="机制直播价" prop="deptId">
                    <el-input v-model="item.deptId" maxlength="30" />
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="机制有效期" prop="emailq">
                    <el-radio-group v-model="item.emailq" class="ml-4">
                      <el-radio value="1">永久</el-radio>
                      <el-radio value="2">选择日期</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="机制开始时期" prop="phone" v-if="item.emailq != 2">
                    <el-date-picker v-model="item.phone" type="date" placeholder="机制有效期" />
                  </el-form-item>
                  <el-form-item label="机制(开始|结束)" prop="phone" v-if="item.emailq == 2">
                    <el-date-picker v-model="item.phone" type="daterange" range-separator="To" start-placeholder="开始时期"
                      end-placeholder="结束时期" />
                  </el-form-item>
                </el-col>


                <el-col :span="6">
                  <el-form-item label="活动详情" prop="userName">
                    <el-button @click="handleView(item, index)">查看</el-button>
                  </el-form-item>
                </el-col>
                <div v-if="item.isClick">
                  <el-row :gutter="20">
                    <el-col :span="6">
                      <el-form-item label="跨店满减">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">满：<el-input
                              v-model.trim="item.email" maxlength="50" /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">减：<el-input
                              v-model.trim="item.email" maxlength="50" /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="优惠券">
                        <el-input v-model="item.email" maxlength="50"
                          :formatter="(value) => `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')">
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="红包">
                        <el-input v-model="item.email" maxlength="50"
                          :formatter="(value) => `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')">
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="88vip">
                        <el-radio-group v-model="item.is88" class="ml-4">
                          <el-radio value="1">是</el-radio>
                          <el-radio value="2">否</el-radio>
                        </el-radio-group>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="购物金">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">充： <el-input
                              v-model="item.email" maxlength="50" /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">得： <el-input
                              v-model="item.email" maxlength="50" /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>
                <el-col :span="6">
                  <el-form-item label="零售总价" prop="password">
                    5555
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="套装折扣率">
                    少时
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="顾客最低到手价">
                    少时诵诗
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="直播价税后收入">
                    少时诵诗书
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="最低价税后收入">
                    少时诵诗
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="直播价最终评定结果">
                    少时诵诗书
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="最低价最终评定结果">
                    少时诵诗书
                  </el-form-item>
                </el-col>

              </el-row>
            </div>
            <el-form-item>
              <div class="footerBtn">
                <el-button type="primary" plain icon="Tickets" @click="handleSave(1)">保存</el-button>
                <el-button type="primary" plain icon="Tickets" :disabled="isReport"
                  @click="handleSave(3)">提交审批</el-button>
                <el-button type="primary" plain icon="Tickets" @click="handleSave(2)">测算</el-button>
              </div>
            </el-form-item>

          </el-form>

        </div>

      </div>
    </el-drawer>
  </div>
</template>

<script setup>
const { proxy } = getCurrentInstance()
const calculation = defineModel('calculation', { default: {}, type: Object })
const title = '达播测算'
const formData = ref({
  list: [{ isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }, { isClick: false }]
})
const isReport = ref(true)
const data = reactive({
  form: {
    userId: undefined, // 用户ID
    deptId: undefined, // 部门ID
    nickName: undefined, // 用户昵称
    userName: undefined, // 用户名称,
    email: undefined, // 用户名称,
    phonenumber: undefined, // 手机号码,
    password: undefined, // 用户密码,
  },
  rules: {
    deptId: [{ required: true, message: "请输入部门ID", trigger: "blur" }],
    phone: [{ required: true, message: "请输入邮箱", trigger: "blur" }],
  }
});
const { form, rules } = toRefs(data);

function handleView (item, index) {
  formData.value.list[index].isClick = !formData.value.list[index].isClick
}
function handleSave (type) {
  try {
    proxy.$refs.userRef.validate(valid => {
      if (valid) {
        // updateUserProfile(form.value).then(response => {
        //   proxy.$modal.msgSuccess("修改成功");
        //   props.user.phonenumber = form.value.phonenumber;
        //   props.user.email = form.value.email;
        // });
        isReport.value = false
      }
    });
  } catch (error) {
    console.log(error);
  }
}
</script>

<style scoped lang="scss">
.drawerBox {
  position: relative;
  height: 90vh;
  overflow-y: auto;
  padding-bottom: 50px;

  .footerBtn {
    position: fixed;
    bottom: 20px;
    right: 40px;
  }
}

.shopbox {
  margin: 20px;
  padding: 20px;
  background-color: #f9f9f9;
}
</style>
