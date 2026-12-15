<template>
  <div class="filter-bar">
    <slot />
    <el-button type="primary" :icon="Search" @click="$emit('search')">查询</el-button>
    <el-button :icon="Refresh" @click="$emit('reset')">重置</el-button>
    <div class="filter-extra">
      <slot name="extra" />
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'

/**
 * 查询表单容器：默认插槽放查询条件，extra 插槽放右侧操作按钮
 */
export default {
  name: 'SearchForm',
  emits: ['search', 'reset'],
  data() {
    return {
      Search: markRaw(Search),
      Refresh: markRaw(Refresh)
    }
  }
}
</script>

<style scoped>
.filter-extra {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
