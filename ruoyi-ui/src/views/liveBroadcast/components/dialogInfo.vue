<template>
  <div>
    <el-dialog v-model="dialogVisible" title="详情" width="80%" draggable destroy-on-close>
      <el-table :data="tableData" style="width: 100%" height="40vh">
        <el-table-column type="expand">
          <template #default="props">
            <el-table :data="tableData" :border="true">
              <el-table-column :prop="item.props" :label="item.label" v-for="item in tableItems" show-overflow-tooltip>
                <template #default="scope" v-if="item.props == item.slots">测试 </template>
              </el-table-column>
            </el-table>
          </template>
        </el-table-column>
        <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" show-overflow-tooltip>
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
  { props: 'date', label: '机制名称' },
  { props: 'name', label: '零售总价' },
  { props: 'address', label: '页面标价', slots: 'address' },
  { props: 'address', label: '机制直播价', slots: 'address' },
  { props: 'address', label: '活动详情', slots: 'address' },
  { props: 'address', label: '顾客最低到手价', slots: 'address' },
  { props: 'address', label: '套装折扣率', slots: 'address' },
  { props: 'address', label: '机制有效期', slots: 'address' },
  { props: 'address', label: '直播价税后收入', slots: 'address' },
  { props: 'address', label: '最低价税后收入', slots: 'address' },
  { props: 'address', label: '直播价最终评定结果', slots: 'address' },
  { props: 'address', label: '最低价最终评定结果', slots: 'address' },
  { props: 'address', label: '市场均价', slots: 'address' },
  { props: 'address', label: '平均均价', slots: 'address' },
]
const tableItems = [
  { props: 'date', label: '货品编号' },
  { props: 'address', label: '货品名称', slots: 'address' },
  { props: 'address', label: '规格', slots: 'address' },
  { props: 'address', label: '价格', slots: 'address' },
  { props: 'address', label: '数量', slots: 'address' },
  { props: 'address', label: '产品性质', slots: 'address' },
  { props: 'address', label: '零售总价', slots: 'address' },
]
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}
</style>
