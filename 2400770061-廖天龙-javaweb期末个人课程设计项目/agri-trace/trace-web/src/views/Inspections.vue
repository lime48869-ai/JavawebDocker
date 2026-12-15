<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>质检管理</h2>
        <div class="subtitle">对待检批次提交质检报告；判定不合格将自动召回批次</div>
      </div>
      <el-tag type="warning" effect="plain" size="large">
        待检批次 {{ total }}
      </el-tag>
    </div>

    <div class="card">
      <SearchForm @search="handleSearch" @reset="handleReset">
        <el-input v-model="query.keyword" placeholder="批次号/溯源码/产品名" clearable style="width: 240px" />
        <el-select v-model="query.stage" placeholder="环节" clearable style="width: 160px">
          <el-option label="待质检（已加工）" value="PROCESSED" />
          <el-option label="质检完成" value="INSPECTED" />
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
        <el-table-column prop="traceCode" label="溯源码" width="185">
          <template #default="{ row }"><span class="mono">{{ row.traceCode }}</span></template>
        </el-table-column>
        <el-table-column prop="baseName" label="产地基地" min-width="170" show-overflow-tooltip />
        <el-table-column label="当前环节" width="110">
          <template #default="{ row }">
            <StageTag :stage="row.currentStage" :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/batches/${row.id}`)">查看</el-button>
            <el-button v-if="canSubmit" link type="warning" @click="openDialog(row)">提交质检</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无待质检批次</div>
        </template>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>

    <el-dialog v-model="dialogVisible" title="提交质检报告" width="560px">
      <div class="dialog-batch" v-if="current">
        {{ current.productName }} · <span class="mono">{{ current.batchNo }}</span>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="检测项目" prop="inspectItem">
          <el-input v-model.trim="form.inspectItem" placeholder="如：农残 48 项、重金属" />
        </el-form-item>
        <el-form-item label="检测日期" prop="inspectDate">
          <el-date-picker v-model="form.inspectDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="检测结论" prop="result">
          <el-radio-group v-model="form.result">
            <el-radio value="PASS">合格</el-radio>
            <el-radio value="FAIL">不合格（自动召回）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { mapGetters } from 'vuex'
import { pageBatches, addInspection } from '@/api/batch'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import StageTag from '@/components/StageTag.vue'

const today = () => new Date().toISOString().slice(0, 10)

export default {
  name: 'Inspections',
  components: { SearchForm, Pagination, StageTag },
  data() {
    return {
      loading: false,
      submitting: false,
      list: [],
      total: 0,
      current: null,
      dialogVisible: false,
      query: { pageNum: 1, pageSize: 10, keyword: '', stage: 'PROCESSED', status: 'ACTIVE' },
      form: { inspectItem: '', result: 'PASS', inspectDate: today(), remark: '' },
      rules: {
        inspectItem: [{ required: true, message: '请填写检测项目', trigger: 'blur' }],
        inspectDate: [{ required: true, message: '请选择检测日期', trigger: 'change' }]
      }
    }
  },
  computed: {
    ...mapGetters(['isRegulator']),
    canSubmit() {
      return this.isRegulator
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
      this.query = { pageNum: 1, pageSize: 10, keyword: '', stage: 'PROCESSED', status: 'ACTIVE' }
      this.load()
    },
    openDialog(row) {
      this.current = row
      this.form = { inspectItem: '', result: 'PASS', inspectDate: today(), remark: '' }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          await addInspection(this.current.id, this.form)
          ElMessage.success(this.form.result === 'FAIL' ? '已判定不合格并召回批次' : '质检报告已提交')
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
