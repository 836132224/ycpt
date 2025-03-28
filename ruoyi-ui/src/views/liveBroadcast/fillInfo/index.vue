<template>
  <div>
    <el-form :model="form" :rules="rules" ref="userRef" label-width="96px">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="手机号" prop="nickName" style="width: 100%;">
            <el-input v-model="form.nickName" placeholder="请输入用户昵称" maxlength="30" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="填报人" prop="deptId">
            <el-tree-select v-model="form.deptId" :data="enabledDeptOptions"
              :props="{ value: 'id', label: 'label', children: 'children' }" value-key="id" placeholder="请选择归属部门"
              check-strictly />
          </el-form-item>
        </el-col>

        <el-col :span="6">
          <el-form-item label="平台" prop="phonenumber">
            <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="大促等级" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50" />
          </el-form-item>
        </el-col>


        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="达人名称" prop="userName">
            <el-input v-model="form.userName" placeholder="请输入用户名称" maxlength="30" />
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="达人等级" prop="password">
            <el-input v-model="form.password" placeholder="请输入用户密码" type="password" maxlength="20" show-password />
          </el-form-item>
        </el-col>

        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="合作频次">
            <el-select v-model="form.sex" placeholder="请选择">
              <el-option v-for="dict in sys_user_sex" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :span="6">
          <el-form-item label="优惠方式">
            <el-radio-group v-model="form.status">
              <el-radio v-for="dict in sys_normal_disable" :key="dict.value" :value="dict.value">{{ dict.label
              }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>

        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="坑位费">
            <el-select v-model="form.postIds" multiple placeholder="请选择">
              <el-option v-for="item in postOptions" :key="item.postId" :label="item.postName" :value="item.postId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="直播时间">
            <el-select v-model="form.roleIds" multiple placeholder="请选择">
              <el-option v-for="item in roleOptions" :key="item.roleId" :label="item.roleName" :value="item.roleId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="佣金比例(%)">
            <el-select v-model="form.postIds" multiple placeholder="请选择">
              <el-option v-for="item in postOptions" :key="item.postId" :label="item.postName" :value="item.postId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="直播间名称">
            <el-select v-model="form.roleIds" multiple placeholder="请选择">
              <el-option v-for="item in roleOptions" :key="item.roleId" :label="item.roleName" :value="item.roleId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="坑产预估">
            <el-select v-model="form.postIds" multiple placeholder="请选择">
              <el-option v-for="item in postOptions" :key="item.postId" :label="item.postName" :value="item.postId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="route.meta.title == '达播'">
          <el-form-item label="Roi">
            <el-select v-model="form.roleIds" multiple placeholder="请选择">
              <el-option v-for="item in roleOptions" :key="item.roleId" :label="item.roleName" :value="item.roleId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="品牌">
            <el-select v-model="form.roleIds" multiple placeholder="请选择">
              <el-option v-for="item in roleOptions" :key="item.roleId" :label="item.roleName" :value="item.roleId"
                :disabled="item.status == 1"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <el-cow>
      <el-button type="primary" plain icon="Plus" @click="onAddItem">添加机制</el-button>
    </el-cow>
    <tableItem v-model:tableData="tableData"></tableItem>
    <div style="float: right;">
      <el-button type="primary" plain icon="Tickets" @click="toCalculation">测算
      </el-button>
    </div>
    <calculationDialog v-model:calculation="calculation"></calculationDialog>
  </div>
</template>

<script setup>
import dayjs from 'dayjs'
import tableItem from "./tableItem.vue";
import calculationDialog from "./calculation.vue";

const route = useRoute()
const router = useRouter()
const calculation = ref(false)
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
const now = new Date()
const tableData = ref([
  {
    date: '2016-05-03',
    name: 'Tom',
    address: 'No. 189, Grove St, Los Angeles',
  },
  {
    date: '2016-05-02',
    name: 'Tom',
    address: 'No. 189, Grove St, Los Angeles',
  },
  {
    date: '2016-05-04',
    name: 'Tom',
    address: 'No. 189, Grove St, Los Angeles',
  },
  {
    date: '2016-05-01',
    name: 'Tom',
    address: 'No. 189, Grove St, Los Angeles',
  },
])
const { form, rules } = toRefs(data);
const onAddItem = () => {
  now.setDate(now.getDate() + 1)
  tableData.value.push({
    date: dayjs(now).format('YYYY-MM-DD'),
    name: 'Tom',
    state: 'California',
    city: 'Los Angeles',
    address: 'No. 189, Grove St, Los Angeles',
    zip: 'CA 90036',
  })
}
const toCalculation = () => { calculation.value = true }
</script>

<style scoped lang="scss"></style>
