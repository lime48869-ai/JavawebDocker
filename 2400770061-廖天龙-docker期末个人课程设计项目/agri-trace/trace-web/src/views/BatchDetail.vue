<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <div class="flex gap-8">
        <el-button :icon="Back" circle @click="$router.push('/batches')" />
        <div>
          <h2>批次详情</h2>
          <div class="subtitle" v-if="batch">批次号 {{ batch.batchNo }} · 创建于 {{ batch.createdAt }}</div>
        </div>
      </div>
      <div class="flex gap-8" v-if="batch">
        <el-button :icon="Link" @click="goPublic">公开溯源页</el-button>
        <el-button :icon="Grid" @click="qrVisible = true">溯源码二维码</el-button>
        <el-button v-if="canInspect" type="primary" plain :icon="Stamp" @click="openInspection">
          提交质检
        </el-button>
        <el-button v-if="canLogistics" plain :icon="Van" @click="openLogistics">登记物流</el-button>
        <el-button v-if="canRecall" type="danger" plain :icon="Warning" @click="recallVisible = true">
          召回批次
        </el-button>
        <el-button v-if="canAdvance" type="primary" :icon="Right" @click="openAdvance">
          推进到「{{ batch.nextStageName }}」
        </el-button>
      </div>
    </div>

    <template v-if="batch">
      <el-alert
        v-if="batch.status === 'RECALLED'"
        type="error"
        show-icon
        :closable="false"
        title="该批次已被召回，禁止继续流转"
        description="召回原因见时间线中的「批次召回」记录。"
        class="mb-12"
      />

      <!-- 概要 -->
      <div class="card summary">
        <div class="summary-main">
          <img v-if="batch.coverUrl" :src="batch.coverUrl" :alt="batch.productName" class="batch-cover" />
          <div v-else class="batch-cover cover-fallback">
            <el-icon><Goods /></el-icon>
          </div>
          <div class="summary-left">
            <div class="product-name">{{ batch.productName }}</div>
            <div class="product-meta">
              {{ batch.categoryName }} · {{ batch.spec || '标准规格' }} · 规模 {{ batch.quantity }} {{ batch.unit }}
            </div>
            <div class="tag-row">
              <StageTag :stage="batch.currentStage" :status="batch.status" />
              <el-tag effect="plain" size="small">{{ batch.statusName }}</el-tag>
              <el-tag v-if="batch.producerOrg" effect="plain" size="small" type="info">
                {{ batch.producerOrg }}
              </el-tag>
            </div>
          </div>
        </div>
        <div class="summary-right">
          <div class="trace-label">17 位溯源码</div>
          <div class="trace-code mono">{{ batch.traceCode }}</div>
          <el-button size="small" text type="primary" :icon="CopyDocument" @click="copyCode">
            复制溯源码
          </el-button>
        </div>
      </div>

      <!-- 环节进度 -->
      <div class="card">
        <div class="card-title">环节进度</div>
        <el-steps :active="activeStep" align-center finish-status="success" :process-status="stepStatus">
          <el-step v-for="s in steps" :key="s.value" :title="s.label" />
        </el-steps>
      </div>

      <!-- 详细信息 -->
      <div class="card">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="产地基地">
            {{ batch.baseName || '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="基地位置">{{ batch.baseLocation || '—' }}</el-descriptions-item>
          <el-descriptions-item label="生产日期">{{ batch.produceDate }}</el-descriptions-item>
          <el-descriptions-item label="生产企业">{{ batch.producerOrg || '—' }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ batch.producerName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="当前环节">
            {{ batch.currentStageName }}
            <span v-if="batch.nextStageName" class="muted">（下一步：{{ batch.nextStageName }}）</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ batch.remark || '—' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 时间线 / 质检 / 物流 -->
      <div class="card">
        <el-tabs v-model="activeTab">
          <el-tab-pane :label="`环节时间线 (${batch.records.length})`" name="timeline">
            <Suspense>
              <TraceTimeline :records="batch.records" />
              <template #fallback>
                <div class="empty-block">时间线组件加载中…</div>
              </template>
            </Suspense>
          </el-tab-pane>

          <el-tab-pane :label="`质检报告 (${batch.inspections.length})`" name="inspection">
            <el-table :data="batch.inspections" size="default">
              <el-table-column prop="inspectDate" label="检测日期" width="120" />
              <el-table-column prop="inspectItem" label="检测项目" min-width="220" />
              <el-table-column label="结论" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.result === 'PASS' ? 'success' : 'danger'" size="small">
                    {{ row.resultName }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="inspectorName" label="检测人" width="120" />
              <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
              <template #empty>
                <div class="empty-block">暂无质检报告</div>
              </template>
            </el-table>
          </el-tab-pane>

          <el-tab-pane :label="`物流信息 (${batch.logistics.length})`" name="logistics">
            <el-table :data="batch.logistics" size="default">
              <el-table-column prop="carrier" label="承运商" width="140" />
              <el-table-column prop="trackingNo" label="运单号" width="190" />
              <el-table-column prop="fromLocation" label="起运地" min-width="150" />
              <el-table-column prop="toLocation" label="目的地" min-width="150" />
              <el-table-column prop="shipTime" label="发货时间" width="170" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'DELIVERED' ? 'success' : 'warning'" size="small">
                    {{ row.statusName }}
                  </el-tag>
                </template>
              </el-table-column>
              <template #empty>
                <div class="empty-block">暂无物流记录</div>
              </template>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>

    <!-- 溯源码二维码 -->
    <el-dialog v-model="qrVisible" title="溯源码二维码" width="360px" align-center>
      <div class="qr-dialog" v-if="batch">
        <img :src="`/api/trace/qrcode/${batch.traceCode}?size=280`" :alt="batch.traceCode" />
        <div class="mono qr-code">{{ batch.traceCode }}</div>
        <div class="muted">消费者扫码即可打开公开溯源页</div>
        <a :href="`/api/trace/qrcode/${batch.traceCode}?size=600`" :download="`${batch.traceCode}.png`">
          <el-button type="primary" plain size="small">下载高清二维码</el-button>
        </a>
      </div>
    </el-dialog>

    <!-- 推进环节 -->
    <el-dialog v-model="advanceVisible" :title="`推进到「${batch && batch.nextStageName}」`" width="560px">
      <el-form ref="advanceRef" :model="advanceForm" :rules="advanceRules" label-width="90px">
        <el-form-item label="环节标题" prop="title">
          <el-input v-model.trim="advanceForm.title" placeholder="如：果园定植与春季施肥" />
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="advanceForm.recordTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="默认取当前时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="作业地点">
          <el-input v-model="advanceForm.location" placeholder="如：修文县谷堡镇平滩村" />
        </el-form-item>
        <el-form-item label="环节详情">
          <el-input v-model="advanceForm.content" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="现场照片">
          <ImageUpload v-model="advanceForm.imageUrls" :limit="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="advanceVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAdvance">确认推进</el-button>
      </template>
    </el-dialog>

    <!-- 提交质检 -->
    <el-dialog v-model="inspectionVisible" title="提交质检报告" width="560px">
      <el-form ref="inspectionRef" :model="inspectionForm" :rules="inspectionRules" label-width="90px">
        <el-form-item label="检测项目" prop="inspectItem">
          <el-input v-model.trim="inspectionForm.inspectItem" placeholder="如：敌敌畏、氧乐果、铅、镉" />
        </el-form-item>
        <el-form-item label="检测日期" prop="inspectDate">
          <el-date-picker
            v-model="inspectionForm.inspectDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="检测结论" prop="result">
          <el-radio-group v-model="inspectionForm.result">
            <el-radio value="PASS">合格</el-radio>
            <el-radio value="FAIL">不合格（自动召回）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="inspectionForm.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <el-alert
          v-if="inspectionForm.result === 'FAIL'"
          type="warning"
          :closable="false"
          show-icon
          title="判定不合格后，批次将立即被召回并冻结流转"
        />
      </el-form>
      <template #footer>
        <el-button @click="inspectionVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitInspection">提交</el-button>
      </template>
    </el-dialog>

    <!-- 登记物流 -->
    <el-dialog v-model="logisticsVisible" title="登记物流信息" width="560px">
      <el-form ref="logisticsRef" :model="logisticsForm" :rules="logisticsRules" label-width="90px">
        <el-form-item label="承运商" prop="carrier">
          <el-input v-model.trim="logisticsForm.carrier" placeholder="如：顺丰冷链" />
        </el-form-item>
        <el-form-item label="运单号" prop="trackingNo">
          <el-input v-model.trim="logisticsForm.trackingNo" placeholder="如：SF7788201945" />
        </el-form-item>
        <el-form-item label="起运地" prop="fromLocation">
          <el-input v-model.trim="logisticsForm.fromLocation" />
        </el-form-item>
        <el-form-item label="目的地" prop="toLocation">
          <el-input v-model.trim="logisticsForm.toLocation" />
        </el-form-item>
        <el-form-item label="发货时间">
          <el-date-picker
            v-model="logisticsForm.shipTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="签收时间">
          <el-date-picker
            v-model="logisticsForm.receiveTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="未签收可留空"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="logisticsVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitLogistics">保存</el-button>
      </template>
    </el-dialog>

    <!-- 召回 -->
    <el-dialog v-model="recallVisible" title="召回批次" width="480px">
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="召回后批次将冻结，禁止继续流转"
        class="mb-12"
      />
      <el-form ref="recallRef" :model="recallForm" :rules="recallRules" label-width="90px">
        <el-form-item label="召回原因" prop="reason">
          <el-input
            v-model="recallForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请说明召回原因，如抽检农残超标"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="recallVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="submitRecall">确认召回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { defineAsyncComponent, markRaw } from 'vue'
import { Back, CopyDocument, Right, Stamp, Van, Warning, Link, Grid, Goods } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { mapGetters } from 'vuex'
import { getBatch, advanceBatch, addInspection, addLogistics, recallBatch } from '@/api/batch'
import { STAGE_OPTIONS } from '@/utils/constants'
import StageTag from '@/components/StageTag.vue'
import ImageUpload from '@/components/ImageUpload.vue'

// 异步组件：时间线体积较大，按需加载并由 Suspense 提供 loading 兜底
const TraceTimeline = defineAsyncComponent(() => import('@/components/TraceTimeline.vue'))

const today = () => new Date().toISOString().slice(0, 10)

export default {
  name: 'BatchDetail',
  components: { StageTag, ImageUpload, TraceTimeline, Goods },
  data() {
    return {
      Back: markRaw(Back),
      CopyDocument: markRaw(CopyDocument),
      Right: markRaw(Right),
      Stamp: markRaw(Stamp),
      Van: markRaw(Van),
      Warning: markRaw(Warning),
      Link: markRaw(Link),
      Grid: markRaw(Grid),
      loading: false,
      submitting: false,
      qrVisible: false,
      batch: null,
      activeTab: 'timeline',
      steps: STAGE_OPTIONS.filter(s => s.value !== 'DRAFT'),
      advanceVisible: false,
      inspectionVisible: false,
      logisticsVisible: false,
      recallVisible: false,
      advanceForm: { title: '', content: '', location: '', imageUrls: '', recordTime: null },
      inspectionForm: { inspectItem: '', result: 'PASS', inspectDate: today(), reportFile: '', remark: '' },
      logisticsForm: {
        carrier: '',
        trackingNo: '',
        fromLocation: '',
        toLocation: '',
        shipTime: null,
        receiveTime: null,
        status: 'SHIPPING'
      },
      recallForm: { reason: '' },
      advanceRules: { title: [{ required: true, message: '请填写环节标题', trigger: 'blur' }] },
      inspectionRules: {
        inspectItem: [{ required: true, message: '请填写检测项目', trigger: 'blur' }],
        inspectDate: [{ required: true, message: '请选择检测日期', trigger: 'change' }]
      },
      logisticsRules: {
        carrier: [{ required: true, message: '请填写承运商', trigger: 'blur' }],
        trackingNo: [{ required: true, message: '请填写运单号', trigger: 'blur' }],
        fromLocation: [{ required: true, message: '请填写起运地', trigger: 'blur' }],
        toLocation: [{ required: true, message: '请填写目的地', trigger: 'blur' }]
      },
      recallRules: { reason: [{ required: true, message: '请填写召回原因', trigger: 'blur' }] }
    }
  },
  computed: {
    ...mapGetters(['role', 'isAdmin', 'isEnterprise', 'isRegulator', 'isFarmer']),
    activeStep() {
      if (!this.batch) return 0
      // 当前环节处于"进行中"状态；全部完成时所有步骤均为已完成
      if (this.batch.currentStage === 'SOLD') return this.steps.length
      const idx = this.steps.findIndex(s => s.value === this.batch.currentStage)
      return idx < 0 ? 0 : idx
    },
    stepStatus() {
      return this.batch && this.batch.status === 'RECALLED' ? 'error' : 'process'
    },
    canAdvance() {
      return !!this.batch && !!this.batch.nextStage && this.batch.status !== 'RECALLED'
    },
    canInspect() {
      if (!this.batch || !this.isRegulator) return false
      if (this.batch.status === 'RECALLED') return false
      const order = ['PROCESSED', 'INSPECTED', 'STORED', 'SHIPPED']
      return order.includes(this.batch.currentStage)
    },
    canLogistics() {
      if (!this.batch) return false
      if (!(this.isEnterprise || this.isAdmin)) return false
      if (this.batch.status === 'RECALLED') return false
      const order = ['PROCESSED', 'INSPECTED', 'STORED', 'SHIPPED']
      return order.includes(this.batch.currentStage)
    },
    canRecall() {
      return !!this.batch && this.isRegulator && this.batch.status === 'ACTIVE'
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        this.batch = await getBatch(this.$route.params.id)
      } catch (e) {
        this.$router.replace('/batches')
      } finally {
        this.loading = false
      }
    },
    copyCode() {
      const code = this.batch.traceCode
      if (navigator.clipboard) {
        navigator.clipboard.writeText(code).then(() => ElMessage.success('溯源码已复制'))
      } else {
        ElMessage.info(code)
      }
    },
    goPublic() {
      window.open(`/trace/${this.batch.traceCode}`, '_blank')
    },
    openAdvance() {
      this.advanceForm = {
        title: `${this.batch.nextStageName}环节记录`,
        content: '',
        location: this.batch.baseLocation || '',
        imageUrls: '',
        recordTime: null
      }
      this.advanceVisible = true
      this.$nextTick(() => this.$refs.advanceRef && this.$refs.advanceRef.clearValidate())
    },
    submitAdvance() {
      this.$refs.advanceRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          this.batch = await advanceBatch(this.batch.id, this.advanceForm)
          ElMessage.success('环节已推进')
          this.advanceVisible = false
        } catch (e) {
          // 拦截器已提示（如缺少质检报告）
        } finally {
          this.submitting = false
        }
      })
    },
    openInspection() {
      this.inspectionForm = {
        inspectItem: '',
        result: 'PASS',
        inspectDate: today(),
        reportFile: '',
        remark: ''
      }
      this.inspectionVisible = true
    },
    submitInspection() {
      this.$refs.inspectionRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          await addInspection(this.batch.id, this.inspectionForm)
          ElMessage.success('质检报告已提交')
          this.inspectionVisible = false
          this.activeTab = 'inspection'
          this.load()
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    },
    openLogistics() {
      this.logisticsForm = {
        carrier: '',
        trackingNo: '',
        fromLocation: this.batch.baseLocation || '',
        toLocation: '',
        shipTime: null,
        receiveTime: null,
        status: 'SHIPPING'
      }
      this.logisticsVisible = true
    },
    submitLogistics() {
      this.$refs.logisticsRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          await addLogistics(this.batch.id, this.logisticsForm)
          ElMessage.success('物流信息已登记')
          this.logisticsVisible = false
          this.activeTab = 'logistics'
          this.load()
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    },
    submitRecall() {
      this.$refs.recallRef.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          await recallBatch(this.batch.id, this.recallForm)
          ElMessage.success('批次已召回')
          this.recallVisible = false
          this.load()
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style scoped>
.summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}

.summary-main {
  display: flex;
  align-items: center;
  gap: 16px;
}

.batch-cover {
  width: 96px;
  height: 76px;
  border-radius: 10px;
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
  font-size: 24px;
}

.product-name {
  font-size: 22px;
  font-weight: 600;
}

.product-meta {
  margin-top: 6px;
  font-size: 13px;
  color: var(--agri-text-secondary);
}

.tag-row {
  margin-top: 12px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.summary-right {
  text-align: right;
}

.trace-label {
  font-size: 12px;
  color: var(--agri-text-secondary);
}

.trace-code {
  font-size: 20px;
  font-weight: 700;
  color: var(--agri-primary-dark);
  letter-spacing: 1.5px;
  margin: 4px 0 6px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 18px;
}

.qr-dialog {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.qr-dialog img {
  width: 220px;
  height: 220px;
  border: 1px solid var(--agri-border);
  border-radius: 10px;
  padding: 6px;
}

.qr-code {
  font-weight: 700;
  color: var(--agri-primary-dark);
}
</style>
