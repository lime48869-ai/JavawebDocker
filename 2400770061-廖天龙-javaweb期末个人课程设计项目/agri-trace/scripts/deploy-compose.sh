#!/usr/bin/env bash
# ============================================================
# Docker Compose 一键部署（app + mysql + redis + nginx）
# 用法：bash scripts/deploy-compose.sh
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR/deploy/docker"

if [ ! -f .env ]; then
  echo "==> 未找到 .env，从 .env.example 复制"
  cp .env.example .env
fi

# shellcheck disable=SC1091
set -a; . ./.env; set +a

echo "==> 构建并启动四容器"
docker compose up -d --build

echo ""
echo "==> 等待应用健康检查通过"
for i in $(seq 1 40); do
  status=$(docker inspect --format='{{.State.Health.Status}}' agri-app 2>/dev/null || echo "starting")
  echo "  app 状态: $status"
  if [ "$status" = "healthy" ]; then break; fi
  sleep 5
done

echo ""
docker compose ps
echo ""
echo "前端入口   : http://localhost:${WEB_PORT:-80}"
echo "接口文档   : http://localhost:${WEB_PORT:-80}/doc.html"
echo "后端直连   : http://localhost:${APP_PORT:-8080}/api"
