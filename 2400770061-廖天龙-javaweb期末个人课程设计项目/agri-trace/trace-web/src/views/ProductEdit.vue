<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>{{ isEdit ? '编辑产品' : '新建产品' }}</h2>
        <div class="subtitle">产品是批次的来源，创建批次时会关联产品与产地基地</div>
      </div>
      <el-button :icon="Back" @click="$router.back()">返回</el-button>
    </div>

    <div class="card form-card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model.trim="form.productName" placeholder="如：修文贵长猕猴桃" maxlength="100" />
        </el-form-item>
        <el-form-item label="所属品类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择品类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.spec" placeholder="如：单果 80-100g / 5kg 装" maxlength="50" />
        </el-form-item>
        <el-form-item label="计量单位" prop="unit">
          <el-select v-model="form.unit" style="width: 200px">
            <el-option label="千克（kg）" value="kg" />
            <el-option label="件" value="件" />
            <el-option label="箱" value="箱" />
            <el-option label="袋" value="袋" />
          </el-select>
        </el-form-item>
        <el-form-item label="产地基地">
          <el-select v-model="form.baseId" placeholder="请选择产地基地" clearable style="width: 100%">
            <el-option
              v-for="b in bases"
              :key="b.id"
              :label="`${b.baseName}（${b.location}）`"
              :value="b.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="产品简介">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="封面图">
          <ImageUpload v-model="form.coverUrl" :limit="1" />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">上架</el-radio>
            <el-radio :value="1">下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
          <el-button @click="$router.push('/products')">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { Back } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getProduct, createProduct, updateProduct } from '@/api/product'
import { getCategoryTree } from '@/api/category'
import { listBases } from '@/api/base'
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'ProductEdit',
  components: { ImageUpload },
  data() {
    return {
      Back: markRaw(Back),
      submitting: false,
      categoryTree: [],
      bases: [],
      form: {
        id: null,
        productName: '',
        categoryId: null,
        spec: '',
        unit: 'kg',
        baseId: null,
        description: '',
        coverUrl: '',
        status: 0
      },
      rules: {
        productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择品类', trigger: 'change' }]
      }
    }
  },
  computed: {
    isEdit() {
      return !!this.$route.params.id
    }
  },
  created() {
    this.loadOptions()
    if (this.isEdit) {
      this.loadDetail()
    }
  },
  methods: {
    async loadOptions() {
      try {
        const [tree, bases] = await Promise.all([getCategoryTree(), listBases()])
        this.categoryTree = tree
        this.bases = bases
      } catch (e) {
        // 拦截器已提示
      }
    },
    async loadDetail() {
      try {
        const data = await getProduct(this.$route.params.id)
        this.form = {
          id: data.id,
          productName: data.productName,
          categoryId: data.categoryId,
          spec: data.spec || '',
          unit: data.unit || 'kg',
          baseId: data.baseId,
          description: data.description || '',
          coverUrl: data.coverUrl || '',
          status: data.status
        }
      } catch (e) {
        this.$router.replace('/products')
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.isEdit) {
            await updateProduct(this.form.id, this.form)
            ElMessage.success('产品已更新')
          } else {
            await createProduct(this.form)
            ElMessage.success('产品创建成功')
          }
          this.$router.push('/products')
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style scoped>
.form-card {
  max-width: 760px;
}
</style>
