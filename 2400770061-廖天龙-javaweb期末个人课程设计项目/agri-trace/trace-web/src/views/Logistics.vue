<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>物流管理</h2>
        <div class="subtitle">为已加工批次登记承运信息，登记后方可推进到物流环节</div>
      </div>
    </div>

    <div class="card">
      <SearchForm @search="handleSearch" @reset="handleReset">
        <el-input v-model="query.keyword" placeholder="批次号/溯源码/产品名" clearable style="width: 240px" />
        <el-select v-model="query.stage" placeholder="环节" clearable style="width: 160px">
          <el-option label="已加工" value="PROCESSED" />
          <el-option label="已质检" value="INSPECTED" />
          <el-option label="已仓储" value="STORED" />
          <el-option label="已发运" value="SHIPPED" />
        </el-select>
      </SearchForm>

      <el-table v-loading="loading" :data="list" size="default">
        <el-table-column prop="batchNo" label="批次号" width="165">
          <template #default="{ row }">
            <el-button link type="primary" class="mono" @click="$router.push(`/batches/${row.id}`)">
              {{ row.batchNo }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="产品" min-width="170" show-overflow-tooltip />
        <el-table-column prop="baseName" label="产地基地" min-width="170" show-overflow-tooltip />
        <el-table-column prop="quantity" label="数量" width="110">
          <template #default="{ row }">{{ row.quantity }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="当前环节" width="110">
          <template #default="{ row }">
            <StageTag :stage="row.currentStage" :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/batches/${row.id}`)">详情</el-button>
            <el-button link type="warning" @click="openDialog(row)">登记物流</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无可登记物流的批次</div>
        </template>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>

    <el-dialog v-model="dialogVisible" title="登记物流信息" width="560px">
      <div class="dialog-batch" v-if="current">
        {{ current.productName }} · <span class="mono">{{ current.batchNo }}</span>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="承运商" prop="carrier">
          <el-input v-model.trim="form.carrier" placeholder="如：顺丰冷链" />
        </el-form-item>
        <el-form-item label="运单号" prop="trackingNo">
          <el-input v-model.trim="form.trackingNo" placeholder="如：SF7788201945" />
        </el-form-item>
        <el-form-item label="起运地" prop="fromLocation">
          <el-input v-model.trim="form.fromLocation" />
        </el-form-item>
        <el-form-item label="目的地" prop="toLocation">
          <el-input v-model.trim="form.toLocation" />
        </el-form-item>
        <el-form-item label="发货时间">
          <el-date-picker
            v-model="form.shipTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="签收时间">
          <el-date-picker
            v-model="form.receiveTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="未签收可留空"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { pageBatches, addLogistics } from '@/api/batch'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import StageTag from '@/components/StageTag.vue'

export default {
  name: 'Logistics',
  components: { SearchForm, Pagination, StageTag },
  data() {
    return {
      loading: false,
      submitting: false,
      list: [],
      total: 0,
      current: null,
      dialogVisible: false,
      query: { pageNum: 1, pageSize: 10, keyword: '', stage: 'STORED' },
      form: {
        carrier: '',
        trackingNo: '',
        fromLocation: '',
        toLocation: '',
        shipTime: null,
        receiveTime: null,
        status: 'SHIPPING'
      },
      rules: {
        carrier: [{ required: true, message: '请填写承运商', trigger: 'blur' }],
        trackingNo: [{ required: true, message: '请填写运单号', trigger: 'blur' }],
        fromLocation: [{ required: true, message: '请填写起运地', trigger: 'blur' }],
        toLocation: [{ required: true, message: '请填写目的地', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const data = await pageBatches(this.query)
        this.list = data.list
        this.total = data.total
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.query.pageNum = 1
      this.load()
    },
    handleReset() {
      this.query = { pageNum: 1, pageSize: 10, keyword: '', stage: 'STORED' }
      this.load()
    },
    openDialog(row) {
      this.current = row
      this.form = {
        carrier: '',
        trackingNo: '',
        fromLocation: '',
        toLocation: '',
        shipTime: null,
        receiveTime: null,
        status: 'SHIPPING'
      }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          await addLogistics(this.current.id, this.form)
          ElMessage.success('物流信息已登记')
          this.dialogVisible = false
          this.load()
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
.dialog-batch {
  margin-bottom: 16px;
  padding: 10px 14px;
  background: #f6f9f6;
  border-radius: 8px;
  font-size: 13px;
}
</style>
