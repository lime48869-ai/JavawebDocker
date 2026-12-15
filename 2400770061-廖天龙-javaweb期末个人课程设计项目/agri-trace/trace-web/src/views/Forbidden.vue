<template>
  <div class="status-page">
    <div class="code">403</div>
    <h2>无权限访问</h2>
    <p>当前角色（{{ roleName || '未登录' }}）没有访问该页面的权限，请联系管理员分配角色。</p>
    <div class="actions">
      <el-button type="primary" @click="$router.replace('/dashboard')">返回首页</el-button>
      <el-button @click="$router.replace('/trace')">公开溯源</el-button>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Forbidden',
  computed: {
    ...mapGetters(['roleName'])
  }
}
</script>

<style scoped>
.status-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: var(--agri-bg);
  text-align: center;
  padding: 24px;
}

.code {
  font-size: 90px;
  font-weight: 800;
  color: var(--agri-primary);
  opacity: 0.18;
  line-height: 1;
}

h2 {
  margin: 0;
  color: var(--agri-text);
}

p {
  max-width: 420px;
  color: var(--agri-text-secondary);
  font-size: 14px;
  line-height: 1.8;
}

.actions {
  margin-top: 12px;
  display: flex;
  gap: 12px;
}
</style>
