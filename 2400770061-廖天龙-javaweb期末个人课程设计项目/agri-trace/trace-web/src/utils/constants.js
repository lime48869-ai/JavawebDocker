// 批次环节与状态常量，避免各页面重复硬编码
export const STAGE_OPTIONS = [
  { value: 'DRAFT', label: '草稿' },
  { value: 'PLANTED', label: '种植' },
  { value: 'HARVESTED', label: '采摘' },
  { value: 'PROCESSED', label: '加工' },
  { value: 'INSPECTED', label: '质检' },
  { value: 'STORED', label: '仓储' },
  { value: 'SHIPPED', label: '物流' },
  { value: 'SOLD', label: '销售完成' }
]

export const STATUS_OPTIONS = [
  { value: 'DRAFT', label: '草稿' },
  { value: 'ACTIVE', label: '在途' },
  { value: 'FINISHED', label: '已完结' },
  { value: 'RECALLED', label: '已召回' }
]

export const STAGE_LABELS = {
  ...STAGE_OPTIONS.reduce((acc, item) => {
    acc[item.value] = item.label
    return acc
  }, {}),
  PATROL: '智能巡检',
  RECALLED: '批次召回'
}

export const ROLE_LABELS = {
  FARMER: '农户 / 合作社',
  ENTERPRISE: '加工企业',
  REGULATOR: '监管员',
  CONSUMER: '消费者',
  ADMIN: '系统管理员'
}

// 校园配送平台前端地址（跨系统演示联动入口）
export const ORDER_WEB_URL = import.meta.env.VITE_ORDER_WEB_URL || 'http://localhost:5174'
