<template>
  <div>
    <div id="container"></div>


    <!-- <div :style="{ position: 'absolute', top: `${showText?.y + 50}px`, left: `${showText?.x + 50}px` }" class="showBox"
      v-show='showText'>
      <div> 负责人： {{ showText?.person?.name }}</div>
      <div> 所属部门： {{ showText?.person?.part }}</div>
    </div> -->
  </div>
</template>
<script setup>
import { onMounted } from "vue";
import LogicFlow from "@logicflow/core";
import "@logicflow/core/lib/style/index.css";
const route = useRoute();
const router = useRouter();
const showText = ref(null)
// 准备数据
const data = ref({
  // 节点
  nodes: [{
    id: '10',
    type: 'rect',
    x: 500,
    y: 100,
    text: '发布成本测算需求',
    label: '/costModule/requirements',
    person: {
      name: '张三',
      part: '技术部'
    }
  },
  {
    id: '21',
    type: 'rect',
    x: 200,
    y: 300,
    text: '确认配方',
    label: '/costModule/formula'
  },
  {
    id: '22',
    type: 'rect',
    x: 400,
    y: 300,
    text: '内包材报价',
    label: '/costModule/inquotation'
  },
  {
    id: '23',
    type: 'rect',
    x: 600,
    y: 300,
    text: '外包材报价',
    label: '/costModule/outquotation'
  },
  {
    id: '24',
    type: 'rect',
    x: 800,
    y: 300,
    text: '生产工时上报',
    label: '/costModule/workhourreport'
  },
  {
    id: '30',
    type: 'rect',
    x: 500,
    y: 500,
    text: '财务测算成本并反馈',
    label: '/costModule/costEstimation'
  }],
  // 边
  edges: [
    {
      type: 'bezier',
      sourceNodeId: '10',
      targetNodeId: '21',
    },
    {
      type: 'bezier',
      sourceNodeId: '10',
      targetNodeId: '22',
    },
    {
      type: 'bezier',
      sourceNodeId: '10',
      targetNodeId: '23',
    },
    {
      type: 'bezier',
      sourceNodeId: '10',
      targetNodeId: '24',
    },
    {
      type: 'bezier',
      sourceNodeId: '21',
      targetNodeId: '30',
    },
    {
      type: 'bezier',
      sourceNodeId: '22',
      targetNodeId: '30',
    },
    {
      type: 'bezier',
      sourceNodeId: '23',
      targetNodeId: '30',
    },
    {
      type: 'bezier',
      sourceNodeId: '24',
      targetNodeId: '30',
      radius: 20,
    },
  ],
})
const lf = ref(null)
// 渲染画布
onMounted(() => {
  console.log('mounted');
  lf.value = new LogicFlow({
    container: document.querySelector('#container'),
    grid: false,
    stopZoomGraph: true, // 禁止缩放
    stopScrollGraph: true, // 禁止鼠标滚动移动画布
    isSilentMode: true,
    width: '100%',
    height: 600,
    nodeTextDraggable: false
  });
  lf.value.render(data.value);
  initEvent(lf.value);
  lf.value.translateCenter();
});
const initEvent = (lf) => {
  lf?.on("node:click", (res) => {
    const routerPath = data.value.nodes.find(nodes => nodes.id === res.data?.id).label
    router.push(routerPath)
  });
  lf?.on("node:mouseenter", (events) => {
    console.log(events);
    showText.value = data.value.nodes.find(nodes => nodes.id === events.data?.id)
    console.log(showText.value);

  });

  lf?.on("node:mouseleave", (events) => {
    console.log(events);
    showText.value = null
  });
};


</script>
<style scoped lang="scss">
.showBox {
  width: 200px;
  height: 100px;
  background: #f0c0c03b;
  padding: 10px;
  box-sizing: border-box;
  border-radius: 10px;
}
</style>
