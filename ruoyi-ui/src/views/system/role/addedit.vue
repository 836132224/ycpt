<template>
  <!-- 授权用户 -->
  <el-dialog title="规则明细设定" v-model="columnOpen.dialogVisible" width="70%" top="5vh" append-to-body draggable
    destroy-on-close>
    <el-row :gutter="20">
      <splitpanes :horizontal="appStore.device === 'mobile'" class="default-theme">
        <pane size="20">
          <el-col style="height: 70vh; overflow-y: auto">
            <div class="leftbox" v-for="item in columnList" :key="item.columnName" @click="handleClick(item)">
              <div class="leftList">
                {{ item.columnName }} {{ item.columnComment }}
              </div>
              <div class="iconLeft">
                <el-icon size="20">
                  <CirclePlus />
                </el-icon>
              </div>
            </div>
          </el-col>
        </pane>
        <pane size="75">
          <el-col>
            <div style="height: 60vh; overflow-y: auto;margin: 10px 0;">
              <div v-for="(item, index) in columnOpen.form.ruleDetailList" :key="index" class="columnItem">
                <div class="columnItem-div">{{ columnOpen.form.type == 1 ? item.fieldName : item.tableComment }}</div>
                <div style="width: 20%" class="columnItem-div">
                  <el-select v-model="item.operator" class="m-2" placeholder="Select">
                    <el-option v-for="item in operator_role" :key="item.value" :label="item.label"
                      :value="item.value" />
                  </el-select>
                </div>
                <div style="width: 20%" class="columnItem-div">
                  <el-input v-model="item.fieldValue"></el-input>
                </div>
                <div style="width: 20%" class="columnItem-div">
                  <el-select v-model="item.logic" class="m-2" placeholder="Select">
                    <el-option v-for="item in logic_role" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </div>
                <el-link class="columnItem-div" type="primary" @click="delActive(index)">删除</el-link>
              </div>
            </div>

          </el-col>
        </pane>
      </splitpanes>
    </el-row>

    <template #footer>

      <div class="dialog-footer">
        <el-button type="primary" @click="submit">确 定</el-button>
        <el-button @click="columnOpen.dialogVisible = false">取 消</el-button>
      </div>
    </template>

  </el-dialog>
</template>

<script setup name="SelectUser">
import { getColumnList } from "@/api/system/role";
import useAppStore from "@/store/modules/app";
import { Splitpanes, Pane } from "splitpanes";
import { ElMessage } from 'element-plus'
import "splitpanes/dist/splitpanes.css";
const route = useRoute();
const appStore = useAppStore();
const columnOpen = defineModel("columnOpen", { default: {}, type: Object });
const columnList = ref([]);
const activeList = ref([]);
const { proxy } = getCurrentInstance();
const { operator_role, logic_role } = proxy.useDict("operator_role", "logic_role");
const emits = defineEmits(["changeRuleType"]);

watch(() => columnOpen.value.form, (newVal) => {
  if (newVal.resourceName) {
    getColumn({ tableName: newVal.resourceName, type: newVal.type, tableComment: newVal.resourceComment });
  }
}, { immediate: true, deep: true });

function submit () {
  if (columnOpen.value.form.ruleDetailList.length === 0) {
    ElMessage.error("请填写规则明细");
    return;
  }
  const isEmpty = columnOpen.value.form.ruleDetailList.every(res => res.operator && res.logic && res.fieldValue);
  if (!isEmpty) {
    ElMessage.error("请填写规则明细");
    return;
  }
  activeList.value = columnOpen.value.form.ruleDetailList
  const subText = activeList.value.reduce((pre, cur, index, array) => {
    let part = `${cur.fieldName}${operator_role.value.find(res => res.value == cur.operator).label}${cur.fieldValue}`;
    if (index < array.length - 1) {
      part += `${logic_role.value.find(res => res.value == cur.logic).label}`;
    }
    return pre + part;
  }, '')

  if (columnOpen.value.form.roleOption.length >= 4) {
    columnOpen.value.form.roleOption.forEach(res => {
      if (res.value === "4") res.label = subText
    })
  } else {
    columnOpen.value.form.roleOption.unshift({
      value: '4',
      label: subText
    })
  }
  columnOpen.value.form.roleOption.forEach(res => {
    if (res.value === "3") res.label = "修改规则"
  })
  columnOpen.value.form.ruleType = '4'
  emits("changeRuleType", subText)
  columnOpen.value.dialogVisible = false;
}
async function getColumn (obj) {
  const { data } = await getColumnList(obj);
  columnList.value = data;
}

function handleClick (item) {
  columnOpen.value?.form?.ruleDetailList.push({
    field: item.columnName,
    fieldName: item.columnComment,
    operator: "=",
    fieldValue: "",
    logic: "1",
    tableComment: item.tableComment
  });
}

// function changeLogic (val) {
//   activeList.value.forEach(element => element.logic = val);
// }
function delActive (index) {
  columnOpen.value.form.ruleDetailList.splice(index, 1);
}
</script>

<style lang="scss" scoped>
.leftbox {
  display: flex;
  align-items: center;
  max-width: 20vw;
  margin-bottom: 10px;
  cursor: pointer;
}

.leftList {
  padding: 5px 15px;
  border-radius: 10px;
  margin-right: 10px;
  caret-color: transparent;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.iconLeft {
  opacity: 0;
}

.leftList {
  transition: all 0.3s ease;
  position: relative;
}

.leftbox:hover .leftList {
  background-color: rgba(109, 206, 240, 0.8);
  transform: translateX(5px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.leftbox:hover .iconLeft {
  opacity: 1;
  animation: fadeInSlide 0.4s ease forwards;
  /* 添加动画效果 */
}

/* 新增图标动画 */
@keyframes fadeInSlide {
  0% {
    opacity: 0;
    transform: translateX(-10px);
  }

  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

.columnItem {
  width: 100%;
  display: flex;
  align-items: center;
  margin: 10px 0;

  &-div {
    margin-right: 20px;

    &:nth-child(1) {
      width: 20%;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
}
</style>
