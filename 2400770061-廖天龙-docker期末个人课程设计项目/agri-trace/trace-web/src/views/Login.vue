<template>
  <div class="login-page">
    <!-- 左侧品牌展示：贵州山地等高线 + 真实溯源护照样本 -->
    <section class="showcase">
      <svg class="topo-bg" viewBox="0 0 800 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
        <g fill="none" stroke="rgba(216, 240, 226, 0.09)" stroke-width="1.2">
          <path d="M-80 180 C120 110, 290 250, 520 170 C650 120, 740 160, 880 120" />
          <path d="M-80 250 C140 180, 310 320, 550 230 C690 180, 760 220, 880 190" />
          <path d="M-80 330 C160 260, 340 400, 580 305 C710 255, 780 295, 880 265" />
          <path d="M-80 560 C130 490, 330 620, 540 530 C680 470, 770 520, 880 490" />
          <path d="M-80 650 C150 580, 350 700, 580 615 C710 565, 790 610, 880 580" />
          <path d="M-80 740 C170 675, 380 785, 620 705 C730 665, 800 700, 880 680" />
        </g>
      </svg>

      <div class="showcase-inner">
        <div class="brand-lockup">
          <svg viewBox="0 0 36 36" width="38" height="38" fill="none">
            <rect width="36" height="36" rx="10" fill="rgba(232, 245, 238, 0.14)" stroke="rgba(232, 245, 238, 0.25)" />
            <path d="M18 8.5C22.4 11.8 24.8 15.4 24.8 20.1C24.8 23.9 21.8 26.8 18 26.8C14.2 26.8 11.2 23.9 11.2 20.1C11.2 15.4 13.6 11.8 18 8.5Z" fill="#d7efe1" />
            <path d="M18 14.5V25.5M18 19.6L21.4 16.9M18 22.3L14.8 19.7" stroke="#0f2f21" stroke-width="1.8" stroke-linecap="round" />
          </svg>
          <div>
            <div class="lockup-title">黔源溯</div>
            <div class="lockup-sub">贵州山地特色农产品质量安全溯源平台</div>
          </div>
        </div>

        <h1>每一批黔山好物，<br />都有可验证的生命档案</h1>
        <p class="lead">
          以 17 位国标校验溯源码串联种植、采摘、加工、质检、仓储、冷链与终端销售，
          并与校园配送平台双向联动核验。
        </p>

        <!-- 真实溯源护照预览样本（视觉锚点） -->
        <div class="passport-sample">
          <div class="sample-head">
            <img src="/products/kiwi.jpg" alt="修文贵长猕猴桃" class="sample-thumb" />
            <div class="sample-meta">
              <div class="sample-name">修文贵长猕猴桃</div>
              <div class="sample-origin">修文县谷堡镇平滩村 · 海拔 1200m</div>
            </div>
            <span class="sample-seal">质检合格</span>
          </div>
          <div class="sample-code-row">
            <span>溯源码</span>
            <span class="mono">GZ202609180001231</span>
          </div>
          <div class="sample-steps">
            <span v-for="s in ['种植', '采摘', '加工', '质检', '仓储', '物流', '销售']" :key="s" class="mini-step">
              {{ s }}
            </span>
          </div>
        </div>

        <div class="metrics-strip">
          <div>
            <strong class="num">7 大环节</strong>
            <span>顺序推进不可跳跃</span>
          </div>
          <div>
            <strong class="num">不合格自动召回</strong>
            <span>实时冻结跨站销售</span>
          </div>
          <div>
            <strong class="num">HMAC 凭证核验</strong>
            <span>涂层防伪防盗刷</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 右侧登录表单 -->
    <section class="form-panel">
      <div class="form-box">
        <div class="form-top-link">
          <router-link to="/trace" class="public-pill">
            <el-icon><Search /></el-icon>
            <span>消费者溯源查询入口</span>
          </router-link>
        </div>

        <h2>登录工作台</h2>
        <p class="sub">使用企业、农户、监管员或管理员账号进入溯源台账系统</p>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" label-position="top" @keyup.enter="handleLogin">
          <el-form-item label="账号" prop="username">
            <el-input v-model.trim="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">
              进入系统
            </el-button>
          </el-form-item>
        </el-form>

        <div class="links">
          <span>还没有账号？<router-link to="/register">注册消费者账号</router-link></span>
          <a :href="orderWebUrl" target="_blank" rel="noopener">前往校园配送平台</a>
        </div>

        <div class="demo-panel">
          <div class="demo-head">
            <span>演示快捷账号</span>
            <span class="mono">统一密码 123456</span>
          </div>
          <div class="demo-grid">
            <button
              v-for="acc in demoAccounts"
              :key="acc.username"
              type="button"
              class="demo-chip"
              :class="{ selected: form.username === acc.username }"
              @click="fillDemo(acc)"
            >
              <span class="chip-role">{{ acc.role }}</span>
              <span class="chip-user mono">{{ acc.username }}</span>
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { User, Lock, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ORDER_WEB_URL } from '@/utils/constants'

