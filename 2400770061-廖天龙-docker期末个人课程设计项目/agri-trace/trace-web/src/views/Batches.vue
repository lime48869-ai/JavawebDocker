<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>批次管理</h2>
        <div class="subtitle">批次是溯源的最小单位，创建后按状态机顺序推进</div>
      </div>
      <div class="flex gap-8">
        <el-button :icon="Download" :loading="exporting" @click="handleExport">导出 CSV</el-button>
        <el-button v-if="canCreate" type="primary" :icon="Plus" @click="$router.push('/batches/create')">
          新建批次
        </el-button>
      </div>
    </div>

    <div class="card">
      <SearchForm @search="handleSearch" @reset="handleReset">
        <el-input
          v-model="query.keyword"
          placeholder="批次号 / 溯源码 / 产品名"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.stage" placeholder="全部环节" clearable style="width: 150px">
          <el-option v-for="s in stages" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
          <el-option v-for="s in statuses" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
      </SearchForm>

      <el-table v-loading="loading" :data="list" size="default">
        <el-table-column prop="batchNo" label="批次号" width="165">
          <template #default="{ row }">
            <el-button link type="primary" class="mono" @click="goDetail(row)">{{ row.batchNo }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="traceCode" label="溯源码" width="185">
          <template #default="{ row }">
            <span class="mono">{{ row.traceCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="产品" min-width="200">
          <template #default="{ row }">
            <div class="prod-cell">
              <img v-if="row.coverUrl" :src="row.coverUrl" :alt="row.productName" class="batch-thumb" />
              <span class="prod-title">{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="baseName" label="产地基地" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ row.baseName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="110">
          <template #default="{ row }">{{ row.quantity }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="当前环节" width="110">
          <template #default="{ row }">
            <StageTag :stage="row.currentStage" :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="90" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
            <el-button
              v-if="canDelete(row)"
              link
              type="danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无批次数据</div>
        </template>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { Plus, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { mapGetters } from 'vuex'
import { pageBatches, deleteBatch, exportBatches } from '@/api/batch'
import { STAGE_OPTIONS, STATUS_OPTIONS } from '@/utils/constants'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import StageTag from '@/components/StageTag.vue'

export default {
  name: 'Batches',
  components: { SearchForm, Pagination, StageTag },
  data() {
    return {
      Plus: markRaw(Plus),
      Download: markRaw(Download),
      loading: false,
      exporting: false,
      list: [],
      total: 0,
      stages: STAGE_OPTIONS,
      statuses: STATUS_OPTIONS,
      query: { pageNum: 1, pageSize: 10, keyword: '', stage: '', status: '' }
    }
  },
  computed: {
    ...mapGetters(['isAdmin', 'isEnterprise']),
    canCreate() {
      return this.isAdmin || this.isEnterprise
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
      this.query = { pageNum: 1, pageSize: 10, keyword: '', stage: '', status: '' }
      this.load()
    },
    goDetail(row) {
      this.$router.push(`/batches/${row.id}`)
    },
    async handleExport() {
      this.exporting = true
      try {
        const blob = await exportBatches(this.query)
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `批次列表-${new Date().toISOString().slice(0, 10)}.csv`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        ElMessage.success('已导出当前筛选结果')
      } catch (e) {
        ElMessage.error('导出失败，请稍后重试')
      } finally {
        this.exporting = false
      }
    },
    canDelete(row) {
      return (this.isAdmin || this.isEnterprise) && row.status === 'DRAFT'
    },
    async handleDelete(row) {
      try {
        await ElMessageBox.confirm(`确定删除草稿批次「${row.batchNo}」吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '删除',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await deleteBatch(row.id)
        ElMessage.success('批次已删除')
        this.load()
      } catch (e) {
        // 拦截器已提示
      }
    }
  }
}
</script>

<style scoped>
.prod-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.batch-thumb {
  width: 40px;
  height: 32px;
  border-radius: 6px;
  object-fit: cover;
  border: 1px solid var(--tr-border);
  flex-shrink: 0;
}

.prod-title {
  font-weight: 500;
  color: var(--tr-text);
}
</style>
