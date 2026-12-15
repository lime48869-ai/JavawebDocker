<template>
  <div ref="chartEl" class="echart-box" :style="{ height: height }"></div>
</template>

<script>
import * as echarts from 'echarts'

/**
 * 通用 ECharts 容器组件（选项式 API + ResizeObserver 自适应）
 */
export default {
  name: 'EChartBox',
  props: {
    option: { type: Object, required: true },
    height: { type: String, default: '280px' }
  },
  data() {
    return {
      chart: null,
      resizeObserver: null
    }
  },
  watch: {
    option: {
      deep: true,
      handler(val) {
        if (this.chart && val) {
          this.chart.setOption(val, true)
        }
      }
    }
  },
  mounted() {
    this.initChart()
  },
  beforeUnmount() {
    if (this.resizeObserver) {
      this.resizeObserver.disconnect()
      this.resizeObserver = null
    }
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    initChart() {
      if (!this.$refs.chartEl) return
      this.chart = echarts.init(this.$refs.chartEl)
      if (this.option) {
        this.chart.setOption(this.option)
      }
      if (typeof ResizeObserver !== 'undefined') {
        this.resizeObserver = new ResizeObserver(() => {
          if (this.chart) this.chart.resize()
        })
        this.resizeObserver.observe(this.$refs.chartEl)
      }
    }
  }
}
</script>

<style scoped>
.echart-box {
  width: 100%;
  min-height: 200px;
}
</style>
