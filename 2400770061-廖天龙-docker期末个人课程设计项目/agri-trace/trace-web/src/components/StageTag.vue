<template>
  <span class="stage-pill" :class="pillClass">
    <span class="dot"></span>
    <span>{{ displayLabel }}</span>
  </span>
</template>

<script>
const STAGE_MAP = {
  DRAFT: { label: '草稿', tone: 'neutral' },
  PLANTED: { label: '种植', tone: 'emerald' },
  HARVESTED: { label: '采摘', tone: 'emerald' },
  PROCESSED: { label: '加工', tone: 'amber' },
  INSPECTED: { label: '质检', tone: 'teal' },
  STORED: { label: '仓储', tone: 'slate' },
  SHIPPED: { label: '物流', tone: 'blue' },
  SOLD: { label: '销售完成', tone: 'pine' },
  PATROL: { label: '智能巡检', tone: 'teal' },
  RECALLED: { label: '已召回', tone: 'danger' }
}

/**
 * 环节状态徽章：统一批次列表、详情、时间线的视觉语义
 */
export default {
  name: 'StageTag',
  props: {
    stage: { type: String, default: '' },
    status: { type: String, default: '' }
  },
  computed: {
    meta() {
      if (this.status === 'RECALLED') return STAGE_MAP.RECALLED
      return STAGE_MAP[this.stage] || { label: this.stage || '—', tone: 'neutral' }
    },
    displayLabel() {
      return this.meta.label
    },
    pillClass() {
      return `tone-${this.meta.tone}`
    }
  }
}
</script>

<style scoped>
.stage-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.4;
  white-space: nowrap;
  border: 1px solid transparent;
}

.stage-pill .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

.tone-pine { background: #e8f3ec; color: #14452f; border-color: #c5dfd0; }
.tone-pine .dot { background: #14452f; }

.tone-emerald { background: #ecfdf5; color: #047857; border-color: #bbf7d0; }
.tone-emerald .dot { background: #10b981; }

.tone-teal { background: #f0fdfa; color: #0f766e; border-color: #99f6e4; }
.tone-teal .dot { background: #14b8a6; }

.tone-blue { background: #eff6ff; color: #1d4ed8; border-color: #bfdbfe; }
.tone-blue .dot { background: #3b82f6; }

.tone-amber { background: #fffbeb; color: #b45309; border-color: #fde68a; }
.tone-amber .dot { background: #d97706; }

.tone-slate { background: #f1f5f9; color: #475569; border-color: #cbd5e1; }
.tone-slate .dot { background: #64748b; }

.tone-neutral { background: #f4f6f4; color: #5c6f65; border-color: #dce3dc; }
.tone-neutral .dot { background: #8fa196; }

.tone-danger { background: #fef2f2; color: #b91c1c; border-color: #fecaca; }
.tone-danger .dot { background: #dc2626; }
</style>
