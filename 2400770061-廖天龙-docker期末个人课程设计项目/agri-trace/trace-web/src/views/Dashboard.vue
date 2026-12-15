<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>溯源监控看板</h2>
        <div class="subtitle">{{ greeting }}，{{ displayName }}（{{ roleName }}）</div>
      </div>
      <div class="flex gap-8">
        <el-button :icon="Refresh" :loading="loading" @click="load">刷新数据</el-button>
        <el-button
          v-if="isEnterprise || isAdmin"
          type="primary"
          :icon="Plus"
          @click="$router.push('/batches/create')"
        >
          新建溯源批次
        </el-button>
      </div>
    </div>

    <!-- 核心 KPI 指标带 -->
    <div class="kpi-grid" v-loading="loading">
      <div class="kpi-card primary">
        <div class="kpi-top">
          <span class="kpi-label">存证批次总数</span>
          <span class="kpi-icon"><el-icon><Box /></el-icon></span>
        </div>
        <div class="kpi-value num">{{ data.totalBatches }}<span class="kpi-unit">批</span></div>
        <div class="kpi-foot">在途 {{ data.activeBatches }} · 已完结 {{ data.finishedBatches }}</div>
      </div>

      <div class="kpi-card">
        <div class="kpi-top">
          <span class="kpi-label">在途流转批次</span>
          <span class="kpi-icon"><el-icon><Odometer /></el-icon></span>
        </div>
        <div class="kpi-value num">{{ data.activeBatches }}<span class="kpi-unit">批</span></div>
        <div class="kpi-foot">按 7 环节顺序推进中</div>
      </div>

      <div class="kpi-card">
        <div class="kpi-top">
          <span class="kpi-label">累计溯源核验</span>
          <span class="kpi-icon amber"><el-icon><Search /></el-icon></span>
        </div>
        <div class="kpi-value num">{{ data.totalQueries }}<span class="kpi-unit">次</span></div>
        <div class="kpi-foot">今日新增核验 {{ data.todayQueries }} 次</div>
      </div>

      <div class="kpi-card" :class="{ alert: data.recalledBatches > 0 }">
        <div class="kpi-top">
          <span class="kpi-label">监管召回冻结</span>
          <span class="kpi-icon danger"><el-icon><Warning /></el-icon></span>
        </div>
        <div class="kpi-value num" :class="{ 'text-danger': data.recalledBatches > 0 }">
          {{ data.recalledBatches }}<span class="kpi-unit">批</span>
        </div>
        <div class="kpi-foot">不合格批次自动冻结流转</div>
      </div>
    </div>

    <!-- ECharts 数据分析双栏 -->
    <div class="charts-grid mt-16">
      <div class="card">
        <div class="section-bar">
          <div>
            <div class="card-title" style="margin: 0">批次环节分布</div>
            <div class="muted" style="font-size: 12px">全平台各阶段在管与完结批次实时统计</div>
          </div>
          <span class="chart-tag">8 阶段状态机</span>
        </div>
        <EChartBox :option="stageChartOption" height="276px" />
      </div>

      <div class="card">
        <div class="section-bar">
          <div>
            <div class="card-title" style="margin: 0">近 7 日新增批次与核验趋势</div>
            <div class="muted" style="font-size: 12px">柱状图表示新增批次，折线面积表示溯源查询量</div>
          </div>
          <span class="chart-tag amber">实时趋势</span>
        </div>
        <EChartBox :option="trendChartOption" height="276px" />
      </div>
    </div>

    <!-- 基础台账规模 + 快捷操作 -->
    <div class="ops-strip mt-16">
      <div class="card base-stats">
        <div class="card-title">基础档案规模</div>
        <div class="mini-stats">
          <div class="mini-stat" @click="$router.push('/products')">
            <span class="mini-num num">{{ data.totalProducts }}</span>
            <span class="mini-label">贵州特色产品</span>
          </div>
          <div class="mini-stat" @click="isAdmin || isFarmer ? $router.push('/bases') : null">
            <span class="mini-num num">{{ data.totalBases }}</span>
            <span class="mini-label">认证种植基地</span>
          </div>
          <div class="mini-stat" @click="isAdmin ? $router.push('/users') : null">
            <span class="mini-num num">{{ data.totalUsers }}</span>
            <span class="mini-label">平台协作账号</span>
          </div>
        </div>
      </div>

      <div class="card quick-panel">
        <div class="card-title">高频业务入口</div>
        <div class="quick-links">
          <el-button v-if="isEnterprise || isAdmin" type="primary" plain :icon="Plus" @click="$router.push('/batches/create')">
            新建批次
          </el-button>
          <el-button v-if="isRegulator || isAdmin" plain :icon="Stamp" @click="$router.push('/inspections')">
            待质检批次
          </el-button>
          <el-button v-if="isEnterprise || isAdmin" plain :icon="Van" @click="$router.push('/logistics')">
            冷链物流登记
          </el-button>
          <el-button plain :icon="Search" @click="openTrace">
            打开公开溯源页
          </el-button>
          <el-button v-if="isAdmin" plain :icon="User" @click="$router.push('/users')">
            用户与角色
          </el-button>
        </div>
      </div>
    </div>

    <!-- 最新溯源批次 -->
    <div class="card mt-16">
      <div class="section-bar">
        <div class="card-title" style="margin: 0">最新存证批次</div>
        <el-button text type="primary" @click="$router.push('/batches')">查看全部批次</el-button>
      </div>
      <el-table :data="data.recentBatches" size="default" class="clickable-table" @row-click="goDetail">
        <el-table-column prop="productName" label="农产品" min-width="210">
          <template #default="{ row }">
            <div class="prod-row">
              <img v-if="row.coverUrl" :src="row.coverUrl" :alt="row.productName" class="prod-thumb" />
              <div v-else class="prod-thumb empty-thumb"><el-icon><Goods /></el-icon></div>
              <div>
                <div class="prod-name">{{ row.productName }}</div>
                <div class="mono prod-batch">{{ row.batchNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="traceCode" label="17 位溯源码" width="195">
          <template #default="{ row }">
            <span class="mono code-chip">{{ row.traceCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="baseName" label="产地基地" min-width="180" show-overflow-tooltip />
        <el-table-column label="当前环节" width="120">
          <template #default="{ row }">
            <StageTag :stage="row.currentStage" :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="规模" width="110" align="right">
          <template #default="{ row }">
            <span class="num">{{ row.quantity }} {{ row.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="建档时间" width="165" />
      </el-table>
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue'
import { mapGetters } from 'vuex'
import { Refresh, Plus, Search, Stamp, Van, User, Box, Odometer, Warning, Goods } from '@element-plus/icons-vue'
import { getOverview } from '@/api/dashboard'
import StageTag from '@/components/StageTag.vue'
import EChartBox from '@/components/EChartBox.vue'

export default {
  name: 'Dashboard',
  components: { StageTag, EChartBox, Box, Odometer, Search, Warning, Goods },
  data() {
    return {
      Refresh: markRaw(Refresh),
      Plus: markRaw(Plus),
      Search: markRaw(Search),
      Stamp: markRaw(Stamp),
      Van: markRaw(Van),
      User: markRaw(User),
      loading: false,
      data: {
        totalBatches: 0,
        activeBatches: 0,
        finishedBatches: 0,
        recalledBatches: 0,
        totalProducts: 0,
        totalBases: 0,
        totalUsers: 0,
        totalQueries: 0,
        todayQueries: 0,
        stageStats: [],
        recentBatches: [],
        trends: []
      }
    }
  },
  computed: {
    ...mapGetters(['displayName', 'roleName', 'isAdmin', 'isEnterprise', 'isRegulator', 'isFarmer']),
    greeting() {
      const h = new Date().getHours()
      if (h < 11) return '上午好'
      if (h < 14) return '中午好'
      if (h < 18) return '下午好'
      return '晚上好'
    },
    stageChartOption() {
      const items = this.data.stageStats || []
      return {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          backgroundColor: '#14221b',
          borderWidth: 0,
          textStyle: { color: '#fff', fontSize: 12 }
        },
        grid: { left: 62, right: 28, top: 12, bottom: 18 },
        xAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#edf1ed' } },
          axisLabel: { color: '#7c8f84', fontSize: 11 }
        },
        yAxis: {
          type: 'category',
          inverse: true,
          data: items.map(s => s.stageName),
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#394c42', fontSize: 12.5, fontWeight: 500 }
        },
        series: [
          {
            name: '批次数',
            type: 'bar',
            barWidth: 14,
            data: items.map(s => ({
              value: s.count,
              itemStyle: {
                borderRadius: [0, 7, 7, 0],
                color: s.stage === 'SOLD' ? '#14452f' : s.stage === 'INSPECTED' ? '#0f766e' : '#2e7d5b'
              }
            })),
            label: { show: true, position: 'right', color: '#14221b', fontSize: 12, fontWeight: 600 }
          }
        ]
      }
    },
    trendChartOption() {
      const list = this.data.trends || []
      return {
        tooltip: {
          trigger: 'axis',
          backgroundColor: '#14221b',
          borderWidth: 0,
          textStyle: { color: '#fff', fontSize: 12 }
        },
        legend: {
          top: 0,
          right: 6,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#53665c', fontSize: 12 }
        },
        grid: { left: 36, right: 24, top: 36, bottom: 26 },
        xAxis: {
          type: 'category',
          data: list.map(t => t.date),
          axisLine: { lineStyle: { color: '#dce3dc' } },
          axisTick: { show: false },
          axisLabel: { color: '#53665c', fontSize: 12 }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#edf1ed' } },
          axisLabel: { color: '#7c8f84', fontSize: 11 }
        },
        series: [
          {
            name: '新增批次',
            type: 'bar',
            barMaxWidth: 20,
            data: list.map(t => t.batches),
            itemStyle: { color: '#14452f', borderRadius: [5, 5, 0, 0] }
          },
          {
            name: '溯源查询',
            type: 'line',
            smooth: true,
            symbolSize: 7,
            data: list.map(t => t.queries),
            itemStyle: { color: '#d97706' },
            lineStyle: { width: 2.5, color: '#d97706' },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(217, 119, 6, 0.22)' },
                  { offset: 1, color: 'rgba(217, 119, 6, 0.01)' }
                ]
              }
            }
          }
        ]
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
        this.data = await getOverview()
      } finally {
        this.loading = false
      }
    },
    goDetail(row) {
      this.$router.push(`/batches/${row.id}`)
    },
    openTrace() {
      window.open('/trace', '_blank')
    }
  }
}
</script>

<style scoped>
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.kpi-card {
  background: var(--tr-surface);
  border: 1px solid var(--tr-border);
  border-radius: var(--tr-radius);
  padding: 18px 20px;
  box-shadow: var(--tr-shadow-xs);
}

.kpi-card.primary {
  background: #14452f;
  border-color: #14452f;
  color: #ffffff;
}

.kpi-card.primary .kpi-label,
.kpi-card.primary .kpi-foot,
.kpi-card.primary .kpi-unit {
  color: rgba(237, 245, 240, 0.78);
}

.kpi-card.primary .kpi-value {
  color: #ffffff;
}

.kpi-card.primary .kpi-icon {
  background: rgba(255, 255, 255, 0.14);
  color: #e8f5ee;
}

.kpi-card.alert {
  border-color: #fecaca;
}

.kpi-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.kpi-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--tr-text-secondary);
}

