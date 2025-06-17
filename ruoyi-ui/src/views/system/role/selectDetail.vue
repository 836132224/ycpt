<template>
  <div class="app-container">
    <el-row :gutter="20">
      <splitpanes :horizontal="appStore.device === 'mobile'" class="default-theme">
        <pane size="20">
          <el-col style="display: flex;flex-direction: column;height: 80vh;overflow-y: auto;">
            <el-form :model="form" label-width="80px" style="flex: 1;">
              <el-form-item label="角色名称">
                <el-input v-model="form.roleName" :disabled="true" />
              </el-form-item>
              <el-form-item label="权限字符">
                <el-input v-model="form.roleKey" :disabled="true" />
              </el-form-item>
              <el-form-item label="权限范围">
                <el-select v-model="form.dataScope" @change="dataScopeSelectChange">
                  <el-option v-for="item in dataScopeOptions" :key="item.value" :label="item.label"
                    :value="item.value"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="数据权限" v-show="form.dataScope == '2'">
                <el-checkbox v-model="deptExpand" @change="handleCheckedTreeExpand($event, 'dept')">展开/折叠</el-checkbox>
                <el-checkbox v-model="deptNodeAll"
                  @change="handleCheckedTreeNodeAll($event, 'dept')">全选/全不选</el-checkbox>
                <el-checkbox v-model="form.deptCheckStrictly"
                  @change="handleCheckedTreeConnect($event, 'dept')">父子联动</el-checkbox>
                <el-tree class="tree-border" :data="deptOptions" show-checkbox default-expand-all ref="deptRef"
                  node-key="id" :check-strictly="!form.deptCheckStrictly" empty-text="加载中，请稍候"
                  :props="{ label: 'label', children: 'children' }" style="height: 48vh;overflow: auto;"></el-tree>
              </el-form-item>
            </el-form>
            <div style="display: flex;align-items: center;justify-content: flex-end;">
              <el-button type="primary" @click="submitDataScope">确 定</el-button>
              <el-button @click="cancelDataScope">取 消</el-button>
            </div>
          </el-col>
        </pane>
        <pane size="75">
          <el-col>
            <el-row :gutter="10" class="mb8">
              <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="openSelectUser">添加权限</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button type="warning" plain icon="Close" @click="handleClose">关闭</el-button>
              </el-col>
            </el-row>
            <el-table v-loading="loading" :data="roleList">
              <el-table-column label="实体名称" prop="resourceComment" :show-overflow-tooltip="true" align="center" />
              <el-table-column label="权限类型" prop="actionName" :show-overflow-tooltip="true" align="center">
                <template #default="scope">
                  <dict-tag :options="role_type" :value="scope.row.actionName" />
                </template>
              </el-table-column>
              <el-table-column label="授权规则" prop="ruleType" align="center">
                <template #default="scope">
                  <el-select v-model="scope.row.ruleType">
                    <el-option v-for="dict in roleScopeOptions" :key="dict.value" :label="dict.label"
                      :value="dict.value" @click="changeColumnList(scope.row.ruleType, scope.row)" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                  <el-button link type="primary" icon="CircleClose"
                    @click="cancelAuthUser(scope.row, scope.index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize" @pagination="getList" />
          </el-col>
        </pane>
      </splitpanes>
    </el-row>


    <el-dialog title="新增权限规则" v-model="openDataScope" width="500px" append-to-body draggable destroy-on-close>
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="实体名称" required>
          <el-select v-model="roleForm.resourceName" @change="changeResourceName">
            <el-option v-for="item in columnList" :key="item.tableName" :label="item.tableComment"
              :value="item.tableName"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="权限类型" required>
          <el-select v-model="roleForm.actionName">
            <el-option v-for="dict in role_type" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitBtn">确 定</el-button>
          <el-button @click="cancelBtn">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <addedit v-model:columnOpen="columnOpen" />
  </div>
</template>

<script setup>
import addedit from './addedit'
import { getRole, deptTreeSelect, dataScope, getTableNameList, postRuleList } from "@/api/system/role";
import useAppStore from '@/store/modules/app'
import { Splitpanes, Pane } from "splitpanes"
import "splitpanes/dist/splitpanes.css"
const route = useRoute();
const appStore = useAppStore()
const { proxy } = getCurrentInstance();
const { role_type } = proxy.useDict("role_type");

