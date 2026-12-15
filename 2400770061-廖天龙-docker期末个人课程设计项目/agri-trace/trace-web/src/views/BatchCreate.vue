<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>新建批次</h2>
        <div class="subtitle">提交后系统按「省份前缀 + 日期 + 序列 + 校验位」生成唯一溯源码</div>
      </div>
      <el-button :icon="Back" @click="$router.back()">返回</el-button>
    </div>

    <div class="card form-card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择产品" prop="productId">
          <el-select
            v-model="form.productId"
            placeholder="请选择本企业产品"
            filterable
            style="width: 100%"
            @change="handleProductChange"
          >
            <el-option
              v-for="p in products"
              :key="p.id"
              :label="`${p.productName}（${p.spec || '无规格'}）`"
              :value="p.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="产地基地" prop="baseId">
          <el-select v-model="form.baseId" placeholder="请选择产地基地" clearable style="width: 100%">
            <el-option
              v-for="b in bases"
              :key="b.id"
              :label="`${b.baseName}（${b.location}）`"
              :value="b.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="生产日期" prop="produceDate">
          <el-date-picker
            v-model="form.produceDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0.01" :precision="2" :step="10" style="width: 240px" />
          <el-select v-model="form.unit" style="width: 120px; margin-left: 10px">
            <el-option label="kg" value="kg" />
            <el-option label="件" value="件" />
            <el-option label="箱" value="箱" />
            <el-option label="袋" value="袋" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">创建批次</el-button>
          <el-button @click="$router.push('/batches')">取消</el-button>
        </el-form-item>
      </el-form>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="提示"
        description="批次创建后处于「草稿」状态，需按 种植 → 采摘 → 加工 → 质检 → 仓储 → 物流 → 销售 顺序登记环节，不可跳跃。"
      />
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { Back } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { pageProducts } from '@/api/product'
import { listBases } from '@/api/base'
import { createBatch } from '@/api/batch'

export default {
  name: 'BatchCreate',
  data() {
    return {
      Back: markRaw(Back),
      submitting: false,
      products: [],
      bases: [],
      form: {
        productId: null,
        baseId: null,
        produceDate: new Date().toISOString().slice(0, 10),
        quantity: 100,
        unit: 'kg',
        remark: ''
      },
      rules: {
        productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
        produceDate: [{ required: true, message: '请选择生产日期', trigger: 'change' }],
        quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadOptions()
  },
  methods: {
    async loadOptions() {
      try {
        const [productData, bases] = await Promise.all([
          pageProducts({ pageNum: 1, pageSize: 100 }),
          listBases()
        ])
        this.products = productData.list
        this.bases = bases
      } catch (e) {
        // 拦截器已提示
      }
    },
    handleProductChange(id) {
      const product = this.products.find(p => p.id === id)
      if (product) {
        this.form.baseId = product.baseId
        this.form.unit = product.unit || 'kg'
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          const data = await createBatch(this.form)
          ElMessage.success(`批次创建成功，溯源码：${data.traceCode}`)
          this.$router.replace(`/batches/${data.id}`)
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
  max-width: 780px;
}
</style>
