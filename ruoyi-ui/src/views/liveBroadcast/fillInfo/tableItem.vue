<template>
  <div style="margin: 15px 0;margin-bottom: 30px;">
    <el-table :data="tableData" style="width: 100%" height="45vh">
      <el-table-column type="expand">
        <template #default="props">
          <el-table :data="tableData" :border="childBorder">
            <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" center
              :width="item.weith">
              <template #default="scope" v-if="item.props === item.slots">
                <div v-if="item.slots === 'address'" @click.stop>
                  <el-input-number v-model="num" :min="1" />
                </div>
                <el-select v-model="value" class="m-2" placeholder="Select" v-if="item.slots == 'name'">
                  <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
                <div v-if="item.slots == 'date'">{{ (1 * 235).toFixed(2) }}</div>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right">
              <template #default="scope">
                <el-button type="text">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column prop="date" label="Date" />
      <el-table-column label="操作" fixed="right" width="220">
        <template #default="scope">
          <el-button type="text">删除机制</el-button>
          <el-button type="text">添加商品</el-button>
        </template>
      </el-table-column>
    </el-table>


  </div>
</template>

<script setup>
const tableData = defineModel('tableData', { default: [], type: Array })
const tableProps = [
  { props: 'date', label: '货品编号' },
  { props: 'name', label: '货品名称' },
  { props: 'address', label: '品牌', },
  { props: 'date', label: '规格' },
  { props: 'name', label: '价格' },
  { props: 'address', label: '数量', slots: 'address', weith: '200' },
  { props: 'name', label: '产品性质', slots: 'name', weith: '200' },
  { props: 'date', label: '零售总价', slots: 'date', },
]
const num = ref(1)
const value = ref('')

const options = [
  {
    value: 'Option1',
    label: 'Option1',
  },
  {
    value: 'Option2',
    label: 'Option2',
  },
  {
    value: 'Option3',
    label: 'Option3',
  },
  {
    value: 'Option4',
    label: 'Option4',
  },
  {
    value: 'Option5',
    label: 'Option5',
  },
]
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}
</style>
