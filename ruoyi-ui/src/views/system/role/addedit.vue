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
              <div v-for="(item, index) in ruleDetailList" :key="index" class="columnItem">
                <div class="columnItem-div">
                  {{ columnOpen.form.type == 1 ? item.fieldName : columnOpen.form.resourceComment }}
                </div>
                <div style="width: 20%" class="columnItem-div">
                  <el-select v-model="item.operator" class="m-2" placeholder="Select">
                    <el-option v-for="item in operator_role" :key="item.value" :label="item.label"
                      :value="item.value" />
                  </el-select>
                </div>
                <div style="width: 20%" class="columnItem-div">
                  <!-- :disabled="columnOpen.form.type == 0" -->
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
const ruleDetailList = ref([])
const { proxy } = getCurrentInstance();
const { operator_role, logic_role } = proxy.useDict("operator_role", "logic_role");
const emits = defineEmits(["changeRuleType"]);
watch(() => columnOpen.value, async (newVal) => {
  init()
}, { immediate: true, deep: true });

async function init () {
  if (columnOpen.value.form.resourceName) {
    await getColumn({
      tableName: columnOpen.value.form.resourceName,
      type: columnOpen.value.form.type,
      tableComment: columnOpen.value.form.resourceComment
    })
  }
  if (columnOpen.value.isEdit) {
    ruleDetailList.value = columnOpen.value.form.ruleDetailList
  } else {
    ruleDetailList.value = [];
  }
}
function submit () {
  if (ruleDetailList.value.length === 0) {
    ElMessage.error("请填写规则明细");
    return;
  }
  const isEmpty = ruleDetailList.value.every(res => res.operator && res.logic && res.fieldValue);
  if (!isEmpty) {
    ElMessage.error("请填写规则明细");
    return;
  }
  const operatorMap = new Map(operator_role.value.map(item => [item.value, item.label]));
  const logicMap = new Map(logic_role.value.map(item => [item.value, item.label]));
  const subText = ruleDetailList.value.map((detail, idx) => {
    let part = ''
    if (columnOpen.value.form.type == 1) {
      part = `${detail.fieldName}${operatorMap.get(detail.operator) || ''}${detail.fieldValue}`;
    } else {
      part = `${columnOpen.value.form.resourceComment}${operatorMap.get(detail.operator) || ''}${detail.fieldName}`;
    }
    return (idx < ruleDetailList.value.length - 1)
      ? part + (logicMap.get(detail.logic) || '')
      : part;
  }).join('');
  console.log(ruleDetailList.value, subText);
  columnOpen.value.form.ruleDetailList = ruleDetailList.value
  columnOpen.value.form.ruleType = subText
  emits("changeRuleType", subText)
  columnOpen.value.dialogVisible = false;
}
async function getColumn (obj) {
  const { data } = await getColumnList(obj);
  columnList.value = data;
}

function handleClick (item) {
  ruleDetailList.value.push({
    field: item.columnName,
    fieldName: item.columnComment,
    operator: "=",
    fieldValue: columnOpen.value.form.type == 1 ? "" : item.columnName,
    logic: "and",
    tableComment: item.tableComment
  });
}
function delActive (index) {
  ruleDetailList.value.splice(index, 1);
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
