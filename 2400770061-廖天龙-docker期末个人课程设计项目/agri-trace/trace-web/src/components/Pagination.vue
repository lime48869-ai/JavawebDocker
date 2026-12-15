<template>
  <div class="pagination-wrap">
    <el-pagination
      background
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      :current-page="page"
      :page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<script>
/**
 * 分页组件：父组件通过 v-model:page / v-model:page-size 双向绑定
 */
export default {
  name: 'Pagination',
  props: {
    total: { type: Number, default: 0 },
    page: { type: Number, default: 1 },
    pageSize: { type: Number, default: 10 }
  },
  emits: ['update:page', 'update:pageSize', 'change'],
  methods: {
    handlePageChange(val) {
      this.$emit('update:page', val)
      this.$emit('change')
    },
    handleSizeChange(val) {
      this.$emit('update:pageSize', val)
      this.$emit('update:page', 1)
      this.$emit('change')
    }
  }
}
</script>
