import request from '@/utils/request'

/**
 * 溯源查询：若携带跨系统购买凭证票据，自动通过 X-Trace-Ticket 请求头传递
 */
export const queryTrace = (code, ticket) => {
  const headers = {}
  if (ticket) {
    headers['X-Trace-Ticket'] = ticket
  }
  return request.get(`/trace/query/${encodeURIComponent(code)}`, { headers })
}

export const hotBatches = (limit = 6) => request.get('/trace/hot', { params: { limit } })