const roleList = ref([]);
const loading = ref(false);
const showSearch = ref(true);
const multiple = ref(true);
const total = ref(0);
const userIds = ref([]);
const deptExpand = ref(true);
const deptNodeAll = ref(true);
const deptOptions = ref([]);
const deptRef = ref(null);
const title = ref('')
const openDataScope = ref(false);
const columnOpen = ref({
  dialogVisible: false,
  form: {},
})
const form = ref({
  roleName: undefined,
  roleKey: undefined,
  dataScope: undefined,
  deptCheckStrictly: undefined,
  deptIds: undefined,
});
const roleForm = ref({})
const columnList = ref([])
/** 数据范围选项*/
const dataScopeOptions = ref([
  { value: "1", label: "全部数据权限" },
  { value: "2", label: "自定数据权限" },
  { value: "3", label: "本部门数据权限" },
  { value: "4", label: "本部门及以下数据权限" },
  { value: "5", label: "仅本人数据权限" }
]);
const roleScopeOptions = ref([
  { value: "1", label: "全部有权" },
  { value: "2", label: "全部无权" },
  { value: "3", label: "新增规则" },
]);
const dataScopeLabel = computed(() => {
  return dataScopeOptions.value.find(res => res.value == form.value.dataScope)?.label
});
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleId: route.params.roleId,
  userName: undefined,
  phonenumber: undefined,
});

/** 根据角色ID查询部门树结构 */
function getDeptTree (roleId) {
  return deptTreeSelect(roleId).then(response => {
    deptOptions.value = response.depts;
    return response;
  });
}
/** 选择角色权限范围触发 */
function dataScopeSelectChange (value) {
  if (value !== "2") {
    deptRef.value.setCheckedKeys([]);
  }
}
/** 树权限（展开/折叠）*/
function handleCheckedTreeExpand (value, type) {
  if (type == "dept") {
    let treeList = deptOptions.value;
    for (let i = 0; i < treeList.length; i++) {
      deptRef.value.store.nodesMap[treeList[i].id].expanded = value;
    }
  }
}

/** 树权限（全选/全不选） */
function handleCheckedTreeNodeAll (value, type) {
  if (type == "dept") {
    deptRef.value.setCheckedNodes(value ? deptOptions.value : []);
  }
}

/** 树权限（父子联动） */
function handleCheckedTreeConnect (value, type) {
  if (type == "dept") {
    form.value.deptCheckStrictly = value ? true : false;
  }
}
/** 分配数据权限操作 */
function handleDataScope (row) {
  reset();
  const deptTreeSelect = getDeptTree(route.params.roleId);
  getRole(route.params.roleId).then(response => {
    form.value = response.data;
    nextTick(() => {
      deptTreeSelect.then(res => {
        nextTick(() => {
          if (deptRef.value) {
            deptRef.value.setCheckedKeys(res.checkedKeys);
          }
        });
      });
    });
  });
}
/** 提交按钮（数据权限） */
function submitDataScope () {
  if (form.value.roleId != undefined) {
    form.value.deptIds = getDeptAllCheckedKeys();
    dataScope(form.value).then(response => {
      proxy.$modal.msgSuccess("修改成功");
      openDataScope.value = false;
    });
  }
}

/** 所有部门节点数据 */
function getDeptAllCheckedKeys () {
  // 目前被选中的部门节点
  let checkedKeys = deptRef.value.getCheckedKeys();
  // 半选中的部门节点
  let halfCheckedKeys = deptRef.value.getHalfCheckedKeys();
  checkedKeys.unshift.apply(checkedKeys, halfCheckedKeys);
  return checkedKeys;
}
/** 取消按钮（数据权限）*/
function cancelDataScope () {
  openDataScope.value = false;
  reset();
}
function changeDataScope () {
  openDataScope.value = true
  title.value = '数据权限'
  handleDataScope(form.value)
}
/** 重置新增的表单以及其他数据  */
function reset () {
  deptExpand.value = true;
  deptNodeAll.value = false;
  form.value = {
    roleId: undefined,
    roleName: undefined,
    roleKey: undefined,
    roleSort: 0,
    status: "0",
    menuIds: [],
    deptIds: [],
    menuCheckStrictly: true,
    deptCheckStrictly: true,
    remark: undefined
  };
  proxy.resetForm("roleRef");
}
function openSelectUser () {
  openDataScope.value = true
}
function handleClose () {
  const obj = { path: "/system/role" };
  proxy.$tab.closeOpenPage(obj);
}
async function getList () {
  const { data } = await getTableNameList()
  columnList.value = data
}

function submitBtn () {
  roleList.value.push({
    roleId: route.params.roleId,
    resourceName: roleForm.value.resourceName,
    resourceComment: roleForm.value.resourceComment,
    actionName: roleForm.value.actionName,
    ruleType: roleForm.value.ruleType,
  })
  openDataScope.value = false
  roleForm.value = {}
}
function changeResourceName (val) {
  const obj = columnList.value.find(res => res.tableName == val)
  roleForm.value.resourceName = obj.tableName
  roleForm.value.resourceComment = obj.tableComment
}
function cancelAuthUser (row, index) {
  roleList.value.splice(index, 1)
}

function cancelBtn () {
  roleList.value = []
}
function changeColumnList (val, row) {
  if (val === '3') {
    columnOpen.value = {
      dialogVisible: true,
      form: row,
    }
  }
}


handleDataScope()
getList()
</script>
