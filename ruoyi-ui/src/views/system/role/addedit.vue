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
            <el-select v-model="logicValue" class="m-2" placeholder="Select" style="width: 240px" @change="changeLogic">
              <el-option v-for="item in logicOption" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
            <div style="height: 60vh; overflow-y: auto;margin: 10px 0;">
              <div v-for="(item, index) in activeList" :key="index" class="columnItem">
                <div class="columnItem-div">{{ item.fieldName }}</div>
                <div style="width: 20%" class="columnItem-div">
                  <el-select v-model="item.operator" class="m-2" placeholder="Select">
                    <el-option v-for="item in operatorOption" :key="item.value" :label="item.label"
                      :value="item.value" />
                  </el-select>
                </div>
                <div style="width: 20%" class="columnItem-div">
                  <el-input v-model="item.fieldValue"></el-input>
                </div>
                <el-link class="columnItem-div" @click="delActive(index)">删除</el-link>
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
import { getColumnList, postRuleList } from "@/api/system/role";
import useAppStore from "@/store/modules/app";
import { Splitpanes, Pane } from "splitpanes";
import "splitpanes/dist/splitpanes.css";
const route = useRoute();
const appStore = useAppStore();
const columnOpen = defineModel("columnOpen", { default: {}, type: Object });
const columnList = ref([]);
const activeList = ref([]);
const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");
const logicValue = ref('1')
const logicOption = ref([
  { label: "并且", value: "1", },
  { label: "或者", value: "2", }
])
const operatorOption = ref([
  { label: "等于", value: "1", },
  { label: "不等于", value: "2", },
  { label: "包含", value: "3", },
  { label: "左包含", value: "4", },
  { label: "右包含", value: "5", },
])

watch(() => columnOpen.value.form, (newVal) => {
  console.log("watch", newVal);
  if (newVal.resourceName) {
    getColumn({ tableName: newVal.resourceName, type: newVal.actionName });
  }
}, { immediate: true, deep: true });


function submit () {

  columnOpen.value.form.ruleDetailList = activeList.value
  //
  console.log(columnOpen.value.form);

  postRuleList(columnOpen.value.form).then(res => {
    console.log(res);
    columnOpen.value.dialogVisible = false;
  })
}
async function getColumn (obj) {
  console.log();
  const { data } = await getColumnList(obj);
  console.log(data);
  columnList.value = data;
}

function handleClick (item) {
  activeList.value.push({
    field: item.columnName,
    fieldName: item.columnComment,
    operator: "1",
    fieldValue: "",
    logic: "1",
  });
}

function changeLogic (val) {
  activeList.value.forEach(element => element.logic = val);
}
function delActive (index) {
  activeList.value.splice(index, 1);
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
