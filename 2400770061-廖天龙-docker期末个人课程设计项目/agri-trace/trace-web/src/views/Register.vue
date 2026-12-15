<template>
  <div class="register-page">
    <div class="register-card">
      <div class="brand-row">
        <svg viewBox="0 0 36 36" width="32" height="32" fill="none">
          <rect width="36" height="36" rx="9" fill="#14452f" />
          <path d="M18 9C22.2 12.2 24.5 15.6 24.5 20.1C24.5 23.7 21.6 26.5 18 26.5C14.4 26.5 11.5 23.7 11.5 20.1C11.5 15.6 13.8 12.2 18 9Z" fill="#e8f5ee" />
          <path d="M18 14.5V25.5M18 19.5L21.5 16.8M18 22.2L14.8 19.6" stroke="#14452f" stroke-width="1.8" stroke-linecap="round" />
        </svg>
        <span>黔源溯 · 贵州山地农产品质量安全溯源平台</span>
      </div>

      <h2>注册账号</h2>
      <p class="sub">注册普通消费者账号；企业、农户及监管员角色由平台管理员统一授予</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="form.username" placeholder="4-20 位字母、数字或下划线" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-32 位密码" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model.trim="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <div class="grid-two">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model.trim="form.phone" placeholder="选填" maxlength="11" />
          </el-form-item>
          <el-form-item label="所属单位 / 合作社">
            <el-input v-model.trim="form.orgName" placeholder="选填" />
          </el-form-item>
        </div>

        <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">
          完成注册
        </el-button>
      </el-form>

      <div class="foot">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

export default {
  name: 'Register',
  data() {
    return {
      loading: false,
      form: {
        username: '',
        password: '',
        realName: '',
        role: 'CONSUMER',
        phone: '',
        orgName: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 4, max: 20, message: '长度 4-20 位', trigger: 'blur' },
          { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 32, message: '长度 6-32 位', trigger: 'blur' }
        ],
        realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
        phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
      }
    }
  },
  methods: {
    handleRegister() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          await register(this.form)
          ElMessage.success('注册成功，请登录')
          this.$router.push('/login')
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--tr-bg);
  padding: 28px 16px;
}

.register-card {
  width: 100%;
  max-width: 480px;
  background: var(--tr-surface);
  border: 1px solid var(--tr-border);
  border-radius: 16px;
  padding: 32px 34px 28px;
  box-shadow: var(--tr-shadow-sm);
}

.brand-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--tr-pine);
  margin-bottom: 20px;
}

.register-card h2 {
  margin: 0;
  font-size: 23px;
  font-weight: 700;
}

.sub {
  margin: 6px 0 22px;
  font-size: 13px;
  color: var(--tr-text-secondary);
}

.grid-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 6px;
  font-size: 15px;
  font-weight: 600;
}

.foot {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--tr-text-secondary);
}

@media (max-width: 560px) {
  .grid-two {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