export default {
  name: 'Login',
  components: { Search },
  data() {
    return {
      User: markRaw(User),
      Lock: markRaw(Lock),
      orderWebUrl: ORDER_WEB_URL,
      loading: false,
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 32, message: '密码长度 6-32 位', trigger: 'blur' }
        ]
      },
      demoAccounts: [
        { role: '系统管理员', username: 'admin' },
        { role: '黔道农业企业', username: 'ent_qiandao' },
        { role: '省质检监管员', username: 'reg_gov' },
        { role: '修文基地农户', username: 'farmer_xiuwen' }
      ]
    }
  },
  methods: {
    fillDemo(acc) {
      this.form.username = acc.username
      this.form.password = '123456'
    },
    handleLogin() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          await this.$store.dispatch('login', this.form)
          ElMessage.success('登录成功')
          const redirect = this.$route.query.redirect || '/dashboard'
          this.$router.replace(redirect)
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
.login-page {
  min-height: 100vh;
  display: flex;
  background: var(--tr-surface);
}

.showcase {
  flex: 1.12;
  background: #0f2f21;
  color: #edf5f0;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 56px 52px;
}

.topo-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.showcase-inner {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 500px;
}

.brand-lockup {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 36px;
}

.lockup-title {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: #ffffff;
}

.lockup-sub {
  font-size: 12px;
  color: rgba(237, 245, 240, 0.7);
  margin-top: 2px;
}

.showcase h1 {
  margin: 0;
  font-size: 32px;
  line-height: 1.3;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: #ffffff;
}

.lead {
  margin: 14px 0 30px;
  font-size: 14px;
  line-height: 1.75;
  color: rgba(237, 245, 240, 0.78);
}

.passport-sample {
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(215, 239, 225, 0.18);
  border-radius: 14px;
  padding: 18px;
  backdrop-filter: blur(8px);
}

.sample-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sample-thumb {
  width: 56px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.sample-meta {
  flex: 1;
  min-width: 0;
}

.sample-name {
  font-size: 15px;
  font-weight: 600;
  color: #ffffff;
}

.sample-origin {
  font-size: 12px;
  color: rgba(237, 245, 240, 0.72);
  margin-top: 2px;
}

.sample-seal {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 600;
  background: rgba(134, 239, 172, 0.16);
  color: #86efac;
  border: 1px solid rgba(134, 239, 172, 0.35);
}

.sample-code-row {
  margin-top: 14px;
  padding: 9px 12px;
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.22);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: rgba(237, 245, 240, 0.7);
}

.sample-code-row .mono {
  font-size: 13.5px;
  font-weight: 600;
  color: #e8f5ee;
  letter-spacing: 0.08em;
}

.sample-steps {
  margin-top: 12px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.mini-step {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 6px;
  background: rgba(232, 245, 238, 0.1);
  color: rgba(237, 245, 240, 0.88);
}

.metrics-strip {
  margin-top: 28px;
  padding-top: 22px;
  border-top: 1px solid rgba(215, 239, 225, 0.16);
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.metrics-strip strong {
  display: block;
  font-size: 14px;
  color: #ffffff;
}

.metrics-strip span {
  display: block;
  margin-top: 3px;
  font-size: 11.5px;
  color: rgba(237, 245, 240, 0.65);
}

.form-panel {
  flex: 0.92;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 32px;
  background: var(--tr-bg);
}

.form-box {
  width: 100%;
  max-width: 410px;
  background: var(--tr-surface);
  border: 1px solid var(--tr-border);
  border-radius: 16px;
  padding: 32px 32px 28px;
  box-shadow: var(--tr-shadow-sm);
}

.form-top-link {
  margin-bottom: 22px;
}

.public-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 999px;
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  font-size: 12.5px;
  font-weight: 600;
}

.public-pill:hover {
  background: #dcece2;
}

.form-box h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: var(--tr-text);
}

.sub {
  margin: 6px 0 24px;
  color: var(--tr-text-secondary);
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: var(--tr-text-secondary);
  margin-top: 4px;
}

.demo-panel {
  margin-top: 24px;
  padding-top: 18px;
  border-top: 1px solid var(--tr-border);
}

.demo-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--tr-text-muted);
  margin-bottom: 10px;
}

.demo-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.demo-chip {
  text-align: left;
  padding: 9px 11px;
  border-radius: 9px;
  border: 1px solid var(--tr-border);
  background: var(--tr-surface-subtle);
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-family: inherit;
  transition: border-color 0.15s ease, background-color 0.15s ease;
}

.demo-chip:hover,
.demo-chip.selected {
  border-color: var(--tr-pine);
  background: var(--tr-pine-soft);
}

.chip-role {
  font-size: 12px;
  font-weight: 600;
  color: var(--tr-text);
}

.chip-user {
  font-size: 11.5px;
  color: var(--tr-text-secondary);
}

@media (max-width: 960px) {
  .showcase {
    display: none;
  }

  .form-panel {
    padding: 24px 16px;
  }

  .form-box {
    padding: 26px 22px;
  }
}
</style>
