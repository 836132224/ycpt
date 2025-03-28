<template>
  <div>
    <el-dialog v-model="dialogVisible" title="详情" width="80%" draggable destroy-on-close>

      <el-table :data="tableData" style="width: 100%" height="40vh">
        <el-table-column type="expand">
          <template #default="props">

            <el-table :data="tableData" :border="true">
              <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps">
                <template #default="scope" v-if="item.props == item.slots">测试 </template>
              </el-table-column>
            </el-table>

          </template>
        </el-table-column>
        <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps">
          <template #default="scope" v-if="item.props == item.slots">{{ scope.row.name }} </template>
        </el-table-column>


      </el-table>

      <template #footer>
        <span class="dialog-footer">
          <el-button plain icon="Close" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" icon="Check" @click="dialogVisible = false">
            复用
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
const dialogVisible = defineModel('dialogVisible', { default: false, type: Boolean })
const tableData = ref([
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' },


]);
const tableProps = [
  { props: 'date', label: '日期' },
  { props: 'name', label: '姓名' },
  { props: 'address', label: '地址', slots: 'address' }
]
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}
</style>
