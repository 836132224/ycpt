<template>
  <div>
    <el-drawer v-model="calculation" :title="title" direction="rtl" size="60%">
      <div style="max-height: 60vh;overflow-y: scroll;margin-bottom: 20px;">
        <div class="shopbox" v-for="item in 8">
          <el-form :model="form" :rules="rules" ref="userRef" label-width="96px">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-form-item label="机制名称" prop="nickName" style="width: 100%;">
                  急急急斤斤计较
                  <!-- <el-input v-model="form.nickName" placeholder="请输入用户昵称" maxlength="30" /> -->
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="页面标价" prop="deptId">
                  <el-input v-model="form.nickName" placeholder="请输入用户昵称" maxlength="30" />
                </el-form-item>
              </el-col>

              <el-col :span="6">
                <el-form-item label="机制有效期" prop="phonenumber">
                  <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="机制开始时期" prop="email">
                  <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50" />
                </el-form-item>
              </el-col>


              <el-col :span="6">
                <el-form-item label="活动详情" prop="userName">
                  <el-button>查看</el-button>
                </el-form-item>
              </el-col>

              <el-row>
                <el-col :span="6">
                  <el-form-item label="跨店满减">

                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="优惠券">
                    <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="红包">
                    <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="88vip">
                    <el-input v-model="form.remark" placeholder="请输入内容"></el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="购物金">

                  </el-form-item>
                </el-col>
              </el-row>
              <el-col :span="6">
                <el-form-item label="零售总价" prop="password">
                  5555
                </el-form-item>
              </el-col>

              <el-col :span="6">
                <el-form-item label="套装折扣率">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>

              <el-col :span="6">
                <el-form-item label="顾客最低到手价">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>

              <el-col :span="6">
                <el-form-item label="直播价税后收入">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="最低价税后收入">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="直播价最终评定结果">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="最低价最终评定结果">
                  少时诵诗书地方撒发生的打法
                </el-form-item>
              </el-col>

            </el-row>
          </el-form>


        </div>
      </div>
      <div style="float: right;">
        <el-button type="primary" plain icon="Tickets">保存</el-button>
        <el-button type="primary" plain icon="Tickets">提交审批</el-button>
        <el-button type="primary" plain icon="Tickets">测算</el-button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
const calculation = defineModel('calculation', { default: false, type: Boolean })
const title = '达播测算'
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
    userName: [{ required: true, message: "用户名称不能为空", trigger: "blur" }, { min: 2, max: 20, message: "用户名称长度必须介于 2 和 20 之间", trigger: "blur" }],
    nickName: [{ required: true, message: "用户昵称不能为空", trigger: "blur" }],
    password: [{ required: true, message: "用户密码不能为空", trigger: "blur" }, { min: 5, max: 20, message: "用户密码长度必须介于 5 和 20 之间", trigger: "blur" }, { pattern: /^[^<>"'|\\]+$/, message: "不能包含非法字符：< > \" ' \\\ |", trigger: "blur" }],
    email: [{ type: "email", message: "请输入正确的邮箱地址", trigger: ["blur", "change"] }],
    phonenumber: [{ pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/, message: "请输入正确的手机号码", trigger: "blur" }]
  }
});
const { form, rules } = toRefs(data);
</script>

<style scoped lang="scss">
.shopbox {
  // width: 100%;
  // height: 200px;
  background-color: aquamarine;
  margin: 15px 0;
}
</style>
