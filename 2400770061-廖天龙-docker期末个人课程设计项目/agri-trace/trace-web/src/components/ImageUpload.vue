<template>
  <div class="image-upload">
    <el-upload
      v-model:file-list="fileList"
      list-type="picture-card"
      :limit="limit"
      :http-request="handleUpload"
      :on-remove="handleRemove"
      :on-preview="handlePreview"
      accept="image/*"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>

    <el-dialog v-model="previewVisible" width="640px" append-to-body>
      <img :src="previewUrl" alt="预览" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script>
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { uploadFile } from '@/api/file'

/**
 * 图片上传：v-model 绑定逗号分隔的图片地址字符串
 */
export default {
  name: 'ImageUpload',
  components: { Plus },
  props: {
    modelValue: { type: String, default: '' },
    limit: { type: Number, default: 4 }
  },
  emits: ['update:modelValue'],
  data() {
    return {
      fileList: [],
      previewVisible: false,
      previewUrl: ''
    }
  },
  watch: {
    modelValue: {
      immediate: true,
      handler(val) {
        const urls = (val || '').split(',').filter(Boolean)
        if (urls.length === this.fileList.length) return
        this.fileList = urls.map(url => ({ name: url.split('/').pop(), url }))
      }
    }
  },
  methods: {
    async handleUpload(options) {
      try {
        const url = await uploadFile(options.file)
        options.onSuccess(url)
        this.syncValue()
      } catch (e) {
        options.onError(e)
        ElMessage.error('图片上传失败')
      }
    },
    handleRemove() {
      this.syncValue()
    },
    handlePreview(file) {
      this.previewUrl = file.url
      this.previewVisible = true
    },
    syncValue() {
      // 等待 el-upload 内部更新后再同步
      this.$nextTick(() => {
        const urls = this.fileList
          .map(f => f.response || f.url)
          .filter(Boolean)
        this.$emit('update:modelValue', urls.join(','))
      })
    }
  }
}
</script>
