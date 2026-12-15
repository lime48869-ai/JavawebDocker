<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>基地管理</h2>
        <div class="subtitle">维护种植基地信息，产品与批次将关联到具体基地</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建基地</el-button>
    </div>

    <div class="card">
      <SearchForm @search="load" @reset="handleReset">
        <el-input v-model="keyword" placeholder="按基地名称/位置搜索" clearable @keyup.enter="load" />
      </SearchForm>

      <el-table v-loading="loading" :data="list" size="default">
        <el-table-column prop="baseName" label="基地名称" min-width="200">
          <template #default="{ row }">
            <span class="text-primary">{{ row.baseName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="所在位置" min-width="240" show-overflow-tooltip />
        <el-table-column prop="area" label="面积（亩）" width="120" align="right">
          <template #default="{ row }">{{ row.area || '—' }}</template>
        </el-table-column>
        <el-table-column prop="description" label="基地简介" min-width="260" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">暂无基地，点击右上角「新建基地」开始</div>
        </template>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑基地' : '新建基地'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="基地名称" prop="baseName">
          <el-input v-model.trim="form.baseName" placeholder="如：修文县谷堡镇猕猴桃基地" />
        </el-form-item>
        <el-form-item label="所在位置" prop="location">
          <el-input v-model.trim="form.location" placeholder="省/市/县/乡镇/村" />
        </el-form-item>
        <el-form-item label="面积（亩）" prop="area">
          <el-input-number v-model="form.area" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="基地简介">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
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
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listBases, createBase, updateBase, deleteBase } from '@/api/base'
import SearchForm from '@/components/SearchForm.vue'

export default {
  name: 'Bases',
  components: { SearchForm },
  data() {
    return {
      Plus: markRaw(Plus),
      keyword: '',
      loading: false,
      submitting: false,
      list: [],
      dialogVisible: false,
      form: { id: null, baseName: '', location: '', area: null, description: '' },
      rules: {
        baseName: [{ required: true, message: '请输入基地名称', trigger: 'blur' }],
        location: [{ required: true, message: '请输入所在位置', trigger: 'blur' }]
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
        this.list = await listBases(this.keyword)
      } finally {
        this.loading = false
      }
    },
    handleReset() {
      this.keyword = ''
      this.load()
    },
    openCreate() {
      this.form = { id: null, baseName: '', location: '', area: null, description: '' }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    openEdit(row) {
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) {
            await updateBase(this.form.id, this.form)
            ElMessage.success('基地已更新')
          } else {
            await createBase(this.form)
            ElMessage.success('基地创建成功')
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
        await ElMessageBox.confirm(`确定删除基地「${row.baseName}」吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '删除',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await deleteBase(row.id)
        ElMessage.success('基地已删除')
        this.load()
      } catch (e) {
        // 拦截器已提示（如基地下仍有产品）
      }
    }
  }
}
</script>
