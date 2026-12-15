<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>品类管理</h2>
        <div class="subtitle">维护产品品类树，支持两级结构</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate(null)">新建一级品类</el-button>
    </div>

    <div class="card">
      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        size="default"
      >
        <el-table-column prop="name" label="品类名称" min-width="260">
          <template #default="{ row }">
            <span class="cat-name">
              <span class="cat-badge" :class="{ root: !row.parentId }">
                <el-icon><Folder v-if="!row.parentId" /><PriceTag v-else /></el-icon>
              </span>
              {{ row.name }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" align="center" />
        <el-table-column prop="id" label="ID" width="90" align="center" />
        <el-table-column label="层级" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.parentId ? '二级' : '一级' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.parentId" link type="primary" @click="openCreate(row)">添加子品类</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无品类数据</div>
        </template>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="品类名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="如：猕猴桃" />
        </el-form-item>
        <el-form-item label="上级品类">
          <el-select v-model="form.parentId" style="width: 100%" :disabled="lockParent">
            <el-option label="（无，作为一级品类）" :value="0" />
            <el-option v-for="c in rootOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="可填 emoji，如 🥝" maxlength="8" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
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
import { markRaw } from 'vue'
import { Plus, Folder, PriceTag } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/category'

export default {
  name: 'Categories',
  components: { Folder, PriceTag },
  data() {
    return {
      Plus: markRaw(Plus),
      loading: false,
      submitting: false,
      tree: [],
      dialogVisible: false,
      lockParent: false,
      form: { id: null, name: '', parentId: 0, sort: 0, icon: '' },
      rules: {
        name: [{ required: true, message: '请输入品类名称', trigger: 'blur' }]
      }
    }
  },
  computed: {
    rootOptions() {
      return this.tree.filter(t => !t.parentId)
    },
    dialogTitle() {
      if (this.form.id) return '编辑品类'
      return this.form.parentId ? '新建子品类' : '新建一级品类'
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        this.tree = await getCategoryTree()
      } finally {
        this.loading = false
      }
    },
    openCreate(parent) {
      this.form = {
        id: null,
        name: '',
        parentId: parent ? parent.id : 0,
        sort: 0,
        icon: ''
      }
      this.lockParent = !!parent
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    openEdit(row) {
      this.form = { ...row }
      this.lockParent = false
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) {
            await updateCategory(this.form.id, this.form)
            ElMessage.success('品类已更新')
          } else {
            await createCategory(this.form)
            ElMessage.success('品类已创建')
          }
          this.dialogVisible = false
          this.load()
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    },
    async handleDelete(row) {
      try {
        await ElMessageBox.confirm(`确定删除品类「${row.name}」吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '删除',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await deleteCategory(row.id)
        ElMessage.success('品类已删除')
        this.load()
      } catch (e) {
        // 拦截器已提示（存在子品类或产品）
      }
    }
  }
}
</script>

<style scoped>
.cat-name {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.cat-badge {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  background: var(--tr-surface-subtle);
  color: var(--tr-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
}

.cat-badge.root {
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
}
</style>