.kpi-icon {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
}

.kpi-icon.amber {
  background: var(--tr-amber-soft);
  color: var(--tr-amber);
}

.kpi-icon.danger {
  background: var(--tr-danger-soft);
  color: var(--tr-danger);
}

.kpi-value {
  margin-top: 12px;
  font-size: 30px;
  font-weight: 700;
  line-height: 1.1;
  letter-spacing: -0.02em;
  color: var(--tr-text);
}

.kpi-unit {
  font-size: 13px;
  font-weight: 400;
  color: var(--tr-text-muted);
  margin-left: 4px;
}

.kpi-foot {
  margin-top: 8px;
  font-size: 12px;
  color: var(--tr-text-muted);
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1.18fr;
  gap: 16px;
}

.chart-tag {
  font-size: 11.5px;
  font-weight: 600;
  padding: 3px 9px;
  border-radius: 999px;
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
}

.chart-tag.amber {
  background: var(--tr-amber-soft);
  color: var(--tr-amber);
}

.ops-strip {
  display: grid;
  grid-template-columns: 1fr 1.18fr;
  gap: 16px;
}

.mini-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.mini-stat {
  padding: 14px 12px;
  border-radius: 10px;
  background: var(--tr-surface-subtle);
  border: 1px solid var(--tr-border);
  text-align: center;
  cursor: pointer;
  transition: border-color 0.16s ease, background-color 0.16s ease;
}

.mini-stat:hover {
  border-color: var(--tr-pine);
  background: var(--tr-pine-soft);
}

.mini-num {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: var(--tr-pine);
}

.mini-label {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--tr-text-secondary);
}

.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.quick-links .el-button {
  margin-left: 0;
}

.prod-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.prod-thumb {
  width: 44px;
  height: 36px;
  border-radius: 7px;
  object-fit: cover;
  border: 1px solid var(--tr-border);
  flex-shrink: 0;
}

.empty-thumb {
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  display: flex;
  align-items: center;
  justify-content: center;
}

.prod-name {
  font-weight: 600;
  color: var(--tr-text);
  line-height: 1.3;
}

.prod-batch {
  font-size: 11.5px;
  color: var(--tr-text-muted);
  margin-top: 2px;
}

.code-chip {
  font-size: 12.5px;
  color: var(--tr-pine);
  background: var(--tr-pine-soft);
  padding: 3px 8px;
  border-radius: 6px;
}

.clickable-table :deep(.el-table__row) {
  cursor: pointer;
}

@media (max-width: 1120px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-grid,
  .ops-strip {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}
</style>
