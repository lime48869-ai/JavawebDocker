<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>产品管理</h2>
        <div class="subtitle">企业仅可维护本企业产品；监管员可查看全部</div>
      </div>
      <el-button v-if="canEdit" type="primary" :icon="Plus" @click="$router.push('/products/edit')">
        新建产品
      </el-button>
    </div>

    <div class="card">
      <SearchForm @search="handleSearch" @reset="handleReset">
        <el-input v-model="query.keyword" placeholder="产品名称/规格" clearable @keyup.enter="handleSearch" />
        <el-tree-select
          v-model="query.categoryId"
          :data="categoryTree"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          placeholder="全部品类"
          check-strictly
          clearable
          style="width: 220px"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 160px">
          <el-option label="上架中" :value="0" />
          <el-option label="已下架" :value="1" />
        </el-select>
      </SearchForm>

      <el-table v-loading="loading" :data="list" size="default">
        <el-table-column prop="productName" label="产品名称" min-width="190">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image v-if="row.coverUrl" :src="row.coverUrl" fit="cover" class="thumb" />
              <div v-else class="thumb placeholder"><el-icon><Goods /></el-icon></div>
              <div>
                <div class="name">{{ row.productName }}</div>
                <div class="muted">{{ formatSpec(row) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="品类" width="100" />
        <el-table-column prop="baseName" label="产地基地" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.baseName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="producerOrg" label="生产企业" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.producerOrg || row.producerName || '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" effect="light" size="small">
              {{ row.status === 0 ? '上架中' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="165" />
        <el-table-column v-if="canEdit" label="操作" width="175" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/products/edit/${row.id}`)">编辑</el-button>
            <el-button link type="warning" @click="toggleStatus(row)">
              {{ row.status === 0 ? '下架' : '上架' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无产品数据</div>
        </template>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { Plus, Goods } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { mapGetters } from 'vuex'
import { pageProducts, deleteProduct, updateProductStatus } from '@/api/product'
import { getCategoryTree } from '@/api/category'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'

export default {
  name: 'Products',
  components: { SearchForm, Pagination, Goods },
  data() {
    return {
      Plus: markRaw(Plus),
      loading: false,
      list: [],
      total: 0,
      categoryTree: [],
      query: { pageNum: 1, pageSize: 10, keyword: '', categoryId: null, status: null }
    }
  },
  computed: {
    ...mapGetters(['isAdmin', 'isEnterprise']),
    canEdit() {
      return this.isAdmin || this.isEnterprise
    }
  },
  created() {
    this.loadCategories()
    this.load()
  },
  methods: {
    formatSpec(row) {
      if (!row.spec) return row.unit || '标准规格'
      return row.unit && row.spec.includes(row.unit) ? row.spec : `${row.spec} · ${row.unit}`
    },
    async loadCategories() {
      try {
        this.categoryTree = await getCategoryTree()
      } catch (e) {
        this.categoryTree = []
      }
    },
    async load() {
      this.loading = true
      try {
        const data = await pageProducts(this.query)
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
      this.query = { pageNum: 1, pageSize: 10, keyword: '', categoryId: null, status: null }
      this.load()
    },
    async toggleStatus(row) {
      const next = row.status === 0 ? 1 : 0
      try {
        await updateProductStatus(row.id, next)
        ElMessage.success(next === 0 ? '已上架' : '已下架')
        this.load()
      } catch (e) {
        // 拦截器已提示
      }
    },
    async handleDelete(row) {
      try {
        await ElMessageBox.confirm(`确定删除产品「${row.productName}」吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '删除',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await deleteProduct(row.id)
        ElMessage.success('产品已删除')
        this.load()
      } catch (e) {
        // 已关联批次时后端会拒绝
      }
    }
  }
}
</script>

<style scoped>
.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  flex-shrink: 0;
}

.thumb.placeholder {
  background: #eef6ee;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.name {
  font-weight: 500;
}
</style>
