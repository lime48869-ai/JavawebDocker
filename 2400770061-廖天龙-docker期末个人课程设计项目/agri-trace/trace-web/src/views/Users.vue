<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <div class="subtitle">平台共 {{ total }} 个账号，可授予经营/监管角色、禁用异常账号或重置密码</div>
      </div>
    </div>

    <div class="card">
      <SearchForm @search="handleSearch" @reset="handleReset">
        <el-input v-model="query.keyword" placeholder="用户名/姓名/机构" clearable style="width: 220px" />
        <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 170px">
          <el-option v-for="(label, value) in roleLabels" :key="value" :label="label" :value="value" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
          <el-option label="正常" :value="0" />
          <el-option label="已禁用" :value="1" />
        </el-select>
      </SearchForm>

      <el-table v-loading="loading" :data="list" size="default">
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="avatar">{{ (row.realName || row.username).slice(0, 1) }}</div>
              <div>
                <div class="name">{{ row.realName || row.username }}</div>
                <div class="muted mono">{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="roleName" label="角色" width="130">
          <template #default="{ row }">
            <el-tag effect="plain" size="small">{{ row.roleName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140">
          <template #default="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>
        <el-table-column prop="orgName" label="所属机构" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.orgName || '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" effect="light" size="small">
              {{ row.status === 0 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click" @command="role => changeRole(row, role)">
              <el-button link type="primary">改角色</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="(label, value) in roleLabels"
                    :key="value"
                    :command="value"
                    :disabled="value === row.role"
                  >
                    {{ label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button link :type="row.status === 0 ? 'danger' : 'success'" @click="toggleStatus(row)">
              {{ row.status === 0 ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="warning" @click="handleReset(row)">重置密码</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无用户数据</div>
        </template>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>
  </div>
</template>

<script>
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageUsers, updateUserStatus, updateUserRole, resetUserPassword } from '@/api/user'
import { ROLE_LABELS } from '@/utils/constants'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'

export default {
  name: 'Users',
  components: { SearchForm, Pagination },
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      roleLabels: ROLE_LABELS,
      query: { pageNum: 1, pageSize: 10, keyword: '', role: '', status: null }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const data = await pageUsers(this.query)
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
      this.query = { pageNum: 1, pageSize: 10, keyword: '', role: '', status: null }
      this.load()
    },
    async changeRole(row, role) {
      if (role === row.role) return
      const label = this.roleLabels[role] || role
      try {
        await ElMessageBox.confirm(
          `确定将「${row.realName || row.username}」的角色改为「${label}」吗？改后该账号下一次请求即按新角色鉴权。`,
          '变更角色',
          { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
        )
      } catch (e) {
        return
      }
      try {
        await updateUserRole(row.id, role)
        ElMessage.success('角色已更新')
        this.load()
      } catch (e) {
        // 拦截器已提示
      }
    },
    async toggleStatus(row) {      const next = row.status === 0 ? 1 : 0
      try {
        await updateUserStatus(row.id, next)
        ElMessage.success(next === 1 ? '账号已禁用' : '账号已启用')
        this.load()
      } catch (e) {
        // 拦截器已提示
      }
    },
    async handleReset(row) {
      try {
        await ElMessageBox.confirm(`确定将「${row.realName || row.username}」的密码重置为 123456 吗？`, '重置密码', {
          type: 'warning',
          confirmButtonText: '重置',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await resetUserPassword(row.id)
        ElMessage.success('密码已重置为 123456')
      } catch (e) {
        // 拦截器已提示
      }
    }
  }
}
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: #e8f5e9;
  color: var(--agri-primary-dark);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.name {
  font-weight: 500;
}
</style>
