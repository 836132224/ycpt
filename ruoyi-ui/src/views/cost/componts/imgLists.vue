<template>
  <div>
    <div class="imglist" v-loading="loading">
      <div v-for="(picture, index) in fileListFamat" :key="index" class="imgbox">
        <el-image style="width: 146px;height: 146px;border-radius: 10px;" :src="picture.filePath" fit="cover"
          v-if="isImageFile(picture)" @click="handlePictureCardPreview(picture, index)">
        </el-image>
        <img style="width: 146px;height: 146px;border-radius: 10px;" :src="getFileIcon(picture.fileType)" fit="cover"
          v-else @click="handlePreview(picture)" />
        <div class="delimg" @click="handleRemove(index)" v-if="prevType != 'view'">
          <el-icon color="#409EFC" :size="20">
            <CloseBold />
          </el-icon>
        </div>
      </div>
    </div>
    <vueOffice v-model:officePreview="officePreview"></vueOffice>
  </div>
</template>
<script setup>
import { ref, watch, getCurrentInstance, defineModel, onUnmounted } from 'vue';
import vueOffice from "./vueOffice.vue";
import PdfIcon from '@/assets/icons/Pdf.png';
import ExcelIcon from '@/assets/icons/EXCEL.png';
import WordIcon from '@/assets/icons/WORD.png';
import DefaultIcon from '@/assets/icons/file_common.png';
const { proxy } = getCurrentInstance();
const fileList = defineModel('fileList', { type: Array, required: () => { return [] } });
const prevType = defineModel('prevType', { type: String, required: '' });
const fileListFamat = ref([])
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null,
  imageOpen: false,
  currprevImg: []
})
const fileIcons = {
  'application/pdf': PdfIcon,
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ExcelIcon,
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document': WordIcon,
  'default': DefaultIcon
};
const isImageFile = (picture) => {
  return picture?.fileType?.startsWith('image/')
}
const loading = ref(false)
watch(() => fileList.value, async (newVal, oldVal) => {
  if (!newVal) {
    fileListFamat.value = [];
    return;
  }
  loading.value = true
  const mappedItems = await Promise.all(
    newVal.map(async item => ({
      ...item,
      filePath: await proxy.createBlobUrl(item.filePath)
    }))
  ).finally(() => {
    loading.value = false
  })
  if (mappedItems.length > 0) {
    fileListFamat.value = mappedItems;
  }
}, { deep: true, immediate: true })

const getFileIcon = (fileType) => {
  return fileIcons[fileType] || fileIcons.default;
};

async function handlePreview (row) {
  if (row.fileType.includes('sheet')) {
    officePreview.value.fileType = 'excel';
  } else if (row.fileType.includes('document')) {
    officePreview.value.fileType = 'word';
  } else if (row.fileType.includes('pdf')) {
    officePreview.value.fileType = 'pdf';
  } else {
    proxy.$modal.msgError('暂不支持此文件格式预览');
    return
  }
  console.log(row.filePath);
  officePreview.value.open = true;
  officePreview.value.docxFile = row.filePath;
}
async function handlePictureCardPreview (file) {
  console.log(file);
  officePreview.value.imageOpen = true
  officePreview.value.currprevImg = [file.filePath]
}
function handleRemove (index) {
  fileList.value.splice(index, 1);
}
onUnmounted(() => {
  fileListFamat.value.forEach(item => {
    URL.revokeObjectURL(item.filePath);
  });
});
</script>
<style scoped lang="scss">
.imglist {
  display: flex;
  flex-wrap: wrap;
  min-height: 20vh;
}

.imgbox {
  position: relative;
  margin: 10px;

  &:hover {
    .delimg {
      display: block;
    }
  }
}

.delimg {
  display: none;
  position: absolute;
  top: 10px;
  right: 20px;
  cursor: pointer;
  transition: all 0.3s;
}
</style>
