#!/usr/bin/env bash
# ============================================================
# 接口冒烟测试：登录 → 查批次 → 公开溯源 → 状态机校验
# 用法：bash scripts/smoke-test.sh [BASE_URL]
# 默认 BASE_URL=http://localhost:18080（Compose 中 app 服务的宿主机映射端口）
# 也可直连 Nginx：bash scripts/smoke-test.sh http://localhost
# ============================================================
set -euo pipefail

BASE_URL="${1:-http://localhost:18080}"
API="$BASE_URL/api"

echo "==> 1. 登录（ent_qiandao / 123456）"
LOGIN=$(curl -s -X POST "$API/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"username":"ent_qiandao","password":"123456"}')
echo "$LOGIN" | head -c 300; echo

TOKEN=$(echo "$LOGIN" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
if [ -z "$TOKEN" ]; then
  echo "登录失败，终止测试"
  exit 1
fi

echo ""
echo "==> 2. 当前用户"
curl -s "$API/auth/me" -H "Authorization: Bearer $TOKEN"; echo

echo ""
echo "==> 3. 批次分页（第 1 页，2 条）"
curl -s "$API/batches?pageNum=1&pageSize=2" -H "Authorization: Bearer $TOKEN"; echo

echo ""
echo "==> 4. 公开溯源查询（免登录）"
curl -s "$API/trace/query/GZ202609180001231"; echo

echo ""
echo "==> 5. 看板统计"
curl -s "$API/dashboard/overview" -H "Authorization: Bearer $TOKEN"; echo

echo ""
echo "==> 6. 状态机校验：对已完成批次继续推进，应返回 409"
curl -s -X POST "$API/batches/1/advance" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"非法推进"}'; echo

echo ""
echo "冒烟测试结束"
