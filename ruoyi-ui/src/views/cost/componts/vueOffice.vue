<template>
  <div>
    <el-dialog v-model="officePreview.open" title="文件预览" width="80%" :before-close="handleClose" append-to-body
      draggable destroy-on-close>
      <vue-office-docx :src="officePreview.docxFile" v-if="officePreview.fileType === 'word'" style="height: 80vh;"
        @rendered="renderedHandler" @error="handleError" />
      <vue-office-excel :src="officePreview.docxFile" v-else-if="officePreview.fileType === 'excel'"
        style="height: 80vh;" @rendered="renderedHandler" @error="handleError" />
      <vue-office-pdf :src="officePreview.docxFile" v-else-if="officePreview.fileType === 'pdf'" style="height: 80vh;"
        @rendered="renderedHandler" @error="handleError" />
    </el-dialog>
    <el-image-viewer :url-list="officePreview.currprevImg" :initial-index="0" v-if="officePreview.imageOpen"
      @close="closeImageView"></el-image-viewer>
  </div>
</template>
<script setup>
import VueOfficeDocx from '@vue-office/docx'
import VueOfficeExcel from '@vue-office/excel'
import VueOfficePdf from '@vue-office/pdf'
import '@vue-office/docx/lib/index.css'
import '@vue-office/excel/lib/index.css'
const { proxy } = getCurrentInstance();
const officePreview = defineModel('officePreview', { default: {}, type: Object })
function handleClose () {
  officePreview.value.open = false
}
function closeImageView () {
  officePreview.value.imageOpen = false
}
function renderedHandler () {
  console.log("渲染完成")
}
function handleError (err) {
  console.log(err, 'ss');
}
</script>
<style></style>
