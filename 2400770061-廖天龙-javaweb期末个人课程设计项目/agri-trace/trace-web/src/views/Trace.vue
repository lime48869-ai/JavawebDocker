<template>
  <div class="trace-page">
    <!-- 顶部通栏 -->
    <header class="nav">
      <div class="nav-inner">
        <router-link to="/trace" class="logo-box" @click="resetView">
          <svg viewBox="0 0 36 36" width="30" height="30" fill="none">
            <rect width="36" height="36" rx="9" fill="#14452f" />
            <path d="M18 9C22.2 12.2 24.5 15.6 24.5 20.1C24.5 23.7 21.6 26.5 18 26.5C14.4 26.5 11.5 23.7 11.5 20.1C11.5 15.6 13.8 12.2 18 9Z" fill="#e8f5ee" />
            <path d="M18 14.5V25.5M18 19.5L21.5 16.8M18 22.2L14.8 19.6" stroke="#14452f" stroke-width="1.8" stroke-linecap="round" />
          </svg>
          <div>
            <span class="logo-title">黔源溯</span>
            <span class="logo-sub">贵州山地农产品溯源核验</span>
          </div>
        </router-link>
        <div class="nav-actions">
          <a :href="orderWebUrl" target="_blank" rel="noopener" class="nav-link hide-sm">校园配送平台</a>
          <router-link v-if="isLogin" to="/dashboard" class="nav-btn">进入工作台</router-link>
          <router-link v-else to="/login" class="nav-btn">监管 / 企业登录</router-link>
        </div>
      </div>
    </header>

    <!-- 顶部等高线核验横幅 -->
    <section class="hero">
      <svg class="hero-topo" viewBox="0 0 1440 320" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
        <g fill="none" stroke="rgba(220, 242, 229, 0.09)" stroke-width="1.2">
          <path d="M-40 120 C260 40, 560 190, 920 110 C1140 60, 1290 130, 1480 85" />
          <path d="M-40 185 C280 105, 590 250, 950 175 C1160 130, 1310 195, 1480 150" />
          <path d="M-40 255 C300 175, 620 315, 980 240 C1190 195, 1340 255, 1480 215" />
        </g>
      </svg>

      <div class="hero-inner">
        <h1>一码验真，直抵黔山产地</h1>
        <p class="hero-sub">输入商品包装涂层下的 17 位溯源码，或从校园配送订单一键持票跳转核验全链路档案</p>

        <div class="search-shell">
          <el-input
            v-model.trim="code"
            size="large"
            placeholder="输入 17 位溯源码，例如 GZ202609180001231"
            clearable
            maxlength="24"
            @keyup.enter="handleQuery()"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="query-btn" :loading="loading" @click="handleQuery()">
            核验溯源
          </el-button>
        </div>

        <div class="samples">
          <span class="samples-label">演示批次：</span>
          <button
            v-for="s in samples"
            :key="s.code"
            type="button"
            class="sample-pill"
            @click="applySample(s.code)"
          >
            {{ s.label }}
          </button>
        </div>
      </div>
    </section>

    <main class="content">
      <!-- 1. 已通过核验：数字溯源护照 -->
      <template v-if="result && !result.needProof">
        <div class="verify-ribbon" :class="result.status === 'RECALLED' ? 'danger' : 'verified'">
          <div class="ribbon-left">
            <el-icon v-if="result.status === 'RECALLED'"><WarningFilled /></el-icon>
            <el-icon v-else><CircleCheckFilled /></el-icon>
            <span>{{ verificationBannerText }}</span>
          </div>
          <span class="mono ribbon-count">累计查验 {{ result.queryCount }} 次</span>
        </div>

        <div class="card passport-head">
          <div class="passport-product">
            <img v-if="result.coverUrl" :src="result.coverUrl" :alt="result.productName" class="passport-cover" />
            <div v-else class="passport-cover cover-fallback">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="passport-meta">
              <div class="passport-title-row">
                <h2>{{ result.productName }}</h2>
                <StageTag :stage="result.currentStage" :status="result.status" />
              </div>
              <div class="passport-spec">
                {{ result.categoryName }} · {{ result.spec || '标准规格' }} · 生产日期 {{ result.produceDate }}
              </div>
              <div class="passport-code-bar">
                <span class="code-tag">17 位溯源码</span>
                <span class="mono code-text">{{ result.traceCode }}</span>
                <button type="button" class="copy-mini" @click="copyCode">复制</button>
              </div>
            </div>
          </div>

          <div class="qr-card">
            <img :src="qrUrl" alt="溯源码二维码" />
            <a :href="qrUrl" :download="`${result.traceCode}.png`">下载高清码</a>
          </div>
        </div>

        <el-alert
          v-if="result.status === 'RECALLED'"
          type="error"
          show-icon
          :closable="false"
          title="监管警示：该批次已被召回，请勿食用"
          :description="result.remark || '如已通过校园配送平台购买，系统已同步冻结相关批次，请联系客服退换。'"
          class="mt-16"
        />

        <!-- 7 环节进度条 -->
        <div class="card mt-16">
          <div class="section-heading">全链路流转进度</div>
          <div class="stage-ribbon">
            <div
              v-for="(step, idx) in stageSteps"
              :key="step.value"
              class="ribbon-step"
              :class="stepState(idx)"
            >
              <span class="step-idx">{{ idx + 1 }}</span>
              <span class="step-name">{{ step.label }}</span>
            </div>
          </div>
        </div>

        <!-- 四维档案摘要 -->
        <div class="facts-grid mt-16">
          <div class="card fact-box">
            <span class="fact-label">产地基地</span>
            <strong class="fact-value">{{ result.baseName || '—' }}</strong>
            <span class="fact-sub">{{ result.baseLocation || '贵州省产地认证基地' }}</span>
          </div>
          <div class="card fact-box">
            <span class="fact-label">生产企业</span>
            <strong class="fact-value">{{ result.producerOrg || '—' }}</strong>
            <span class="fact-sub mono">批次 {{ result.batchNo }}</span>
          </div>
          <div class="card fact-box">
            <span class="fact-label">批次规模</span>
            <strong class="fact-value num">{{ result.quantity }} {{ result.unit }}</strong>
            <span class="fact-sub">当前状态：{{ result.statusName }}</span>
          </div>
          <div class="card fact-box">
            <span class="fact-label">质检结论</span>
            <strong class="fact-value" :class="passTextClass">{{ inspectionSummary }}</strong>
            <span class="fact-sub">登记报告 {{ result.inspections.length }} 份</span>
          </div>
        </div>

        <!-- 全链路时间线 -->
        <div class="card mt-16">
          <div class="section-heading">全链路环节存证（{{ result.records.length }} 条）</div>
          <TraceTimeline :records="result.records" />
        </div>

        <!-- 质检报告 -->
        <div v-if="result.inspections.length" class="card mt-16">
          <div class="section-heading">质量安全检验报告</div>
          <el-table :data="result.inspections" size="default">
            <el-table-column prop="inspectDate" label="检测日期" width="120" />
            <el-table-column prop="inspectItem" label="检测项目" min-width="190" />
            <el-table-column label="判定结论" width="100">
              <template #default="{ row }">
                <el-tag :type="row.result === 'PASS' ? 'success' : 'danger'" effect="light" size="small">
                  {{ row.resultName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="inspectorName" label="检测人员" width="130" />
            <el-table-column prop="remark" label="检测说明" min-width="220" show-overflow-tooltip />
          </el-table>
        </div>

        <!-- 冷链物流 -->
        <div v-if="result.logistics.length" class="card mt-16">
          <div class="section-heading">冷链运输记录</div>
          <el-table :data="result.logistics" size="default">
            <el-table-column prop="carrier" label="承运商" width="130" />
            <el-table-column prop="trackingNo" label="运单号" width="180">
              <template #default="{ row }"><span class="mono">{{ row.trackingNo }}</span></template>
            </el-table-column>
            <el-table-column prop="fromLocation" label="起运地" min-width="140" />
            <el-table-column prop="toLocation" label="目的地" min-width="150" />
            <el-table-column prop="shipTime" label="发货时间" width="170" />
            <el-table-column label="状态" width="95">
              <template #default="{ row }">
                <el-tag :type="row.status === 'DELIVERED' ? 'success' : 'warning'" effect="light" size="small">
                  {{ row.statusName }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </template>

      <!-- 2. 未通过购买校验：涂层防伪与跨站核验引导卡 -->
      <div v-else-if="result && result.needProof" class="card proof-card">
        <div class="proof-shield" aria-hidden="true">
          <svg viewBox="0 0 48 48" width="44" height="44" fill="none">
            <path d="M24 5L39 11V23C39 33 32.5 40.5 24 43C15.5 40.5 9 33 9 23V11L24 5Z" fill="#edf5f0" stroke="#14452f" stroke-width="2.2" />
            <rect x="18" y="22" width="12" height="10" rx="2" fill="#14452f" />
            <path d="M20.5 22V18.5C20.5 16.6 22.1 15 24 15C25.9 15 27.5 16.6 27.5 18.5V22" stroke="#14452f" stroke-width="2.2" stroke-linecap="round" />
          </svg>
        </div>
        <h3>完整溯源档案受购买凭证保护</h3>
        <p class="proof-desc">
          为防止包装溯源码被拍照传播后遭批量盗查，完整生产、质检与冷链记录仅对已购消费者（凭销售平台签发 HMAC 票据）或监管人员开放。
        </p>

        <div class="proof-code-badge">
          <span>待核验溯源码</span>
          <strong class="mono">{{ result.traceCode }}</strong>
        </div>

        <div class="proof-steps">
          <div class="step">
            <span class="no">1</span>
            <div>
              <strong>方式一 · 通过校园配送平台订单一键跳转</strong>
              <p>登录「黔鲜校园」，打开已购订单点击商品溯源码 →「前往溯源平台查看完整官方档案」，系统将自动签发 5 分钟有效凭证。</p>
            </div>
          </div>
          <div class="step">
            <span class="no">2</span>
            <div>
              <strong>方式二 · 监管 / 管理员通道核验</strong>
              <p>使用监管员（<span class="mono">reg_gov</span>）或管理员（<span class="mono">admin</span>）账号登录后，可直接核验任意批次全链路档案。</p>
            </div>
          </div>
        </div>

        <div class="proof-actions">
          <a :href="orderWebUrl" target="_blank" rel="noopener">
            <el-button type="primary" size="large">前往校园配送平台下单体验</el-button>
          </a>
          <el-button size="large" @click="goStaffLogin">以监管员账号登录核验</el-button>
        </div>
      </div>

      <!-- 3. 默认落地：贵州山地特色存证批次橱窗 -->
      <div v-else class="showcase-section">
        <div class="showcase-head">
          <div>
            <div class="section-heading" style="margin-bottom: 4px">贵州山地特色溯源存证批次</div>
            <p class="muted" style="margin: 0">
              点击任意批次核验溯源；若当前未登录监管账号，将展示涂层防伪凭证保护机制
            </p>
          </div>
          <span class="security-note">
            <el-icon><Lock /></el-icon>
            {{ isStaff ? '当前为监管/管理员视角，可直接查验完整档案' : '防盗查保护已启用 · 支持校园订单持票免登核验' }}
          </span>
        </div>

        <div class="hot-grid">
          <article
            v-for="item in hot"
            :key="item.id"
            class="card hot-card"
            @click="applySample(item.traceCode)"
          >
            <div class="hot-cover-wrap">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.productName" class="hot-cover" />
              <div v-else class="hot-cover cover-fallback"><el-icon><Goods /></el-icon></div>
              <div class="hot-badge">
                <StageTag :stage="item.currentStage" :status="item.status" />
              </div>
            </div>
            <div class="hot-body">
              <div class="hot-name">{{ item.productName }}</div>
              <div class="hot-origin">{{ item.baseName }}</div>
              <div class="hot-footer">
                <span class="mono hot-code">{{ item.traceCode }}</span>
                <span class="hot-date">{{ item.produceDate }}</span>
              </div>
            </div>
          </article>
          <div v-if="!hot.length" class="empty-block" style="grid-column: 1 / -1">暂无批次数据</div>
        </div>
      </div>
    </main>

    <footer class="footer">
      黔源溯 · 贵州山地特色农产品质量安全溯源平台 · 独立部署并通过 17 位溯源码与校园配送平台协作
    </footer>
  </div>
</template>

<script>
import { Search, CircleCheckFilled, WarningFilled, Goods, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { mapGetters } from 'vuex'
import { queryTrace, hotBatches } from '@/api/trace'
import { STAGE_OPTIONS, ORDER_WEB_URL } from '@/utils/constants'
import TraceTimeline from '@/components/TraceTimeline.vue'
import StageTag from '@/components/StageTag.vue'

export default {
  name: 'Trace',
  components: { TraceTimeline, StageTag, Search, CircleCheckFilled, WarningFilled, Goods, Lock },
  data() {
    return {
      orderWebUrl: ORDER_WEB_URL,
      code: '',
      ticket: '',
      loading: false,
      result: null,
      hot: [],
      stageSteps: STAGE_OPTIONS.filter(s => s.value !== 'DRAFT'),
      samples: [
        { label: '修文猕猴桃 · 全链完结', code: 'GZ202609180001231' },
        { label: '都匀毛尖 · 冷链在途', code: 'GZ202609220004565' },
        { label: '盘州刺梨 · 质检合格', code: 'GZ202609250007890' },
        { label: '遵义朝天椒 · 不合格召回', code: 'GZ202610080000344' }
      ]
    }
  },
  computed: {
    ...mapGetters(['isLogin', 'isAdmin', 'isRegulator']),
    isStaff() {
      return this.isAdmin || this.isRegulator
    },
    qrUrl() {
      return this.result ? `/api/trace/qrcode/${this.result.traceCode}?size=220` : ''
    },
    verificationBannerText() {
      if (!this.result) return ''
      if (this.result.status === 'RECALLED') return '该批次已被监管部门召回并冻结流通'
      const map = {
        TICKET: '已通过「黔鲜校园」购买凭证（HMAC-SHA256）跨站核验 · 溯源档案真实有效',
        STAFF: '监管 / 管理员官方核验通道 · 完整生产与质检档案已解锁',
        SERVICE: '内部受信服务通道核验通过',
        PUBLIC: '公开核验模式 · 全链路档案已加载'
      }
      return map[this.result.verifiedBy] || '溯源码校验位与全链路存证核验通过'
    },
    inspectionSummary() {
      if (!this.result || !this.result.inspections.length) return '暂未检出报告'
      const failed = this.result.inspections.filter(i => i.result === 'FAIL')
      return failed.length ? '存在不合格项' : '全部检测合格'
    },
    passTextClass() {
      return this.inspectionSummary === '全部检测合格' ? 'text-primary' : 'text-danger'
    },
    currentStageIndex() {
      if (!this.result) return -1
      return this.stageSteps.findIndex(s => s.value === this.result.currentStage)
    }
  },
  watch: {
    '$route.params.code'(val) {
      if (val && val !== this.code) {
        this.code = val
        this.ticket = this.$route.query.ticket || ''
        this.handleQuery()
      }
    }
  },
  mounted() {
    this.loadHot()
    if (this.$route.params.code) {
      this.code = this.$route.params.code
      this.ticket = this.$route.query.ticket || ''
      this.handleQuery()
    }
  },
  methods: {
    stepState(idx) {
      if (!this.result) return ''
      if (this.result.status === 'RECALLED' && idx === this.currentStageIndex) return 'error'
      if (this.result.currentStage === 'SOLD' || idx < this.currentStageIndex) return 'done'
      if (idx === this.currentStageIndex) return 'current'
      return 'todo'
    },
    async handleQuery() {
      if (!this.code) {
        ElMessage.warning('请输入 17 位溯源码')
        return
      }
      this.loading = true
      try {
        const activeTicket = this.$route.params.code === this.code ? (this.ticket || this.$route.query.ticket || '') : ''
        this.result = await queryTrace(this.code, activeTicket)
        const targetQuery = activeTicket ? { ticket: activeTicket } : {}
        if (this.$route.params.code !== this.code) {
          this.$router.replace({ path: `/trace/${this.code}`, query: targetQuery })
        }
      } catch (e) {
        this.result = null
      } finally {
        this.loading = false
      }
    },
    applySample(code) {
      this.ticket = ''
      this.code = code
      this.handleQuery()
    },
    resetView() {
      this.code = ''
      this.ticket = ''
      this.result = null
    },
    copyCode() {
      if (!this.result) return
      if (navigator.clipboard) {
        navigator.clipboard.writeText(this.result.traceCode).then(() => ElMessage.success('溯源码已复制'))
      }
    },
    goStaffLogin() {
      this.$router.push({ path: '/login', query: { redirect: this.$route.fullPath } })
    },
    async loadHot() {
      try {
        this.hot = await hotBatches(6)
      } catch (e) {
        this.hot = []
      }
    }
  }
}
</script>

<style scoped>
.trace-page {
  min-height: 100vh;
  background: var(--tr-bg);
  display: flex;
  flex-direction: column;
}

.nav {
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--tr-border);
  position: sticky;
  top: 0;
  z-index: 20;
}

.nav-inner {
  max-width: 1120px;
  margin: 0 auto;
  height: 62px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-title {
  font-weight: 700;
  font-size: 16px;
  color: var(--tr-text);
  margin-right: 8px;
}

.logo-sub {
  font-size: 12px;
  color: var(--tr-text-muted);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.nav-link {
  font-size: 13px;
  color: var(--tr-text-secondary);
  font-weight: 500;
}

.nav-btn {
  padding: 7px 14px;
  border-radius: 8px;
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  font-size: 13px;
  font-weight: 600;
}

.nav-btn:hover {
  background: #dcece2;
}

.hero {
  background: #0f3021;
  color: #ffffff;
  padding: 52px 20px 64px;
  position: relative;
  overflow: hidden;
}

.hero-topo {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.hero-inner {
  position: relative;
  z-index: 1;
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}

.hero h1 {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.hero-sub {
  margin: 12px 0 26px;
  font-size: 14px;
  color: rgba(237, 245, 240, 0.78);
  line-height: 1.65;
}

.search-shell {
  display: flex;
  gap: 10px;
  background: rgba(255, 255, 255, 0.1);
  padding: 8px;
  border-radius: 14px;
  border: 1px solid rgba(232, 245, 238, 0.18);
  backdrop-filter: blur(8px);
}

.search-shell :deep(.el-input__wrapper) {
  border-radius: 9px;
  box-shadow: none !important;
}

.query-btn {
  padding: 0 24px;
  border-radius: 9px;
  background: #d97706;
  border-color: #d97706;
  font-weight: 600;
}

.query-btn:hover {
  background: #b45309;
  border-color: #b45309;
}

.samples {
  margin-top: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

.samples-label {
  font-size: 12px;
  color: rgba(237, 245, 240, 0.65);
}

.sample-pill {
  border: 1px solid rgba(232, 245, 238, 0.25);
  background: rgba(255, 255, 255, 0.08);
  color: #edf5f0;
  font-size: 12px;
  padding: 4px 11px;
  border-radius: 999px;
  cursor: pointer;
  font-family: inherit;
  transition: background-color 0.15s ease, border-color 0.15s ease;
}

.sample-pill:hover {
  background: rgba(255, 255, 255, 0.18);
  border-color: rgba(232, 245, 238, 0.5);
}

.content {
  max-width: 1120px;
  width: 100%;
  margin: -30px auto 0;
  padding: 0 20px 48px;
  position: relative;
  z-index: 2;
  flex: 1;
}

.verify-ribbon {
  border-radius: 12px;
  padding: 12px 18px;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  font-size: 13px;
  font-weight: 600;
}

.verify-ribbon.verified {
  background: #ecfdf5;
  color: #065f46;
  border: 1px solid #a7f3d0;
}

.verify-ribbon.danger {
  background: #fef2f2;
  color: #991b1b;
  border: 1px solid #fecaca;
}

.ribbon-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ribbon-count {
  font-size: 12px;
  opacity: 0.85;
}

.passport-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}

.passport-product {
  display: flex;
  align-items: center;
  gap: 18px;
  flex: 1;
  min-width: 260px;
}

.passport-cover {
  width: 112px;
  height: 86px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid var(--tr-border);
  flex-shrink: 0;
}

.cover-fallback {
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.passport-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.passport-title-row h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
}

.passport-spec {
  margin-top: 6px;
  font-size: 13px;
  color: var(--tr-text-secondary);
}

.passport-code-bar {
  margin-top: 10px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 10px;
  border-radius: 8px;
  background: var(--tr-surface-subtle);
  border: 1px solid var(--tr-border);
}

.code-tag {
  font-size: 11.5px;
  color: var(--tr-text-muted);
}

.code-text {
  font-size: 14px;
  font-weight: 700;
  color: var(--tr-pine);
}

.copy-mini {
  border: none;
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  font-size: 11.5px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 5px;
  cursor: pointer;
}

.qr-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 10px;
  border-radius: 12px;
  background: var(--tr-surface-subtle);
  border: 1px solid var(--tr-border);
}

.qr-card img {
  width: 88px;
  height: 88px;
  border-radius: 6px;
  background: #fff;
}

.qr-card a {
  font-size: 11.5px;
  font-weight: 600;
}

.section-heading {
  font-size: 15px;
  font-weight: 700;
  color: var(--tr-text);
  margin-bottom: 14px;
}

.stage-ribbon {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.ribbon-step {
  padding: 10px 8px;
  border-radius: 10px;
  border: 1px solid var(--tr-border);
  background: var(--tr-surface-subtle);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--tr-text-muted);
}

.ribbon-step .step-idx {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #e2e8e2;
  color: var(--tr-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
}

.ribbon-step.done {
  background: var(--tr-pine-soft);
  border-color: #c5dfd0;
  color: var(--tr-pine);
}

.ribbon-step.done .step-idx {
  background: var(--tr-pine);
  color: #ffffff;
}

.ribbon-step.current {
  background: #14452f;
  border-color: #14452f;
  color: #ffffff;
}

.ribbon-step.current .step-idx {
  background: #fbbf24;
  color: #14221b;
}

.ribbon-step.error {
  background: #fef2f2;
  border-color: #fecaca;
  color: #b91c1c;
}

.ribbon-step.error .step-idx {
  background: #dc2626;
  color: #ffffff;
}

.facts-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.fact-box {
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 16px 18px;
}

.fact-label {
  font-size: 12px;
  color: var(--tr-text-muted);
}

.fact-value {
  font-size: 15px;
  color: var(--tr-text);
}

.fact-sub {
  font-size: 12px;
  color: var(--tr-text-secondary);
}

/* 购买凭证引导卡 */
.proof-card {
  max-width: 660px;
  margin: 12px auto 0;
  padding: 36px 36px 32px;
  text-align: center;
}

.proof-shield {
  display: flex;
  justify-content: center;
  margin-bottom: 14px;
}

.proof-card h3 {
  margin: 0;
  font-size: 21px;
  font-weight: 700;
}

.proof-desc {
  margin: 10px 0 20px;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--tr-text-secondary);
}

.proof-code-badge {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  border-radius: 10px;
  background: var(--tr-pine-soft);
  border: 1px solid #c5dfd0;
  margin-bottom: 20px;
  font-size: 12.5px;
  color: var(--tr-text-secondary);
}

.proof-code-badge strong {
  font-size: 15px;
  color: var(--tr-pine);
  letter-spacing: 0.06em;
}

.proof-steps {
  text-align: left;
  background: var(--tr-surface-subtle);
  border: 1px solid var(--tr-border);
  border-radius: 12px;
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.proof-steps .step {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.proof-steps .no {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--tr-pine);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.proof-steps strong {
  font-size: 13.5px;
  color: var(--tr-text);
}

.proof-steps p {
  margin: 4px 0 0;
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--tr-text-secondary);
}

.proof-actions {
  margin-top: 22px;
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

/* 特色批次橱窗 */
.showcase-section {
  padding-top: 44px;
}

.showcase-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.security-note {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 500;
  padding: 5px 12px;
  border-radius: 999px;
  background: var(--tr-surface);
  border: 1px solid var(--tr-border);
  color: var(--tr-text-secondary);
}

.hot-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.hot-card {
  padding: 0;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.hot-card:hover {
  transform: translateY(-3px);
  border-color: var(--tr-pine);
  box-shadow: var(--tr-shadow-md);
}

.hot-cover-wrap {
  position: relative;
  aspect-ratio: 16 / 10;
  background: var(--tr-surface-subtle);
  overflow: hidden;
}

.hot-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.hot-badge {
  position: absolute;
  top: 10px;
  right: 10px;
}

.hot-body {
  padding: 14px 16px 16px;
}

.hot-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--tr-text);
}

.hot-origin {
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--tr-text-secondary);
}

.hot-footer {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--tr-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
}

.hot-code {
  color: var(--tr-pine);
  font-weight: 600;
}

.hot-date {
  color: var(--tr-text-muted);
}

.footer {
  text-align: center;
  padding: 22px 16px;
  font-size: 12px;
  color: var(--tr-text-muted);
  border-top: 1px solid var(--tr-border);
  background: var(--tr-surface);
}

@media (max-width: 900px) {
  .hot-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .facts-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stage-ribbon {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 600px) {
  .hide-sm,
  .logo-sub {
    display: none;
  }

  .hero {
    padding: 36px 16px 50px;
  }

  .hero h1 {
    font-size: 24px;
  }

  .search-shell {
    flex-direction: column;
  }

  .hot-grid,
  .facts-grid {
    grid-template-columns: 1fr;
  }

  .stage-ribbon {
    grid-template-columns: repeat(2, 1fr);
  }

  .proof-card {
    padding: 24px 18px;
  }
}
</style>
