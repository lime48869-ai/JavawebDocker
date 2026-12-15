<template>
  <div class="timeline-wrap">
    <div v-if="records && records.length" class="ledger-list">
      <div
        v-for="(record, index) in records"
        :key="record.id || index"
        class="ledger-item"
        :class="{ recalled: record.stageType === 'RECALLED', latest: index === records.length - 1 }"
      >
        <div class="ledger-rail">
          <span class="ledger-node" :class="nodeClass(record)"></span>
          <span v-if="index < records.length - 1" class="ledger-line"></span>
        </div>

        <div class="ledger-content">
          <!-- 作用域插槽：父组件可自定义每条环节的渲染 -->
          <slot :record="record" :index="index">
            <div class="record-card">
              <div class="record-top">
                <div class="record-title-row">
                  <StageTag :stage="record.stageType" :status="record.stageType === 'RECALLED' ? 'RECALLED' : ''" />
                  <span class="record-title">{{ record.title }}</span>
                </div>
                <span class="record-time mono">{{ record.recordTime }}</span>
              </div>

              <p v-if="record.content" class="record-body">{{ record.content }}</p>

              <div v-if="record.operatorName || record.location" class="record-meta">
                <span v-if="record.operatorName" class="meta-chip">
                  <el-icon><User /></el-icon>
                  {{ record.operatorName }}
                </span>
                <span v-if="record.location" class="meta-chip">
                  <el-icon><Location /></el-icon>
                  {{ record.location }}
                </span>
              </div>

              <div v-if="imagesOf(record).length" class="record-images">
                <el-image
                  v-for="(img, i) in imagesOf(record)"
                  :key="i"
                  :src="img"
                  :preview-src-list="imagesOf(record)"
                  :initial-index="i"
                  fit="cover"
                  class="record-image"
                />
              </div>
            </div>
          </slot>
        </div>
      </div>
    </div>
    <div v-else class="empty-block">暂无环节记录</div>
  </div>
</template>

<script>
import StageTag from '@/components/StageTag.vue'

/**
 * 溯源档案时间线组件：批次详情与消费者公开查询共用
 * 通过作用域插槽把单条记录暴露给父组件
 */
export default {
  name: 'TraceTimeline',
  components: { StageTag },
  props: {
    records: { type: Array, default: () => [] }
  },
  methods: {
    imagesOf(record) {
      if (!record || !record.imageUrls) return []
      return record.imageUrls.split(',').filter(Boolean)
    },
    nodeClass(record) {
      if (record.stageType === 'RECALLED') return 'node-danger'
      if (record.stageType === 'INSPECTED' || record.stageType === 'PATROL') return 'node-teal'
      if (record.stageType === 'SOLD') return 'node-pine'
      return 'node-moss'
    }
  }
}
</script>

<style scoped>
.timeline-wrap {
  padding: 4px 0;
}

.ledger-list {
  display: flex;
  flex-direction: column;
}

.ledger-item {
  display: flex;
  gap: 16px;
}

.ledger-rail {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 18px;
  flex-shrink: 0;
  padding-top: 16px;
}

.ledger-node {
  width: 11px;
  height: 11px;
  border-radius: 50%;
  border: 2px solid #fff;
  box-shadow: 0 0 0 2px #c8dacd;
  flex-shrink: 0;
}

.node-pine { background: #14452f; box-shadow: 0 0 0 2px #86b39d; }
.node-moss { background: #2e7d5b; box-shadow: 0 0 0 2px #c4dfd1; }
.node-teal { background: #0f766e; box-shadow: 0 0 0 2px #99f6e4; }
.node-danger { background: #dc2626; box-shadow: 0 0 0 2px #fecaca; }

.ledger-line {
  width: 2px;
  flex: 1;
  background: #e4ebe4;
  margin: 4px 0 -16px;
}

.ledger-content {
  flex: 1;
  min-width: 0;
  padding-bottom: 14px;
}

.record-card {
  background: var(--tr-surface-subtle);
  border: 1px solid var(--tr-border);
  border-radius: 10px;
  padding: 14px 16px;
  transition: border-color 0.16s ease, background-color 0.16s ease;
}

.record-card:hover {
  border-color: var(--tr-border-strong);
  background: #ffffff;
}

.ledger-item.recalled .record-card {
  background: #fef7f7;
  border-color: #fecaca;
}

.record-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.record-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.record-title {
  font-weight: 600;
  font-size: 14px;
  color: var(--tr-text);
}

.record-time {
  font-size: 12px;
  color: var(--tr-text-muted);
}

.record-body {
  margin: 9px 0 0;
  font-size: 13.5px;
  line-height: 1.7;
  color: #364940;
}

.record-meta {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
}

.meta-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--tr-text-secondary);
}

.record-images {
  display: flex;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.record-image {
  width: 76px;
  height: 76px;
  border-radius: 8px;
  border: 1px solid var(--tr-border);
  cursor: zoom-in;
}
</style>
